# Errors and retries

- [What is thrown](#what-is-thrown)
- [Handle an error](#handle-an-error)
- [The usual codes](#the-usual-codes)
- [What is tried again](#what-is-tried-again)
- [Time limits](#time-limits)
- [Stopping a thread](#stopping-a-thread)

## What is thrown

All exceptions are unchecked. You do not have to declare them, and Spring rolls back a transaction when it sees one.

| Exception | When | What is in it |
|---|---|---|
| `NoglobeException` | The server answered, but not with success | `status()`, `code()`, `getMessage()`, `requestId()` |
| `java.io.UncheckedIOException` | There was no answer, the connection broke, or a file on your disk could not be read or written | `getCause()` is the `IOException` |
| `IllegalArgumentException` | An argument cannot be right, or a stream had another size than you said. Nothing was stored | The message says what |

There is one exception to this: the stream that `download` returns throws an `IOException` while you read it, as every `InputStream` does.

`NoglobeException` has four parts:

- `status()` is the HTTP status, such as 404.
- `code()` is a word that does not change, such as `NoSuchKey`. Compare this in a program, not the message.
- `getMessage()` is a sentence for people. It may change.
- `requestId()` finds the request in the log of the server. The management API sends none; it is empty then.

`toString()`, which is what a log shows, has all of them:

```text
io.noglobe.client.NoglobeException: The specified key does not exist (status 404, code NoSuchKey, request 01a2b391a07e724299ba7910ad3684c5)
```

## Handle an error

```java
import io.noglobe.client.NoglobeClient;
import io.noglobe.client.NoglobeException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

NoglobeClient storage = NoglobeClient.builder()
    .endpoint("https://files.example.com")
    .accessKey(System.getenv("NOGLOBE_ACCESS_KEY"))
    .secretKey(System.getenv("NOGLOBE_SECRET_KEY"))
    .build();

try {
  storage.downloadFile("statements", "2026/12/customer-9999.pdf", Path.of("copy.pdf"));
} catch (NoglobeException e) {
  if (e.code().equals("NoSuchKey")) {
    System.out.println("There is no statement for this month.");
  } else {
    throw e; // a wrong key, a missing right: somebody has to look at it
  }
} catch (UncheckedIOException e) {
  System.out.println("The storage cannot be reached, try again later: " + e.getCause());
}
```

Do not catch everything around each call. Handle the one code that you expect, and let the rest go up to the place that logs errors.

## The usual codes

**Files and links**

| Code | Status | Cause | Remedy |
|---|---|---|---|
| `NoSuchKey` | 404 | There is no file with this key, or its time is over | Check the key; upper and lower case count |
| `NoSuchBucket` | 404 | There is no such bucket | Make it, or correct the name |
| `NotFound` | 404 | `getInfo`: no such file or bucket | The same. The answer to this request has no text, so the code says less |
| `AccessDenied` | 403 | The policy of the key does not allow this; the key was disabled; or the file is missing and the key [may not list](Files.md#is-there-such-a-file) | Look at the policy of the key in the console |
| `InvalidAccessKeyId` | 403 | The server does not know this access key | Was it copied completely? Is it from this server? |
| `SignatureDoesNotMatch` | 403 | The secret key is wrong, or a proxy changes the request | Copy it again; a proxy must leave the path and the header `Host` as they are |
| `RequestTimeTooSkewed` | 403 | The clocks of the two computers differ by more than 15 minutes | Set them by NTP |
| `ExpiredToken` | 400 | The access key has expired | Make a new one |
| `AuthorizationHeaderMalformed` | 400 | The server has another region | Set `region`; the message says which |
| `PreconditionFailed` | 412 | `overwrite(false)`, and there is a file with this key | Expected: the file is there |
| `KeyTooLongError` | 400 | The key has more than 1024 bytes | Use a shorter one |
| `MetadataTooLarge` | 400 | More than about 2 KB of metadata | Store it as a file of its own |
| `EntityTooLarge` | 400 | More than 5 GiB in one upload | Use an S3 SDK, which sends parts |
| `SlowDown` | 503 | Too many uploads at the same time | Upload fewer at once |
| `InsufficientStorage` | 507 | The disks of the server are full | Free space or add disks |
| `InternalError` | 500 | A fault of the server | Look into its log with the `requestId()` |

**Administration**

| Code | Status | Cause |
|---|---|---|
| `AccessDenied` | 403 | The key has no policy of its own with this action, or it would change its own user |
| `BucketAlreadyOwnedByYou` | 409 | The bucket exists already |
| `BucketNotEmpty` | 409 | There are files in the bucket, or old versions of files |
| `EntityAlreadyExists` | 409 | A user, group or policy with this name exists already |
| `Conflict` | 409 | Something does not fit to what is there, for example a third key without a policy for one user |
| `NoSuchEntity` | 404 | There is no such user, group, policy or key |
| `MalformedPolicy` | 400 | The policy has a mistake; the message says where |
| `WeakPassword` | 400 | The password is too short or too simple |
| `BadRequest`, `Invalid` | 400 | A value is not possible; the message says which |
| `TlsRequired` | 403 | The server is reached over the network without TLS, and does not offer its administration there |

A code that is not in the tables may come too: the server knows more of them. `Unknown` means that the answer was not from noglobe, but for example from a proxy
in front of it. A redirect is not followed; it is an error with a status such as 301 or 307, and mostly means that the `endpoint` is wrong.

## What is tried again

The library tries a request up to three times. It waits about 0.2 seconds before the second attempt and about 0.6 seconds before the third.

It does this when no connection was made, when the connection broke, when the server was silent for too long, and after the statuses 500, 502, 503 and 504. All
other answers would be the same the next time, so they are thrown at once.

| Tried again | Not tried again, because it could happen twice |
|---|---|
| `upload` from bytes or a text, `uploadFile` | `upload` from a stream: it can be read only once |
| `download`, `downloadFile`, until the content begins | A download that breaks in the middle |
| `getInfo`, `exists`, `list`, `delete` | An upload with `overwrite(false)` |
| `NoglobeAdmin`: everything that only reads (`get…`, `list…`) | `NoglobeAdmin`: everything that changes something, and `simulatePolicy`, `validatePolicy` |

`createLink` and `createUploadLink` send nothing, so there is nothing to repeat.

Three attempts bridge a short interruption, such as a restart of a proxy. For a longer one, repeat the whole job later. That is safe if the keys are the same each time; the
[example](Send-a-file-to-a-customer.md#why-running-the-job-twice-is-safe) shows how.

If an `UncheckedIOException` comes from an upload, you cannot know whether the file arrived: maybe only the answer was lost. Upload it again under the same key.

## Time limits

- **10 seconds** to make a connection.
- **60 seconds** without any data in either direction. Then the attempt ends with an `UncheckedIOException` and the cause `HttpTimeoutException`.
- **No limit** for a whole transfer. A large file may take hours, as long as something moves.

The first one is yours if you give the client your own [`HttpClient`](Configuration.md#an-httpclient-of-your-own). The second one cannot be changed.

## Stopping a thread

When a thread is interrupted while it waits, for example because the application shuts down, the call ends at once with an `UncheckedIOException`. Its cause is an
`InterruptedIOException`, and the thread is still marked as interrupted. In a loop over many files, look at that mark:

```java
import java.io.UncheckedIOException;
import java.util.List;

for (String name : List.of("a.txt", "b.txt")) {
  try {
    storage.upload("statements", name, "text");
  } catch (UncheckedIOException e) {
    if (Thread.currentThread().isInterrupted()) break; // the application is shutting down
    System.out.println(name + " has to wait: " + e.getCause());
  }
}
```
