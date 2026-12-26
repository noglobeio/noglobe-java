# Configuration

- [All options](#all-options)
- [One object for the whole program](#one-object-for-the-whole-program)
- [An HttpClient of your own](#an-httpclient-of-your-own)
- [Certificates of your own authority](#certificates-of-your-own-authority)
- [Proxies](#proxies)
- [Testing an application](#testing-an-application)

## All options

Both classes have a builder. Nothing is read from the environment or from files by itself.

```java
import io.noglobe.client.NoglobeClient;
import java.net.http.HttpClient;

NoglobeClient storage = NoglobeClient.builder()
    .endpoint("https://files.example.com")
    .publicEndpoint("https://files.example.com")
    .accessKey(System.getenv("NOGLOBE_ACCESS_KEY"))
    .secretKey(System.getenv("NOGLOBE_SECRET_KEY"))
    .region("us-east-1")
    .httpClient(HttpClient.newHttpClient())
    .build();
```

| Option | Needed | Meaning |
|---|---|---|
| `endpoint` | yes | The address of the server: `http://` or `https://`, the host, and the port if it is not the usual one. Nothing after that |
| `accessKey`, `secretKey` | yes | The two parts of the access key |
| `region` | no | Only if the server was configured with another one than `us-east-1` |
| `publicEndpoint` | no | The address in links, if people reach the server under another one: [Links](Links.md#another-address-for-people). Only `NoglobeClient` has it |
| `httpClient` | no | An [`HttpClient` of your own](#an-httpclient-of-your-own) |

`NoglobeClient` needs the address of the S3 API, and `NoglobeAdmin` that of the console. On a single server both are the same.

`build()` checks the options and throws an `IllegalArgumentException` if one cannot be right. It does not ask the server. Whether the key is right shows at
the first request; a program that wants to know when it starts can call `storage.exists("statements", "anything")`, which throws if the key is wrong.

**Where the secret key belongs.** Give it to the program as an environment variable or from the store for secrets that you use. It never belongs into the source code,
into a mobile app or into a web page. `toString()` of the clients shows the address only.

## One object for the whole program

Make one `NoglobeClient` when the program starts, and use it everywhere. It cannot be changed any more, and any number of threads may use it at the same time. It keeps
connections open and uses them again, which a new object for each file would not. There is nothing to close; its threads do not keep a program running.

Every call waits for the server. To upload many files at once, use the threads of Java:

```java
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

ExecutorService pool = Executors.newFixedThreadPool(8);
try {
  List<Future<?>> uploads = IntStream.range(0, 100)
      .<Future<?>>mapToObj(i -> pool.submit(() -> storage.upload("statements", "many/" + i + ".txt", "file " + i)))
      .toList();
  for (Future<?> upload : uploads) upload.get(); // throws if the upload failed
} finally {
  pool.shutdown();
}
```

About ten at a time is a good beginning. In Java 21, virtual threads (`Executors.newVirtualThreadPerTaskExecutor()`) work as well; limit how many files you send at once then too, for
example with a `Semaphore`.

In a program that is written for coroutines or reactive streams, call the library on a thread that may wait: `Dispatchers.IO` in Kotlin, `Schedulers.boundedElastic()` in Reactor.

## An HttpClient of your own

The library uses the `java.net.http.HttpClient` of Java. Give it your own for a proxy, for special certificates, or for another limit for connecting:

```java
import io.noglobe.client.NoglobeClient;
import java.net.http.HttpClient;
import java.time.Duration;

HttpClient http = HttpClient.newBuilder()
    .connectTimeout(Duration.ofSeconds(3))
    .build();

NoglobeClient quick = NoglobeClient.builder()
    .endpoint("https://files.example.com")
    .accessKey(System.getenv("NOGLOBE_ACCESS_KEY"))
    .secretKey(System.getenv("NOGLOBE_SECRET_KEY"))
    .httpClient(http)
    .build();
```

- Set `connectTimeout`: without it, your client waits as long as the system does. The 10 seconds are only in the client that the library makes.
- It must not follow redirects. That is how Java makes it; with `followRedirects(NORMAL)` you get an `IllegalArgumentException`.
- One `HttpClient` can serve `NoglobeClient`, `NoglobeAdmin` and the rest of your program.

## Certificates of your own authority

Inside a company, servers often have certificates from an authority of the company. Java does not know it, and the first request fails with `SSLHandshakeException`:
`unable to find valid certification path`. Get the certificate of the authority as a file, here `company-ca.pem`, and choose one of these ways. Checking certificates cannot
be switched off.

### For all programs of this Java

```sh
keytool -importcert -cacerts -storepass changeit -noprompt -alias company -file company-ca.pem
```

This changes the installation of Java, so it has to be done again after an update. In a container, put the line into the `Dockerfile`.

### For one program

```sh
cp "$JAVA_HOME/lib/security/cacerts" company.p12
keytool -importcert -keystore company.p12 -storepass changeit -noprompt -alias company -file company-ca.pem
java -Djavax.net.ssl.trustStore=company.p12 -Djavax.net.ssl.trustStorePassword=changeit -jar app.jar
```

The copy keeps the authorities that Java knows. Without it, the program would trust yours alone.

### In the code

```java
import io.noglobe.client.NoglobeClient;
import java.io.InputStream;
import java.net.http.HttpClient;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.cert.CertificateFactory;
import java.time.Duration;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;

KeyStore authorities = KeyStore.getInstance(KeyStore.getDefaultType());
authorities.load(null, null);
try (InputStream in = Files.newInputStream(Path.of("company-ca.pem"))) {
  authorities.setCertificateEntry("company", CertificateFactory.getInstance("X.509").generateCertificate(in));
}
TrustManagerFactory trust = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
trust.init(authorities);
SSLContext tls = SSLContext.getInstance("TLS");
tls.init(null, trust.getTrustManagers(), null);

NoglobeClient company = NoglobeClient.builder()
    .endpoint("https://files.example.com")
    .accessKey(System.getenv("NOGLOBE_ACCESS_KEY"))
    .secretKey(System.getenv("NOGLOBE_SECRET_KEY"))
    .httpClient(HttpClient.newBuilder().sslContext(tls).connectTimeout(Duration.ofSeconds(10)).build())
    .build();
```

This client trusts the authority of the company and no other.

### With Spring Boot

Spring Boot calls a set of certificates a *bundle*. Describe it in the settings:

**`src/main/resources/application-company.yml`**

```yaml
spring:
  ssl:
    bundle:
      pem:
        company:
          truststore:
            certificate: file:/etc/ssl/company-ca.pem
```

A file with this name is read when the profile `company` is active, for example with `SPRING_PROFILES_ACTIVE=company`. You can also put the lines into your `application.yml`. Then give the
bundle to the client. This class takes the place of the one in the [example](Send-a-file-to-a-customer.md#the-connection-to-noglobe):

**`src/main/java/com/example/statements/NoglobeConfig.java`**

```java
package com.example.statements;

import io.noglobe.client.NoglobeAdmin;
import io.noglobe.client.NoglobeClient;
import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(NoglobeProperties.class)
public class NoglobeConfig {
  private final HttpClient http;

  NoglobeConfig(SslBundles bundles) {
    http = HttpClient.newBuilder()
        .sslContext(bundles.getBundle("company").createSslContext())
        .connectTimeout(Duration.ofSeconds(10))
        .build();
  }

  @Bean
  NoglobeClient storage(NoglobeProperties settings) {
    return NoglobeClient.builder()
        .endpoint(settings.endpoint())
        .publicEndpoint(settings.publicEndpoint())
        .accessKey(settings.accessKey())
        .secretKey(settings.secretKey())
        .httpClient(http)
        .build();
  }

  @Bean
  @ConditionalOnProperty("noglobe.admin.access-key")
  NoglobeAdmin storageAdmin(NoglobeProperties settings) {
    return NoglobeAdmin.builder()
        .endpoint(settings.admin().endpoint())
        .accessKey(settings.admin().accessKey())
        .secretKey(settings.admin().secretKey())
        .httpClient(http)
        .build();
  }
}
```

## Proxies

The library uses the proxy that Java is told to use:

```sh
java -Dhttps.proxyHost=proxy.example.com -Dhttps.proxyPort=3128 -jar app.jar
```

For an address with `http://`, the settings are `http.proxyHost` and `http.proxyPort`. For this library alone, set it in the code:

```java
import io.noglobe.client.NoglobeClient;
import java.net.InetSocketAddress;
import java.net.ProxySelector;
import java.net.http.HttpClient;
import java.time.Duration;

NoglobeClient behindProxy = NoglobeClient.builder()
    .endpoint("https://files.example.com")
    .accessKey(System.getenv("NOGLOBE_ACCESS_KEY"))
    .secretKey(System.getenv("NOGLOBE_SECRET_KEY"))
    .httpClient(HttpClient.newBuilder()
        .proxy(ProxySelector.of(new InetSocketAddress("proxy.example.com", 3128)))
        .connectTimeout(Duration.ofSeconds(10))
        .build())
    .build();
```

Proxies with a user name and a password were not tested.

A proxy **in front of the server**, such as nginx, must pass on the path and the header `Host` unchanged, because both are signed. The
[documentation of the server](https://noglobe.io/docs/configuration.html) has examples.

## Testing an application

### Without a server

Let Mockito replace the client. `NoglobeClient` is a `final` class, which needs Mockito 5 or newer; Spring Boot has had it since version 3.1. Links need no server at all: a real client with an
invented key makes them.

Here is a class of an application:

**`src/main/java/com/example/Receipts.java`**

```java
package com.example;

import io.noglobe.client.NoglobeClient;
import io.noglobe.client.NoglobeException;
import io.noglobe.client.UploadOptions;
import java.time.Duration;

public class Receipts {
  private final NoglobeClient storage;

  public Receipts(NoglobeClient storage) {
    this.storage = storage;
  }

  /** Stores a receipt once. Returns false if it was there already. */
  public boolean store(String number, byte[] pdf) {
    try {
      storage.upload("receipts", number + ".pdf", pdf, new UploadOptions().overwrite(false));
      return true;
    } catch (NoglobeException e) {
      if (e.code().equals("PreconditionFailed")) {
        return false;
      }
      throw e;
    }
  }

  public String link(String number) {
    return storage.createLink("receipts", number + ".pdf", Duration.ofHours(1));
  }
}
```

And its test, with JUnit and Mockito:

**`src/test/java/com/example/ReceiptsTest.java`**

```java
package com.example;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.noglobe.client.NoglobeClient;
import io.noglobe.client.NoglobeException;
import io.noglobe.client.UploadOptions;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.junit.jupiter.api.Test;

class ReceiptsTest {
  private final NoglobeClient storage = mock(NoglobeClient.class);
  private final Receipts receipts = new Receipts(storage);

  @Test
  void aReceiptIsStoredOnce() {
    when(storage.upload(eq("receipts"), eq("17.pdf"), any(byte[].class), any(UploadOptions.class)))
        .thenReturn(null)
        .thenThrow(new NoglobeException(412, "PreconditionFailed", "it is there", ""));
    assertTrue(receipts.store("17", new byte[1]));
    assertFalse(receipts.store("17", new byte[1]));
  }

  @Test
  void aBrokenConnectionIsNotHidden() {
    when(storage.upload(any(), any(), any(byte[].class), any()))
        .thenThrow(new UncheckedIOException(new IOException("the connection broke")));
    assertThrows(UncheckedIOException.class, () -> receipts.store("17", new byte[1]));
  }

  @Test
  void aLinkNeedsNoServer() {
    var real = NoglobeClient.builder().endpoint("https://files.example.com").accessKey("test").secretKey("test").build();
    assertTrue(new Receipts(real).link("17").startsWith("https://files.example.com/receipts/17.pdf?"));
  }
}
```

### Against a real server

Start one with Docker as in the [quick start](https://noglobe.io/docs/quick-start.html), and make a bucket and a key for tests. This test runs where the environment has them, and is skipped
everywhere else:

**`src/test/java/com/example/ReceiptsServerTest.java`**

```java
package com.example;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.noglobe.client.NoglobeClient;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

@EnabledIfEnvironmentVariable(named = "NOGLOBE_ENDPOINT", matches = ".+")
class ReceiptsServerTest {
  private final NoglobeClient storage = NoglobeClient.builder()
      .endpoint(System.getenv("NOGLOBE_ENDPOINT"))
      .accessKey(System.getenv("NOGLOBE_ACCESS_KEY"))
      .secretKey(System.getenv("NOGLOBE_SECRET_KEY"))
      .build();

  @Test
  void aReceiptIsStoredOnce() throws Exception {
    String number = UUID.randomUUID().toString(); // each run has its own file
    var receipts = new Receipts(storage);
    assertTrue(receipts.store(number, new byte[] {1, 2, 3}));
    assertFalse(receipts.store(number, new byte[] {4}));
    try (var in = storage.download("receipts", number + ".pdf")) {
      assertArrayEquals(new byte[] {1, 2, 3}, in.readAllBytes());
    }
  }
}
```

The dependencies for both:

**`build.gradle.kts`**

```kotlin
plugins { java }

repositories { mavenCentral() }

dependencies {
    implementation("io.noglobe:noglobe-client:0.5.0")
    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")
    testImplementation("org.mockito:mockito-core:5.20.0")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test { useJUnitPlatform() }
```

A test of a whole Spring Boot application is on the page [Send a file to a customer](Send-a-file-to-a-customer.md#tests).
