# Files

Every method of `NoglobeClient` for files, with its options, what it returns, and what can go wrong.

- [Upload](#upload): [from memory](#from-memory), [a file](#a-file-from-the-disk), [a stream](#a-stream)
- [What can be set for an upload](#what-can-be-set-for-an-upload): [type](#the-type-of-the-content), [end](#a-file-that-ends-by-itself), [metadata](#metadata), [do not replace](#do-not-replace-a-file)
- [Download](#download)
- [Information about a file](#information-about-a-file), [is there such a file?](#is-there-such-a-file)
- [List](#list)
- [Delete](#delete)
- [Keys](#keys)
- [What the access key must be allowed to do](#what-the-access-key-must-be-allowed-to-do)

The examples continue this one. Their `import` lines belong at the top of your file.

```java
import io.noglobe.client.NoglobeClient;

NoglobeClient storage = NoglobeClient.builder()
    .endpoint("https://files.example.com")
    .accessKey(System.getenv("NOGLOBE_ACCESS_KEY"))
    .secretKey(System.getenv("NOGLOBE_SECRET_KEY"))
    .build();
```

All methods wait until the server has answered. What they throw is unchecked, so nothing has to be declared:
`NoglobeException` if the server refused, `UncheckedIOException` if there was no answer or a local file failed, and
`IllegalArgumentException` if an argument cannot be right. [Errors and retries](Errors-and-retries.md) explains them.

## Upload

An upload stores a file under a key. If there is a file with this key, it is replaced. Readers see the old file or the
new one, never a part of it.

### From memory

```java
import io.noglobe.client.UploadResult;
import java.nio.charset.StandardCharsets;

storage.upload("statements", "notes/hello.txt", "Hello!");

byte[] csv = "customer;amount\n1842;17.50\n".getBytes(StandardCharsets.UTF_8);
UploadResult stored = storage.upload("statements", "2026/12/amounts.csv", csv);
System.out.println(stored.etag());
```

A `String` is stored as UTF-8. It is the content itself, not the name of a file on the disk.

### A file from the disk

```java
import java.nio.file.Path;

storage.uploadFile("statements", "2026/12/customer-1842.pdf", Path.of("statement.pdf"));
```

The file is not loaded into the memory. It is read twice, once to sign it and once to send it, and must not
change in between.

### A stream

```java
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

Path source = Path.of("statement.pdf");
try (InputStream in = Files.newInputStream(source)) {
  storage.upload("statements", "2026/12/customer-1842.pdf", in, Files.size(source));
}
```

- The size must be exact. If the stream turns out to be longer or shorter, you get an
  `IllegalArgumentException`, and nothing is stored.
- The library does not close the stream.
- A stream can be read only once, so this upload is not repeated if the connection breaks. When you
  have a file or bytes, use those.

In Spring, a `MultipartFile` has both: `storage.upload(bucket, key, file.getInputStream(), file.getSize())`.

### What it returns

`UploadResult` has three fields:

| Field | Meaning |
|---|---|
| `etag()` | Identifies the content, with quotes, such as `"078b5566…"` |
| `versionId()` | The version, or `null` if the bucket keeps no versions |
| `expiresAt()` | An `Instant` when the server deletes the file, or `null` if it stays |

One upload is at most 5 GiB. For larger files use an S3 SDK, which sends them in parts; the
[settings](https://noglobe.io/docs/clients.html) are the same address, region and key, with path-style addresses.

## What can be set for an upload

Each upload method takes `UploadOptions` as its last argument:

| Option | Meaning | Without it |
|---|---|---|
| `contentType(String)` | The type of the content | From the ending of the key |
| `expiresIn(Duration)` | The server deletes the file after this time | The file stays |
| `metadata(Map<String, String>)` | Short texts to keep with the file | None |
| `overwrite(boolean)` | `false`: fail if the key is taken | `true` |

```java
import io.noglobe.client.UploadOptions;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;

storage.uploadFile("statements", "2026/12/customer-1843.pdf", Path.of("statement.pdf"),
    new UploadOptions()
        .contentType("application/pdf")
        .expiresIn(Duration.ofDays(90))
        .metadata(Map.of("customer", "1843"))
        .overwrite(false));
```

A wrong value is refused at once with an `IllegalArgumentException`.

### The type of the content

The type tells a browser what to do with the file. The library knows it for keys that end with `pdf`, `txt`,
`csv`, `html`, `json`, `xml`, `zip`, `png`, `jpg`, `jpeg`, `gif`, `webp`, `svg`, `mp4`, `mp3`, `docx` and `xlsx`. All others are
`application/octet-stream`, which browsers save. Texts are declared as UTF-8; if yours is something else, set the type
yourself:

```java
import io.noglobe.client.UploadOptions;
import java.nio.charset.StandardCharsets;

storage.upload("statements", "old.txt", "Größe".getBytes(StandardCharsets.ISO_8859_1),
    new UploadOptions().contentType("text/plain; charset=iso-8859-1"));
```

### A file that ends by itself

```java
import io.noglobe.client.UploadOptions;
import io.noglobe.client.UploadResult;
import java.time.Duration;

UploadResult statement = storage.upload("statements", "2026/12/customer-1844.txt", "17.50",
    new UploadOptions().expiresIn(Duration.ofDays(90)));
System.out.println(statement.expiresAt()); // 90 days from now
```

- From 60 seconds to 3650 days. Parts of a second do not count.
- After that time nobody can read the file, and the server deletes it. No clean-up job is needed.
- To change the end, upload the file again. The new file has its own time, or none.
- In a bucket with versions, only this version is deleted; older ones stay in the list of versions.

### Metadata

```java
import io.noglobe.client.UploadOptions;
import java.util.Map;

storage.upload("statements", "notes/a.txt", "text",
    new UploadOptions().metadata(Map.of("Customer", "1842", "made-by", "billing job")));

Map<String, String> metadata = storage.getInfo("statements", "notes/a.txt").metadata();
System.out.println(metadata); // {customer=1842, made-by=billing job}
```

- Names have letters, digits and `-`, and come back in lower case.
- Values are plain ASCII text, without a space at the beginning or the end. Encode anything else yourself, for
  example with `URLEncoder`.
- All of it together is limited to about 2 KB. More is refused with `MetadataTooLarge`.
- Whoever can open the file, also with a link, can see its metadata.

### Do not replace a file

```java
import io.noglobe.client.NoglobeException;
import io.noglobe.client.UploadOptions;

storage.upload("statements", "invoice-17.txt", "first");
try {
  storage.upload("statements", "invoice-17.txt", "second", new UploadOptions().overwrite(false));
} catch (NoglobeException e) {
  System.out.println(e.code()); // PreconditionFailed
}
```

The server decides, so of two programs that upload the same key at the same moment, only one succeeds.

This upload is not repeated by itself when the connection breaks: the first attempt may have arrived. If you get an
`UncheckedIOException`, call it again; `PreconditionFailed` then means that the file is there, from you or from
somebody else.

## Download

```java
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

// Into a file:
storage.downloadFile("statements", "2026/12/customer-1842.pdf", Path.of("copy.pdf"));

// As a stream:
try (InputStream in = storage.download("statements", "notes/hello.txt")) {
  String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
  System.out.println(text); // Hello!
}
```

**`downloadFile`** writes next to the target under another name first, and renames it when everything has arrived. The
file appears only when it is complete, and an older file stays as it was if the download fails. The folder must exist.

**`download`** returns the content while it arrives, so a file of any size can go through a program with little memory. Close
the stream, also if you did not read it to its end; otherwise its connection stays open. Reading throws an `IOException` if
the connection breaks. A broken download is not continued: begin it again.

If there is no such file, both throw a `NoglobeException` with the code `NoSuchKey`.

To let somebody else download the file, do not send it through your program: make a [link](Links.md).

## Information about a file

```java
import io.noglobe.client.ObjectInfo;

ObjectInfo info = storage.getInfo("statements", "2026/12/customer-1843.pdf");
System.out.println(info.size() + " bytes of " + info.contentType() + ", deleted at " + info.expiresAt());
```

| Field | Meaning |
|---|---|
| `size()` | Bytes |
| `contentType()` | Such as `application/pdf` |
| `etag()` | Identifies the content, with quotes |
| `lastModified()` | `Instant` of the upload |
| `versionId()` | The version, or `null` if the bucket keeps no versions |
| `expiresAt()` | `Instant` when the server deletes the file, or `null` |
| `metadata()` | What was given with the upload; empty if there was nothing |

If there is no such file, it throws a `NoglobeException` with status 404 and the code `NotFound`.

### Is there such a file?

```java
if (storage.exists("statements", "notes/hello.txt")) {
  System.out.println("it is there");
}
```

`exists` returns `false` only when the server says that there is nothing. Everything else, such as a wrong key, is thrown.

**The access key must be allowed to list the bucket** (`s3:ListBucket`). Without that right the server does not tell whether
a file is missing: it answers `AccessDenied` for a missing file, and `exists`, `getInfo` and `download` throw a
`NoglobeException` with status 403. In **Connect an application** this right is called **List all files**, and it is switched off
at first.

## List

```java
import io.noglobe.client.ObjectEntry;
import java.util.List;

storage.list("statements", "2026/12/")
    .forEach(file -> System.out.println(file.key() + " " + file.size()));

long total = storage.list("statements").mapToLong(ObjectEntry::size).sum();
List<String> firstTen = storage.list("statements").map(ObjectEntry::key).limit(10).toList();
```

- The second argument is how the keys begin. `2026/12/` gives everything in this "folder" and below it. Without it you get the whole
  bucket.
- The order is that of the keys.
- It is a Java `Stream`. It asks the server for a thousand files at a time, when it needs them, so it can go through millions.
  It does not have to be closed. Errors are thrown while you go through it, not by `list` itself.
- Each `ObjectEntry` has `key()`, `size()`, `etag()` and `lastModified()`. For the rest, ask `getInfo`.
- The access key needs the right `s3:ListBucket`.

## Delete

```java
storage.delete("statements", "notes/a.txt");
storage.delete("statements", "notes/a.txt"); // no error: it is gone already

storage.list("statements", "notes/").forEach(file -> storage.delete("statements", file.key()));
```

- All links to the file stop working at once.
- In a bucket with versions, the file is only hidden and can be brought back.
- To delete many files, `NoglobeAdmin.deleteObjects` is faster; see [Administration](Administration.md#delete-many-files).
- To delete everything after some time, do not write a program: give the files an [end](#a-file-that-ends-by-itself), or the bucket a
  [rule](Administration.md#delete-old-files-by-a-rule).

## Keys

A key is any text up to 1024 bytes in UTF-8: `2026/12/customer-1842.pdf`, `müştəri 1.pdf`, `a+b?.txt`. The library encodes it, so give it as
it is.

- `/` is a normal character. The console shows it as folders, and `list` can use it.
- A part between two `/` cannot be `.` or `..`.
- Names of buckets have lower case letters, digits, `-` and `.`.
- **The key can be read in every link to the file.** Do not put names, birthdays or account numbers into it.

## What the access key must be allowed to do

| Method | Right |
|---|---|
| `upload`, `uploadFile`, `createUploadLink` | `s3:PutObject` |
| `download`, `downloadFile`, `getInfo`, `exists`, `createLink` | `s3:GetObject` |
| `getInfo`, `exists`, `download` for a file that may be missing | also `s3:ListBucket`, on the bucket itself |
| `list` | `s3:ListBucket`, on the bucket itself |
| `delete` | `s3:DeleteObject` |

A policy with all of them for one bucket:

```json
{ "Version": "2012-10-17",
  "Statement": [
    { "Effect": "Allow", "Action": ["s3:PutObject", "s3:GetObject", "s3:DeleteObject"], "Resource": "arn:aws:s3:::statements/*" },
    { "Effect": "Allow", "Action": "s3:ListBucket", "Resource": "arn:aws:s3:::statements" }] }
```

Give an application only what it does. One that stores statements and mails links needs the first two.
