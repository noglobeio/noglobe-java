package io.noglobe.client;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsServer;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.http.HttpClient;
import java.net.http.HttpTimeoutException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.cert.CertificateFactory;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
import javax.net.ssl.TrustManagerFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Everything that needs no noglobe server; some of it with a small one that misbehaves. */
class OfflineTest {
  private static final String VECTOR = "https://files.example.com/statements/2026/m%C3%BC%C5%9Ft%C9%99ri%201.pdf"
      + "?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=AKIAIOSFODNN7EXAMPLE%2F20260102%2Fus-east-1%2Fs3%2Faws4_request"
      + "&X-Amz-Date=20260102T030405Z&X-Amz-Expires=2592000&X-Amz-SignedHeaders=host"
      + "&response-content-disposition=attachment%3B%20filename%3D%22__xar__.pdf%22%3B%20filename%2A%3DUTF-8%27%27%25C3%2587%25C4%25B1xar%25C4%25B1%25C5%259F.pdf"
      + "&X-Amz-Signature=2a96a70f4aaf81b8a3c3b0c5d7ccce5a92e4a89adb530f809b3f569c6b3af828";

  private final NoglobeClient example = client("https://files.example.com").build();
  private final List<String> requests = new CopyOnWriteArrayList<>();
  private HttpServer server;

  private static NoglobeClient.Builder client(String endpoint) {
    return NoglobeClient.builder()
        .endpoint(endpoint)
        .accessKey("AKIAIOSFODNN7EXAMPLE")
        .secretKey("wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY");
  }

  @Test
  void linkIsTheSameInEveryLanguage() {
    var at = Instant.parse("2026-01-02T03:04:05Z");
    var usual = Locale.getDefault();
    try {
      for (var locale : List.of(Locale.ROOT, Locale.forLanguageTag("az"), Locale.forLanguageTag("ar-u-nu-arab"))) {
        Locale.setDefault(locale);
        assertEquals(VECTOR, client("https://files.example.com").build()
            .createLink("statements", "2026/müştəri 1.pdf", Duration.ofDays(30), "Çıxarış.pdf", at));
      }
    } finally {
      Locale.setDefault(usual);
    }
  }

  @Test
  void linksUseThePublicAddress() {
    var c = client("http://10.0.0.5:9000").publicEndpoint("https://Files.example.com:443/").build();
    assertTrue(c.createLink("b1b", "k", Duration.ofDays(1)).startsWith("https://files.example.com/b1b/k?"));
    assertTrue(c.createUploadLink("b1b", "k", Duration.ofDays(1)).startsWith("https://files.example.com/b1b/k?"));
    assertTrue(client("http://[::1]:9000").build().createLink("b1b", "k", Duration.ofDays(1)).startsWith("http://[::1]:9000/"));
  }

  @Test
  void settingsAreChecked() {
    for (String endpoint : new String[] {null, "", "files.example.com", "ftp://x", "https://x/path", "https://u:p@x", "https://x?a",
        "https://x#a", "https://", "https://x:99999"}) {
      var e = assertThrows(IllegalArgumentException.class, () -> client(endpoint).build(), endpoint);
      assertEquals("endpoint must be like https://files.example.com", e.getMessage());
    }
    assertThrows(IllegalArgumentException.class, () -> client("https://x").publicEndpoint("x").build());
    assertThrows(IllegalArgumentException.class, () -> client("https://x").accessKey("").build());
    assertThrows(IllegalArgumentException.class, () -> client("https://x").secretKey(null).build());
    assertThrows(IllegalArgumentException.class, () -> NoglobeAdmin.builder().endpoint("https://x").build());
  }

  @Test
  void argumentsAreChecked() {
    var day = Duration.ofDays(1);
    assertThrows(IllegalArgumentException.class, () -> example.createLink("b1b", "k", Duration.ofDays(367)));
    assertThrows(IllegalArgumentException.class, () -> example.createLink("b1b", "k", Duration.ofMillis(999)));
    assertThrows(IllegalArgumentException.class, () -> example.createUploadLink("b1b", "k", Duration.ofDays(8)));
    assertThrows(IllegalArgumentException.class, () -> new UploadOptions().expiresIn(Duration.ofSeconds(59)));
    assertThrows(IllegalArgumentException.class, () -> new UploadOptions().expiresIn(Duration.ofDays(3651)));
    for (String key : new String[] {null, "", "a/../b", ".", "a/..", "half \ud83d"}) {
      assertThrows(IllegalArgumentException.class, () -> example.createLink("b1b", key, day), key);
      assertThrows(IllegalArgumentException.class, () -> example.getInfo("b1b", key), key);
    }
    assertThrows(IllegalArgumentException.class, () -> example.createLink("a/b", "k", day));
    assertThrows(IllegalArgumentException.class, () -> example.list("a/b"));
    assertThrows(IllegalArgumentException.class, () -> new UploadOptions().metadata(Map.of("a b", "x")));
    assertThrows(IllegalArgumentException.class, () -> new UploadOptions().metadata(Map.of("a", "ə")));
    assertThrows(IllegalArgumentException.class, () -> new UploadOptions().metadata(Map.of("a", "x\r\nb: c")));
    assertThrows(IllegalArgumentException.class, () -> new UploadOptions().contentType("a\nb"));
    var admin = NoglobeAdmin.builder().endpoint("https://x").accessKey("a").secretKey("b").build();
    assertThrows(IllegalArgumentException.class, () -> admin.getBucket(""));
    assertThrows(IllegalArgumentException.class, () -> admin.request("GET", "/buckets?a=b"));
  }

  @Test
  void typesComeFromTheEnding() {
    assertEquals("application/pdf", Texts.contentType("a/B.PDF"));
    assertEquals("text/plain; charset=utf-8", Texts.contentType("a.b.txt"));
    for (String key : List.of("pdf", "a.pdf/b", "a.", "a.unknown")) {
      assertEquals("application/octet-stream", Texts.contentType(key), key);
    }
  }

  @Test
  void secretsAreNotPrinted() {
    var key = new NewAccessKey("ID", "robot", "active", 1, null, false, "", "SECRET");
    assertFalse((example + " " + key).contains("SECRET") || example.toString().contains("EXAMPLE"));
    assertEquals("NoglobeClient[https://files.example.com]", example.toString());
  }

  @Test
  void errorsAreReadCarefully() throws Exception {
    assertEquals("a<b&\"é", Xml.parse("<Error><Message>a&lt;b&amp;&quot;&#233;</Message></Error>".getBytes("UTF-8")).text("Message", ""));
    var bomb = "<!DOCTYPE x [<!ENTITY e SYSTEM \"file:///etc/hosts\">]><Error><Code>&e;</Code></Error>";
    assertThrows(Xml.Malformed.class, () -> Xml.parse(bomb.getBytes("UTF-8")));
  }

  // ---- with a server that misbehaves

  private interface Handler {
    void handle(HttpExchange x, int attempt) throws IOException;
  }

  private NoglobeClient.Builder against(Handler handler) throws IOException {
    server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    server.setExecutor(Executors.newCachedThreadPool(r -> {
      var t = new Thread(r);
      t.setDaemon(true);
      return t;
    }));
    server.createContext("/", x -> {
      byte[] body = x.getRequestBody().readAllBytes();
      requests.add(x.getRequestMethod() + " " + x.getRequestURI().toASCIIString() + " " + new String(body));
      try (x) {
        handler.handle(x, requests.size());
      }
    });
    server.start();
    return client("http://localhost:" + server.getAddress().getPort());
  }

  @AfterEach
  void stop() {
    if (server != null) {
      server.stop(0);
    }
  }

  private static void answer(HttpExchange x, int status, String text) throws IOException {
    x.getResponseHeaders().set("x-amz-request-id", "R1");
    x.sendResponseHeaders(status, text.isEmpty() ? -1 : text.length());
    x.getResponseBody().write(text.getBytes());
  }

  @Test
  void overloadedServerIsAskedAgain() throws Exception {
    var c = against((x, attempt) -> answer(x, attempt < 3 ? 503 : 200, "")).build();
    c.upload("b1b", "a b", "hello");
    assertEquals(List.of("PUT /b1b/a%20b hello", "PUT /b1b/a%20b hello", "PUT /b1b/a%20b hello"), requests);
  }

  @Test
  void threeAttemptsAreEnough() throws Exception {
    var c = against((x, attempt) -> answer(x, 502, "<html>Bad gateway")).build();
    var e = assertThrows(NoglobeException.class, () -> c.delete("b1b", "k"));
    assertEquals("502 Unknown status 502 R1", e.status() + " " + e.code() + " " + e.getMessage() + " " + e.requestId());
    assertEquals(3, requests.size());
  }

  @Test
  void brokenConnectionIsTriedAgain() throws Exception {
    // Closing an exchange without an answer ends the connection.
    var c = against((x, attempt) -> { if (attempt > 1) answer(x, 200, ""); }).build();
    c.upload("b1b", "k", "hello");
    assertEquals(2, requests.size());
  }

  @Test
  void whatCouldHappenTwiceIsNotTriedAgain() throws Exception {
    var builder = against((x, attempt) -> answer(x, 503, ""));
    var c = builder.build();
    assertThrows(NoglobeException.class, () -> c.upload("b1b", "k", "x", new UploadOptions().overwrite(false)));
    assertEquals(1, requests.size());
    assertThrows(NoglobeException.class, () -> c.upload("b1b", "k", new ByteArrayInputStream(new byte[] {'x'}), 1));
    assertEquals(2, requests.size());
    var admin = NoglobeAdmin.builder().endpoint("http://localhost:" + server.getAddress().getPort()).accessKey("a").secretKey("b").build();
    assertThrows(NoglobeException.class, () -> admin.createBucket(new CreateBucketRequest("photos")));
    assertEquals(3, requests.size());
    assertThrows(NoglobeException.class, admin::listBuckets);
    assertEquals(6, requests.size());
  }

  @Test
  void redirectsAreNotFollowed() throws Exception {
    var c = against((x, attempt) -> {
      x.getResponseHeaders().set("location", "/other");
      answer(x, 307, "");
    }).build();
    assertEquals(307, assertThrows(NoglobeException.class, () -> c.download("b1b", "k")).status());
    assertEquals(1, requests.size());
  }

  @Test
  void halfADownloadDoesNotAppear(@TempDir Path dir) throws Exception {
    var c = against((x, attempt) -> {
      x.sendResponseHeaders(200, 10);
      x.getResponseBody().write(new byte[5]);
      x.getResponseBody().flush();
    }).build();
    Files.writeString(dir.resolve("old"), "old");
    assertThrows(UncheckedIOException.class, () -> c.downloadFile("b1b", "k", dir.resolve("old")));
    assertThrows(UncheckedIOException.class, () -> c.downloadFile("b1b", "k", dir.resolve("new")));
    assertArrayEquals(new String[] {"old"}, dir.toFile().list());
    assertEquals("old", Files.readString(dir.resolve("old")));
  }

  @Test
  void silenceIsNotWaitedForForever() throws Exception {
    var builder = against((x, attempt) -> {
      if (x.getRequestURI().getPath().endsWith("slow")) {
        // Slower than the limit as a whole, but there is always something.
        x.sendResponseHeaders(200, 8);
        for (int i = 0; i < 8; i++) {
          x.getResponseBody().write(i);
          x.getResponseBody().flush();
          sleep(100);
        }
        return;
      }
      if (x.getRequestURI().getPath().endsWith("body")) {
        x.sendResponseHeaders(200, 8);
        x.getResponseBody().write(1);
        x.getResponseBody().flush();
      }
      sleep(3000);
    });
    builder.idle = Duration.ofMillis(500);
    var c = builder.build();
    try (var in = c.download("b1b", "slow")) {
      assertEquals(8, in.readAllBytes().length);
    }
    try (var in = c.download("b1b", "body")) {
      assertThrows(HttpTimeoutException.class, in::readAllBytes);
    }
    var e = assertThrows(UncheckedIOException.class,
        () -> c.upload("b1b", "never", "x", new UploadOptions().overwrite(false)));
    assertInstanceOf(HttpTimeoutException.class, e.getCause());
    // Sending may take longer than the limit too, as long as it goes on.
    assertThrows(UncheckedIOException.class, () -> c.upload("b1b", "never", new Slow(8, 100), 8));
    assertEquals(8, requests.get(requests.size() - 1).split(" ", 3)[2].length());
  }

  /** So many bytes, each after a pause. */
  private static final class Slow extends InputStream {
    private int left;
    private final int pause;

    Slow(int size, int pause) {
      this.left = size;
      this.pause = pause;
    }

    @Override
    public int read() {
      sleep(pause);
      return left-- > 0 ? 'x' : -1;
    }

    @Override
    public int read(byte[] to, int from, int most) {
      int b = read();
      if (b == -1) {
        return -1;
      }
      to[from] = (byte) b;
      return 1;
    }
  }

  private static void sleep(int millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  @Test
  void interruptionStaysVisible() throws Exception {
    var c = against((x, attempt) -> sleep(3000)).build();
    var me = Thread.currentThread();
    var other = new Thread(() -> {
      sleep(300);
      me.interrupt();
    });
    other.start();
    var e = assertThrows(UncheckedIOException.class, () -> c.exists("b1b", "k"));
    assertInstanceOf(InterruptedIOException.class, e.getCause());
    assertTrue(Thread.interrupted());
    assertEquals(1, requests.size());
  }

  /** What the README shows for the certificate authority of a company. */
  @Test
  void ownCertificateAuthority(@TempDir Path dir) throws Exception {
    var store = dir.resolve("store");
    var keytool = Path.of(System.getProperty("java.home"), "bin", "keytool").toString();
    var made = new ProcessBuilder(keytool, "-genkeypair", "-keystore", store.toString(), "-storepass", "changeit",
        "-alias", "a", "-keyalg", "EC", "-dname", "CN=localhost", "-ext", "san=dns:localhost").inheritIO().start();
    assertEquals(0, made.waitFor());
    var keys = KeyStore.getInstance(store.toFile(), "changeit".toCharArray());
    var pem = Files.write(dir.resolve("ca.pem"), keys.getCertificate("a").getEncoded());

    var own = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
    own.init(keys, "changeit".toCharArray());
    var tls = SSLContext.getInstance("TLS");
    tls.init(own.getKeyManagers(), null, null);
    var https = HttpsServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    https.setHttpsConfigurator(new HttpsConfigurator(tls));
    https.createContext("/", x -> {
      try (x) {
        answer(x, 200, "");
      }
    });
    https.start();
    server = https;

    var trusted = KeyStore.getInstance(KeyStore.getDefaultType());
    trusted.load(null, null);
    try (var in = Files.newInputStream(pem)) {
      trusted.setCertificateEntry("company", CertificateFactory.getInstance("X.509").generateCertificate(in));
    }
    var trust = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
    trust.init(trusted);
    var context = SSLContext.getInstance("TLS");
    context.init(null, trust.getTrustManagers(), null);

    var address = "https://localhost:" + https.getAddress().getPort();
    var http = HttpClient.newBuilder().sslContext(context).build();
    assertTrue(client(address).httpClient(http).build().exists("b1b", "k"));
    var e = assertThrows(UncheckedIOException.class, () -> client(address).build().exists("b1b", "k"));
    assertInstanceOf(SSLException.class, e.getCause());
    var follows = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
    assertThrows(IllegalArgumentException.class, () -> client(address).httpClient(follows).build());
  }

  @Test
  void nobodyThere() throws Exception {
    int port;
    try (var s = new ServerSocket(0)) {
      port = s.getLocalPort();
    }
    var e = assertThrows(UncheckedIOException.class, () -> client("http://127.0.0.1:" + port).build().exists("b1b", "k"));
    assertInstanceOf(java.net.ConnectException.class, e.getCause());
  }

  @Test
  void failureOfTheStreamIsTold() throws Exception {
    var c = against((x, attempt) -> answer(x, 200, "")).build();
    var broken = new InputStream() {
      @Override
      public int read() throws IOException {
        throw new IOException("the disk is gone");
      }

      @Override
      public int read(byte[] to, int from, int most) throws IOException {
        return read();
      }
    };
    var e = assertThrows(UncheckedIOException.class, () -> c.upload("b1b", "k", broken, 5));
    assertEquals("the disk is gone", e.getCause().getMessage());
  }
}
