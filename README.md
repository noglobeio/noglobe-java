# noglobe for Java

[noglobe](https://noglobe.io) is open-source object storage for your own servers, with an
S3-compatible API and a web console. With this library an application stores files, gives
people links to them that end by themselves, and administers the storage.

Java 17 or newer. The only dependency is Jackson.

Gradle:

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

Store a statement for 90 days and mail a link that works for 30:

```java
import io.noglobe.client.NoglobeClient;
import io.noglobe.client.UploadOptions;
import java.time.Duration;

NoglobeClient storage = NoglobeClient.builder()
    .endpoint("https://files.example.com")
    .accessKey(System.getenv("NOGLOBE_ACCESS_KEY"))
    .secretKey(System.getenv("NOGLOBE_SECRET_KEY"))
    .build();

storage.upload("statements", "2026/12/customer-1842.pdf", pdf,
    new UploadOptions().expiresIn(Duration.ofDays(90)));

String link = storage.createLink("statements", "2026/12/customer-1842.pdf",
    Duration.ofDays(30), "Statement December 2026.pdf");
// Put the link into the mail. It opens without an account or a password.
```

Files are private: only this link opens this one file, as often as the customer likes. After
30 days the link ends, after 90 days the server deletes the file. Whoever has the link can open
it, so send it only to the customer; to end it earlier, delete the file or disable the key.

Create the key in the console under **Access keys**, with a policy that allows only what the
application does:

```json
{ "Version": "2012-10-17",
  "Statement": [{ "Effect": "Allow", "Action": ["s3:PutObject", "s3:GetObject"], "Resource": "arn:aws:s3:::statements/*" }] }
```

### With Spring

One object is enough for the whole application, and any number of threads can use it:

```java
@Configuration
class StorageConfig {
  @Bean
  NoglobeClient storage(
      @Value("${noglobe.endpoint}") String endpoint,
      @Value("${noglobe.access-key}") String accessKey,
      @Value("${noglobe.secret-key}") String secretKey) {
    return NoglobeClient.builder().endpoint(endpoint).accessKey(accessKey).secretKey(secretKey).build();
  }
}
```

```java
@Service
class Statements {
  private final NoglobeClient storage;

  Statements(NoglobeClient storage) {
    this.storage = storage;
  }

  /** Returns the link for the mail. */
  String publish(String key, byte[] pdf) {
    storage.upload("statements", key, pdf, new UploadOptions().expiresIn(Duration.ofDays(90)));
    return storage.createLink("statements", key, Duration.ofDays(30));
  }
}
```

## Files

```java
storage.uploadFile("photos", "cat.jpg", Path.of("/tmp/cat.jpg"));
storage.downloadFile("photos", "cat.jpg", Path.of("/tmp/copy.jpg"));

try (InputStream in = storage.download("notes", "todo.txt")) {
  String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
}
ObjectInfo info = storage.getInfo("notes", "todo.txt"); // info.size(), info.expiresAt()
if (storage.exists("notes", "old.txt")) storage.delete("notes", "old.txt");

storage.list("photos", "2026/").forEach(file -> System.out.println(file.key() + " " + file.size()));

// A browser can send a file directly: fetch(address, { method: "PUT", body: file })
String address = storage.createUploadLink("photos", "from-browser.jpg", Duration.ofMinutes(10));
```

`upload` takes a `byte[]`, a `String`, or an `InputStream` with its size. `UploadOptions`:
`contentType`, `metadata`, `expiresIn`, `overwrite(false)`. One upload is at most 5 GiB; for
larger files use an S3 SDK with the same address and key.

## Administration

```java
NoglobeAdmin admin = NoglobeAdmin.builder()
    .endpoint("https://console.example.com").accessKey(accessKey).secretKey(secretKey).build();

admin.createBucket(new CreateBucketRequest("statements"));
admin.createUser(new CreateUserRequest("billing").policies(List.of("ReadOnly")));
NewAccessKey key = admin.createAccessKey("billing", new CreateAccessKeyRequest().description("billing job"));
```

What a call needs is in the constructor of its request, the rest is set by name. For users, keys,
policies and the cluster the access key needs a policy of its own that allows the `iam:` or
`admin:` actions.

## Good to know

- There is nothing to open or close: each request is signed with the access key. Keep the
  secret key on the server, never in a web page or an app.
- If the server refuses something, the call throws a `NoglobeException` with `status()`, a stable
  `code()` such as `NoSuchKey` or `AccessDenied`, and for files a `requestId()` to find it in the
  server's log.
- If there is no answer, or a local file cannot be read, it is an `UncheckedIOException`. You do
  not have to declare or catch anything. Only the stream of `download` throws `IOException`.
- Broken connections and overloaded servers are tried again, up to three times. Uploads from an
  `InputStream` or with `overwrite(false)` are not.
- If people reach the storage under another address than the application, give it as
  `publicEndpoint`: it is used in links.

**Certificates of your company.** What the JVM trusts is trusted. Add the certificate authority to
its trust store with `keytool -importcert -cacerts -alias company -file company-ca.pem`, or name a
store of your own with `-Djavax.net.ssl.trustStore=…`. Or give the client its own `HttpClient`:

```java
HttpClient http = HttpClient.newBuilder()
    .sslContext(sslContext)
    .connectTimeout(Duration.ofSeconds(10))
    .build();

NoglobeClient.builder().httpClient(http) // and the rest as above
```

In Spring Boot, `sslBundles.getBundle("company").createSslContext()` makes the `sslContext` from
`spring.ssl.bundle.pem.company.truststore.certificate=file:/etc/ssl/company-ca.pem`.

## More

- [Using noglobe from applications](https://noglobe.io/docs/clients.html)
- [All calls of the management API](https://noglobe.io/docs/api-reference.html)
- [Start a server](https://noglobe.io/docs/quick-start.html) to try it

Version 0.5 of the library needs noglobe 0.5. The API may still change until noglobe 1.0.

## Licence

[Apache-2.0](https://github.com/noglobeio/noglobe-java/blob/main/LICENSE). The code is written in the
[noglobe repository](https://github.com/noglobeio/noglobe/tree/main/clients); please open
issues and pull requests there.
