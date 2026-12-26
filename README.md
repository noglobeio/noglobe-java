# noglobe for Java

[![Maven Central](https://img.shields.io/maven-central/v/io.noglobe/noglobe-client)](https://central.sonatype.com/artifact/io.noglobe/noglobe-client)
[![Licence](https://img.shields.io/badge/licence-Apache--2.0-blue)](https://github.com/noglobeio/noglobe-java/blob/main/LICENSE)

[noglobe](https://noglobe.io) is an open-source server that stores files on your own machines, with an S3-compatible API and a web console. With this library a
Java or Kotlin program stores files, gives people links to them that end by themselves, and administers the server.

## Install

Java 17 or newer. The only dependency is Jackson.

Gradle with Kotlin or Groovy:

```kotlin
implementation("io.noglobe:noglobe-client:0.5.0")
```

Maven:

```xml
<dependency>
  <groupId>io.noglobe</groupId>
  <artifactId>noglobe-client</artifactId>
  <version>0.5.0</version>
</dependency>
```

## Send a file to a customer

This program stores a statement for 90 days and prints a link that works for 30:

```java
import io.noglobe.client.NoglobeClient;
import io.noglobe.client.UploadOptions;
import java.nio.file.Path;
import java.time.Duration;

public class SendStatement {
  public static void main(String[] args) {
    NoglobeClient storage = NoglobeClient.builder()
        .endpoint("https://files.example.com")
        .accessKey(System.getenv("NOGLOBE_ACCESS_KEY"))
        .secretKey(System.getenv("NOGLOBE_SECRET_KEY"))
        .build();

    storage.uploadFile("statements", "2026/12/customer-1842.pdf", Path.of("statement.pdf"),
        new UploadOptions().expiresIn(Duration.ofDays(90)));

    String link = storage.createLink("statements", "2026/12/customer-1842.pdf",
        Duration.ofDays(30), "Statement December 2026.pdf");
    System.out.println(link); // put it into the mail
  }
}
```

The customer opens the link without an account or a password, as often as they like. After 30 days the link ends, and after 90 days the server deletes the file. Nothing else in
the bucket can be seen. Whoever has the link can open the file, so send it only to the customer. To end it earlier, delete the file or disable the key.

**With Spring Boot:** [a whole application](https://github.com/noglobeio/noglobe-java/blob/main/docs/wiki/Send-a-file-to-a-customer.md) with settings, a monthly job, the mail, a
page for customers who are signed in, and tests.

### The key

There is no login. The program has an **access key**, and signs each request with it. In the console, make a private bucket `statements`, open it, and press **Connect an
application**. The key that you get works for this bucket only. Its policy is:

```json
{ "Version": "2012-10-17",
  "Statement": [{ "Effect": "Allow", "Action": ["s3:PutObject", "s3:GetObject"], "Resource": "arn:aws:s3:::statements/*" }] }
```

The secret key belongs to the server side of your application, never into a web page or a mobile app.

## Files

These examples use `storage` from above.

```java
import io.noglobe.client.ObjectInfo;
import io.noglobe.client.UploadOptions;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Map;

storage.upload("notes", "todo.txt", "Buy milk");                 // text, bytes, or a stream with its size
storage.uploadFile("notes", "cat.jpg", Path.of("cat.jpg"),
    new UploadOptions().metadata(Map.of("made-by", "Anna")).overwrite(false));

storage.downloadFile("notes", "cat.jpg", Path.of("copy.jpg"));   // appears only when it is complete
try (InputStream in = storage.download("notes", "todo.txt")) {
  System.out.println(new String(in.readAllBytes(), StandardCharsets.UTF_8));
}

ObjectInfo info = storage.getInfo("notes", "cat.jpg");
System.out.println(info.size() + " " + info.contentType() + " " + info.expiresAt());

storage.list("notes").forEach(file -> System.out.println(file.key() + " " + file.size()));
if (storage.exists("notes", "todo.txt")) storage.delete("notes", "todo.txt");
```

| Method | Does |
|---|---|
| `upload(bucket, key, bytes or text [, options])` | Stores bytes or a text |
| `upload(bucket, key, stream, size [, options])` | Stores what a stream gives |
| `uploadFile(bucket, key, path [, options])` | Stores a file from the disk |
| `download(bucket, key)` | The content as an `InputStream`; close it |
| `downloadFile(bucket, key, path)` | Writes the content into a file |
| `getInfo(bucket, key)` | Size, type, times, metadata |
| `exists(bucket, key)` | `true` or `false` |
| `list(bucket [, prefix])` | A `Stream` of all files, however many |
| `delete(bucket, key)` | Deletes; no error if there is nothing |
| `createLink(bucket, key, duration [, downloadAs])` | A link that opens the file, up to 366 days |
| `createUploadLink(bucket, key, duration)` | A link that takes one file, up to 7 days |

`UploadOptions` has `contentType`, `expiresIn`, `metadata` and `overwrite`. An upload is at most 5 GiB. `list`, and `exists` for a file that is missing, need a key that may list the bucket
(**List all files** in the console).

## Links

```java
import java.time.Duration;

String show = storage.createLink("notes", "cat.jpg", Duration.ofHours(1));               // the browser shows it
String save = storage.createLink("notes", "cat.jpg", Duration.ofHours(1), "My cat.jpg"); // the browser saves it
String send = storage.createUploadLink("notes", "from-browser.jpg", Duration.ofMinutes(10));
// In the browser: fetch(send, { method: "PUT", body: file })
```

Links are calculated without asking the server. If people reach it under another address than your program, set `publicEndpoint`.

## Administration

```java
import io.noglobe.client.CreateAccessKeyRequest;
import io.noglobe.client.CreateBucketRequest;
import io.noglobe.client.CreateUserRequest;
import io.noglobe.client.NewAccessKey;
import io.noglobe.client.NoglobeAdmin;
import java.util.List;

NoglobeAdmin admin = NoglobeAdmin.builder()
    .endpoint("https://console.example.com")
    .accessKey(System.getenv("NOGLOBE_ADMIN_ACCESS_KEY"))
    .secretKey(System.getenv("NOGLOBE_ADMIN_SECRET_KEY"))
    .build();

admin.createBucket(new CreateBucketRequest("invoices"));
admin.createUser(new CreateUserRequest("billing").policies(List.of("ReadOnly")));
NewAccessKey key = admin.createAccessKey("billing", new CreateAccessKeyRequest().description("billing job"));
```

This needs a key with [a policy of its own](https://github.com/noglobeio/noglobe-java/blob/main/docs/wiki/Administration.md) that names what it may do. There is a method for each of the 81
calls of the management API.

## Errors

| Exception | When |
|---|---|
| `NoglobeException` | The server refused: `status()`, a stable `code()` such as `NoSuchKey` or `AccessDenied`, and `requestId()` |
| `UncheckedIOException` | No answer, a broken connection, or a local file that cannot be read or written |
| `IllegalArgumentException` | An argument cannot be right |

All are unchecked. Broken connections and overloaded servers are tried again, up to three times, where that does no harm.

## Configuration

| Option of the builder | Meaning |
|---|---|
| `endpoint`, `accessKey`, `secretKey` | Needed |
| `region` | If it is not `us-east-1` |
| `publicEndpoint` | The address in links, if it is another one |
| `httpClient` | A `java.net.http.HttpClient` of your own, for a proxy or the certificates of your company |

Make one object for the whole program. Any number of threads can use it, and there is nothing to close. What the JVM trusts is trusted.

## Versions

The library 0.5 needs noglobe 0.5 or newer. It was tested with Java 17, 21 and 27, Spring Boot 3.5 and 4.2, and Kotlin 2.4. The API may still change until noglobe 1.0. Programs that use the login of
version 0.4 have to be [changed](https://github.com/noglobeio/noglobe-java/blob/main/docs/wiki/Upgrading-from-0.4.md).

## Documentation

- [Overview](https://github.com/noglobeio/noglobe-java/blob/main/docs/wiki/Home.md)
- [Getting started](https://github.com/noglobeio/noglobe-java/blob/main/docs/wiki/Getting-started.md): Gradle, Maven, Kotlin, and what to do when it does not work
- [Send a file to a customer](https://github.com/noglobeio/noglobe-java/blob/main/docs/wiki/Send-a-file-to-a-customer.md): the whole application with Spring Boot
- [Files](https://github.com/noglobeio/noglobe-java/blob/main/docs/wiki/Files.md)
- [Links](https://github.com/noglobeio/noglobe-java/blob/main/docs/wiki/Links.md), also for uploads from a browser
- [Administration](https://github.com/noglobeio/noglobe-java/blob/main/docs/wiki/Administration.md)
- [Errors and retries](https://github.com/noglobeio/noglobe-java/blob/main/docs/wiki/Errors-and-retries.md)
- [Configuration](https://github.com/noglobeio/noglobe-java/blob/main/docs/wiki/Configuration.md): options, certificates, proxies, tests
- [Upgrading from 0.4](https://github.com/noglobeio/noglobe-java/blob/main/docs/wiki/Upgrading-from-0.4.md)
- [The documentation of the server](https://noglobe.io/docs/)

## Contributing

This repository is a copy. The code is written in the [noglobe repository](https://github.com/noglobeio/noglobe), folder `clients/java`; please open issues and pull requests there.

## Licence

[Apache-2.0](https://github.com/noglobeio/noglobe-java/blob/main/LICENSE)
