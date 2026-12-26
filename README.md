# noglobe client for Java

For the management API of [noglobe](https://noglobe.io): users, policies, keys,
buckets. Java 17 or newer; the only dependency is Jackson.

```kotlin
dependencies {
    implementation("io.noglobe:noglobe-client:0.2.0")
}
```

It is not on Maven Central yet: `gradle publishToMavenLocal` installs it from this
repository (add `mavenLocal()` to your repositories).

Applications that store objects should use the AWS SDK; `s3Settings()` returns what
it needs.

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

- Every call of the console API has a method. What a call requires is in the
  constructor of its request, the rest is set by name.
- A refusal is a `NoglobeException` with `status()` and a stable `code()` such as
  `AccessDenied`.
- `putObject` takes a `BodyPublisher` of known length: `ofFile`, `ofByteArray`.
  Close the stream that `getObject` returns.

Types and calls are generated in the noglobe repository (`node clients/generate.mjs`).
Tests against a fresh server: `NOGLOBE_TEST_ADDRESS=... NOGLOBE_TEST_PASSWORD=... gradle test`
