# Getting started

At the end of this page, a small program has stored a PDF and printed a link that opens it.

You need Java 17 or newer and a noglobe server. If you have no server yet, the
[quick start](https://noglobe.io/docs/quick-start.html) shows how to run one on your own computer; its
address is then `http://localhost:9000`.

1. [Install the library](#1-install-the-library)
2. [Make a bucket and a key](#2-make-a-bucket-and-a-key)
3. [Write the program](#3-write-the-program)
4. [Run it](#4-run-it)
5. [What it does, step by step](#5-what-it-does-step-by-step)

Then: [Kotlin](#kotlin) and [when it does not work](#when-it-does-not-work).

## 1. Install the library

The files below are complete and make an empty folder into a project. In a project that you have already,
only the line with `noglobe-client` is needed.

### Gradle with Kotlin

**`build.gradle.kts`**

```kotlin
plugins { application }

repositories { mavenCentral() }

dependencies {
    implementation("io.noglobe:noglobe-client:0.5.0")
}

application { mainClass = "FirstLink" }
```

### Gradle with Groovy

**`build.gradle`**

```groovy
plugins { id 'application' }

repositories { mavenCentral() }

dependencies {
    implementation 'io.noglobe:noglobe-client:0.5.0'
}

application { mainClass = 'FirstLink' }
```

### Maven

**`pom.xml`**

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.example</groupId>
  <artifactId>first-link</artifactId>
  <version>1.0.0</version>

  <properties>
    <maven.compiler.release>17</maven.compiler.release>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <exec.mainClass>FirstLink</exec.mainClass>
  </properties>

  <dependencies>
    <dependency>
      <groupId>io.noglobe</groupId>
      <artifactId>noglobe-client</artifactId>
      <version>0.5.0</version>
    </dependency>
  </dependencies>
</project>
```

## 2. Make a bucket and a key

Open the address of the server in a browser and sign in. This is the web console.

1. Open **Buckets**, press **Create bucket**, and call it `statements`. It is private: nobody can open its files
   without a key or a link.
2. Open the new bucket and press **Connect an application**.
3. Give the application a name, for example `first program`. Leave **Store files** and **Read files and create links
   to them** switched on. Press **Create key**.
4. The console shows an **access key**, which begins with `NK`, and a **secret key**. The secret is shown only this
   once. Copy both.

This key works for this one bucket only, and only for what you switched on. If it is ever lost, disable it under
**My access keys** and make a new one.

Give the key to your programs as environment variables:

```sh
export NOGLOBE_ACCESS_KEY=NK...
export NOGLOBE_SECRET_KEY=...
```

## 3. Write the program

Put any PDF into the folder of the project and name it `statement.pdf`. Write the address of your server in the
place of `https://files.example.com`.

**`src/main/java/FirstLink.java`**

```java
import io.noglobe.client.NoglobeClient;
import io.noglobe.client.UploadOptions;
import io.noglobe.client.UploadResult;
import java.nio.file.Path;
import java.time.Duration;

public class FirstLink {
  public static void main(String[] args) {
    NoglobeClient storage = NoglobeClient.builder()
        .endpoint("https://files.example.com")
        .accessKey(System.getenv("NOGLOBE_ACCESS_KEY"))
        .secretKey(System.getenv("NOGLOBE_SECRET_KEY"))
        .build();

    UploadResult stored = storage.uploadFile(
        "statements", "2026/12/customer-1842.pdf", Path.of("statement.pdf"),
        new UploadOptions().expiresIn(Duration.ofDays(90)));
    System.out.println("Stored. The server deletes it at " + stored.expiresAt());

    String link = storage.createLink(
        "statements", "2026/12/customer-1842.pdf",
        Duration.ofDays(30), "Statement December 2026.pdf");
    System.out.println(link);
  }
}
```

## 4. Run it

```sh
gradle run                # with Gradle
mvn compile exec:java     # with Maven
```

It prints two lines. The second one is much longer than here:

```text
Stored. The server deletes it at 2027-03-26T18:30:00Z
https://files.example.com/statements/2026/12/customer-1842.pdf?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=...
```

Open the link in a browser, best in a private window: you are not signed in there, and the browser still saves the
file as `Statement December 2026.pdf`. In the console, the file is in the bucket under `2026/12`.

## 5. What it does, step by step

- **`NoglobeClient.builder()…build()`** makes the object that does everything with files. It opens no connection.
  Make one for the whole program and keep it; any number of threads can use it.
- **`uploadFile`** sends the file. The first argument is the bucket, the second the key. The `/` in a key are shown as
  folders in the console; you do not have to make folders.
- **`expiresIn(Duration.ofDays(90))`** tells the server to delete the file after 90 days. Without it, the file stays.
- **`createLink`** makes a link that opens this one file for 30 days. It is calculated in your program, without
  asking the server. With the name at the end the browser saves the file; without it, the browser shows the PDF.

Next: [the whole application with mail and Spring Boot](Send-a-file-to-a-customer.md), or
[everything about files](Files.md).

## Kotlin

The library is used from Kotlin as it is; there is no other package for it. Named arguments do not work,
because the library is written in Java.

**`kotlin/build.gradle.kts`**

```kotlin
plugins {
    kotlin("jvm") version "2.4.10"
    application
}

repositories { mavenCentral() }

dependencies {
    implementation("io.noglobe:noglobe-client:0.5.0")
}

application { mainClass = "FirstLinkKt" }
```

**`kotlin/src/main/kotlin/FirstLink.kt`**

```kotlin
import io.noglobe.client.NoglobeClient
import io.noglobe.client.NoglobeException
import io.noglobe.client.UploadOptions
import java.nio.file.Path
import java.time.Duration

fun main() {
    val storage = NoglobeClient.builder()
        .endpoint("https://files.example.com")
        .accessKey(System.getenv("NOGLOBE_ACCESS_KEY"))
        .secretKey(System.getenv("NOGLOBE_SECRET_KEY"))
        .build()

    val key = "2026/12/customer-1842.pdf"
    storage.uploadFile("statements", key, Path.of("statement.pdf"), UploadOptions().expiresIn(Duration.ofDays(90)))
    println(storage.createLink("statements", key, Duration.ofDays(30), "Statement December 2026.pdf"))

    // A stream is closed by use, and what the server may leave out is null.
    val size = storage.download("statements", key).use { it.readBytes().size }
    val version: String? = storage.getInfo("statements", key).versionId()
    println("$size bytes, version $version")

    try {
        storage.upload("statements", key, "another", UploadOptions().overwrite(false))
    } catch (e: NoglobeException) {
        println(e.code()) // PreconditionFailed
    }
}
```

In coroutines, call the library in `withContext(Dispatchers.IO) { … }`: its methods wait for the server.

## When it does not work

| What you see | What to check |
|---|---|
| `endpoint must be like https://files.example.com` | The address needs `http://` or `https://`, and nothing after the host and the port |
| `accessKey is missing, or it is not an access key`, `secretKey is missing` | The environment variables are not set where the program runs. An IDE does not see those of your terminal |
| `UncheckedIOException` with `ConnectException` | Is the server running, and is the host and the port right? Behind a proxy or a firewall? |
| `SSLHandshakeException`, `unable to find valid certification path` | The certificate comes from an authority that Java does not know: [Configuration](Configuration.md#certificates-of-your-own-authority) |
| `Unrecognized SSL message, plaintext connection?` | The address says `https://`, but the server speaks `http://` there |
| `InvalidAccessKeyId`, `SignatureDoesNotMatch` | A part of the key is missing or was copied wrongly |
| `AccessDenied` | The key may not do this, or it is for another bucket. For a missing file too, if the key may not list: [Files](Files.md#is-there-such-a-file) |
| `NoSuchBucket` | The bucket has another name, or it was not made yet |
| `RequestTimeTooSkewed` | The clock of your computer or of the server is wrong by more than 15 minutes |
| The link opens on your computer, but not for others | `localhost` in the link means the computer of whoever opens it. Use an address that others can reach, or set [`publicEndpoint`](Links.md#another-address-for-people) |

All codes are listed in [Errors and retries](Errors-and-retries.md).
