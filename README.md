# noglobe client for Java

[noglobe](https://noglobe.io) is open-source object storage for your own servers, with an
S3-compatible API and a web console. This library is for its management API: buckets,
users, access keys, policies, replication, the cluster. It covers everything the console
can do.

## Install

Java 17 or newer. The only dependency is Jackson. The library is not on Maven Central yet:
clone this repository, run `gradle publishToMavenLocal`, and add `mavenLocal()` to your
repositories.

```kotlin
dependencies {
    implementation("io.noglobe:noglobe-client:0.4.0")
}
```

## Example

```java
var c = new Noglobe("https://storage.example.com");
c.login("admin", password, new SecondFactor.Secret(totpSecret));

c.createBucket(new CreateBucketRequest("photos").versioning(true));
c.createUser(new CreateUserRequest("website").policies(List.of("ReadOnly")));
var key = c.createKey("website", new CreateKeyRequest().description("web server"));

var s = c.s3Settings(key, "us-east-1");
var s3 = S3Client.builder()
    .endpointOverride(URI.create(s.endpoint())).region(Region.of(s.region())).forcePathStyle(true)
    .credentialsProvider(StaticCredentialsProvider.create(
        AwsBasicCredentials.create(s.accessKeyId(), s.secretAccessKey())))
    .build();

c.logout();
```

The same in Kotlin:

```kotlin
val c = Noglobe("https://storage.example.com")
c.login("admin", password, SecondFactor.Secret(totpSecret))
c.createBucket(CreateBucketRequest("photos").versioning(true))
```

Applications that store objects should use the AWS SDK; `s3Settings()` returns what it
needs.

## Good to know

- Every call of the console API has a method. What a call requires is in the
  constructor of its request, the rest is set by name.
- A refusal is a `NoglobeException` with `status()` and a stable `code()` such as
  `AccessDenied`.
- `putObject` takes a `BodyPublisher` of known length: `ofFile`, `ofByteArray`.
  Close the stream that `getObject` returns.

Types and calls are generated in the noglobe repository (`node clients/generate.mjs`).
Tests against a fresh server: `NOGLOBE_TEST_ADDRESS=... NOGLOBE_TEST_PASSWORD=... gradle test`

## More

- [Using noglobe from applications](https://noglobe.io/docs/clients.html)
- [The management API](https://noglobe.io/docs/console-api.html) and
  [all of its calls](https://noglobe.io/docs/api-reference.html)
- [Start a server](https://noglobe.io/docs/quick-start.html) to try it

The version of the library follows its own count; it works with noglobe 0.4. The API may
still change until noglobe 1.0.

## Licence

[Apache-2.0](LICENSE). The code is written in the
[noglobe repository](https://github.com/noglobeio/noglobe/tree/main/clients); please open
issues and pull requests there.
