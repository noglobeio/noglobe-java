# Upgrading from 0.4

Version 0.4 had one class, `Noglobe`, which signed in like a person: with a user name, a password and the code of a second factor. Version 0.5 has two classes
that sign each request with an access key, and there is no login any more.

- [Why](#why)
- [Step by step](#step-by-step)
- [What behaves differently](#what-behaves-differently)
- [Old and new names](#old-and-new-names)

## Why

- A program that signs in needs the password of a person and the secret of the second factor. Both let it do everything that the person may do.
- A session ends after some time, and has to be renewed in the middle of the work.
- An access key can be limited to one bucket, can expire, and can be disabled without touching anybody's account.

The login of 0.4 was made for administration, and files went through it or through an S3 SDK. Now `NoglobeClient` does files and links, and `NoglobeAdmin` does the administration.

## Step by step

**1. Update the server to 0.5 first.** The library 0.5 needs it.

**2. Make a key.** For a program that stores files, press **Connect an application** on the page of the bucket. For a program that administers, make a
[key with its own policy](Administration.md#the-key-it-needs). Then take the password and the TOTP secret out of the settings of the program.

**3. Change the version** to `io.noglobe:noglobe-client:0.5.0`.

**4. Change the code.** With 0.4 it looked like this:

**`old/Before.java`**

```java
import io.noglobe.client.*;
import java.net.http.HttpRequest.BodyPublishers;
import java.nio.file.Path;
import java.util.List;

public class Before {
  public static void main(String[] args) throws Exception {
    var c = new Noglobe("https://files.example.com");
    c.login("admin", System.getenv("PASSWORD"), new SecondFactor.Secret(System.getenv("TOTP_SECRET")));

    c.createBucket(new CreateBucketRequest("reports"));
    c.putObject("reports", new PutObjectRequest("a.pdf").overwrite(true), BodyPublishers.ofFile(Path.of("statement.pdf")));
    try (var in = c.getObject("reports", new GetObjectRequest("a.pdf"))) {
      System.out.println(in.readAllBytes().length);
    }
    c.createUser(new CreateUserRequest("website").policies(List.of("ReadOnly")));
    var key = c.createKey("website", new CreateKeyRequest().description("web server"));
    c.logout();
  }
}
```

The same with 0.5:

```java
import io.noglobe.client.*;
import java.nio.file.Path;
import java.util.List;

public class After {
  public static void main(String[] args) throws Exception {
    var admin = NoglobeAdmin.builder()
        .endpoint("https://console.example.com")
        .accessKey(System.getenv("NOGLOBE_ADMIN_ACCESS_KEY"))
        .secretKey(System.getenv("NOGLOBE_ADMIN_SECRET_KEY"))
        .build();
    var storage = NoglobeClient.builder()
        .endpoint("https://files.example.com")
        .accessKey(System.getenv("NOGLOBE_ACCESS_KEY"))
        .secretKey(System.getenv("NOGLOBE_SECRET_KEY"))
        .build();

    admin.createBucket(new CreateBucketRequest("reports"));
    storage.uploadFile("reports", "a.pdf", Path.of("statement.pdf"));
    try (var in = storage.download("reports", "a.pdf")) {
      System.out.println(in.readAllBytes().length);
    }
    admin.createUser(new CreateUserRequest("website").policies(List.of("ReadOnly")));
    var key = admin.createAccessKey("website", new CreateAccessKeyRequest().description("web server"));
  }
}
```

**5. Look at your `catch` blocks**, as the next part says. The compiler finds everything else.

## What behaves differently

- **An upload replaces an older file.** `putObject` of 0.4 failed with `ObjectExists` if you did not say `overwrite(true)`. Now it is the other way round: say
  `new UploadOptions().overwrite(false)` to keep the older file. The code is then `PreconditionFailed`. The compiler does not notice this, so look at each upload.
- **`NoglobeException` is unchecked** and no `IOException` any more. A `catch (IOException e)` does not catch it. If there is no connection, you get an
  `UncheckedIOException` with the `IOException` in it. No method declares `InterruptedException`.
- **`createLink` has another meaning.** In 0.4 the server made the link and kept it in a list. Now the program calculates it, and the server knows nothing of it. What was `createLink` is
  `NoglobeAdmin.createShareLink`.
- **`deleteObjects` may need several calls.** It returns `more()`; repeat the call while that is true.
- **`list` goes through everything** under a prefix. `listObjects` of 0.4 returned one level of folders.
- **Broken connections are tried again**, up to three times, where that does no harm.
- **`HttpClient` instead of `HttpClient.Builder`** is what you give the library for your own proxy or certificates.

## Old and new names

**Signing in**

| 0.4 | 0.5 |
|---|---|
| `new Noglobe(address)` | `NoglobeClient.builder()…build()`, `NoglobeAdmin.builder()…build()` |
| `new Noglobe(address, HttpClient.Builder)` | `.httpClient(HttpClient)` of the builder |
| `login`, `logout`, `SecondFactor`, `Session`, `totp` | Nothing: there is no login |
| `s3Settings`, `S3Settings` | Nothing: for an S3 SDK, use the same address, region and key, with path-style addresses |
| `getSession`, `changePassword`, `startMfaEnrollment`, `finishMfaEnrollment`, `listSignInProviders` | Nothing: these belong to a person in the console |

**Files**, now in `NoglobeClient`

| 0.4 | 0.5 |
|---|---|
| `putObject` | `upload`, `uploadFile` |
| `getObject` | `download`, `downloadFile` |
| `getObjectDetails` | `getInfo`, `exists` |
| `listObjects` | `list` |
| `beginUpload`, `uploadPart`, `completeUpload` | `upload` up to 5 GiB; above that an S3 SDK |

**Administration**, now in `NoglobeAdmin`. The request of a call is called like the call: `putPolicy` with `PutPolicyRequest` is now `setPolicy` with `SetPolicyRequest`. Calls that are not in this table have kept
their names.

| 0.4 | 0.5 |
|---|---|
| `putBucketPolicy` | `setBucketPolicy` |
| `putBucketLifecycle` | `setBucketLifecycle` |
| `putBucketTags` | `setBucketTags` |
| `putBucketCors` | `setBucketCors` |
| `putBucketNotifications` | `setBucketNotifications` |
| `putBucketReplication` | `setBucketReplication` |
| `putTarget` | `updateTarget` |
| `putObjectTags` | `setObjectTags` |
| `undeleteObject` | `restoreDeletedObject` |
| `listUploads` | `listUnfinishedUploads` |
| `setPublic` | `setPublicAccess` |
| `createLink` | `createShareLink` |
| `endLink` | `deleteShareLink` |
| `createKey` | `createAccessKey` |
| `listUserKeys` | `listUserAccessKeys` |
| `listAllKeys` | `listAccessKeys` |
| `setKeyStatus` | `setAccessKeyStatus` |
| `deleteKey` | `deleteAccessKey` |
| `listAllSessions` | `listSessions` |
| `endSession` | `deleteSession` |
| `putPolicy` | `setPolicy` |
| `checkPolicy` | `validatePolicy` |
| `simulate` | `simulatePolicy` |
| `putIdentityProvider` | `updateIdentityProvider` |
| `checkDisks` | `startDiskCheck` |
| `rebalance` | `setRebalancing` |
