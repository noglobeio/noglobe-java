package io.noglobe.client;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Client for the management API of noglobe. For objects, use an S3 SDK with the settings from {@link
 * #s3Settings}. Safe for use by several threads after signing in.
 */
public final class Noglobe extends Calls {
  private static final JsonMapper JSON =
      JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();

  private final String origin;
  private final HttpClient http;
  private volatile String cookie;
  private volatile String csrf;

  /**
   * With sensible settings.
   *
   * @param address for example {@code https://storage.example.com}
   */
  public Noglobe(String address) {
    this(address, HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)));
  }

  /**
   * With HTTP settings of your own, for example another certificate authority.
   *
   * @param address for example {@code https://storage.example.com}
   * @param http settings; redirects are switched off
   */
  public Noglobe(String address, HttpClient.Builder http) {
    URI u = URI.create(address);
    boolean known = "http".equals(u.getScheme()) || "https".equals(u.getScheme());
    if (!known || u.getAuthority() == null || u.getUserInfo() != null) {
      throw new IllegalArgumentException("not a server address: " + address);
    }
    this.origin = u.getScheme() + "://" + u.getAuthority();
    // The API never redirects; following one could give away the session.
    this.http = http.followRedirects(HttpClient.Redirect.NEVER).version(HttpClient.Version.HTTP_1_1).build();
  }

  /** Sign in to an account without a second factor. */
  public Session login(String user, String password) throws IOException, InterruptedException {
    return login(user, password, null);
  }

  /** Sign in. {@code mfa} is needed if the account has a second factor. */
  public Session login(String user, String password, SecondFactor mfa) throws IOException, InterruptedException {
    Session s = call("POST", "/auth/login", Map.of("user", user, "password", password), Session.class);
    if (!"mfa_required".equals(s.status())) {
      return s;
    }
    Map<String, String> body;
    if (mfa instanceof SecondFactor.Secret f) {
      body = Map.of("code", totp(f.secret(), Instant.now()));
    } else if (mfa instanceof SecondFactor.Code f) {
      body = Map.of("code", f.code());
    } else if (mfa instanceof SecondFactor.RecoveryCode f) {
      body = Map.of("recovery_code", f.code());
    } else {
      throw new NoglobeException(401, "MfaRequired", "this account needs a second factor");
    }
    return call("POST", "/auth/mfa", body, Session.class);
  }

  /** End the session. */
  public void logout() throws IOException, InterruptedException {
    call("POST", "/auth/logout", Map.of(), Void.class);
    cookie = null;
    csrf = null;
  }

  /** Settings for an S3 SDK with this access key. */
  public S3Settings s3Settings(NewAccessKey key, String region) {
    return new S3Settings(origin, region, key.accessKeyId(), key.secretKey());
  }

  /** The TOTP code for a secret in base32 at a time. */
  public static String totp(String secret, Instant at) {
    ByteArrayOutputStream key = new ByteArrayOutputStream();
    int bits = 0;
    int have = 0;
    for (char c : secret.toUpperCase(java.util.Locale.ROOT).replaceAll("[\\s=-]", "").toCharArray()) {
      int v = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567".indexOf(c);
      if (v < 0) {
        throw new IllegalArgumentException("the TOTP secret is not base32");
      }
      bits = (bits << 5 | v) & 0xfff;
      have += 5;
      if (have >= 8) {
        have -= 8;
        key.write(bits >> have);
      }
    }
    try {
      Mac mac = Mac.getInstance("HmacSHA1");
      mac.init(new SecretKeySpec(key.toByteArray(), "HmacSHA1"));
      ByteBuffer h = ByteBuffer.wrap(mac.doFinal(ByteBuffer.allocate(8).putLong(at.getEpochSecond() / 30).array()));
      return String.format("%06d", (h.getInt(h.get(19) & 15) & 0x7fffffff) % 1_000_000);
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException(e);
    }
  }

  @Override
  <T> T call(String method, String path, Object body, Class<T> type) throws IOException, InterruptedException {
    var data = body == null ? null : HttpRequest.BodyPublishers.ofByteArray(JSON.writeValueAsBytes(body));
    return read(send(method, path, data, "application/json"), type);
  }

  @Override
  <T> T upload(String method, String path, HttpRequest.BodyPublisher data, Class<T> type)
      throws IOException, InterruptedException {
    if (data.contentLength() < 0) {
      throw new IllegalArgumentException("the server needs to know the length; use ofFile() or ofByteArray()");
    }
    return read(send(method, path, data, "application/octet-stream"), type);
  }

  @Override
  InputStream stream(String method, String path) throws IOException, InterruptedException {
    return send(method, path, null, null);
  }

  @Override
  String path(String template, String... values) {
    String out = template;
    for (String v : values) {
      int from = out.indexOf('{');
      out = out.substring(0, from) + escape(v) + out.substring(out.indexOf('}') + 1);
    }
    return out;
  }

  @Override
  String query(Object... pairs) {
    StringBuilder out = new StringBuilder();
    for (int i = 0; i < pairs.length; i += 2) {
      if (pairs[i + 1] != null) {
        out.append(out.isEmpty() ? '?' : '&').append(pairs[i]).append('=').append(escape(pairs[i + 1].toString()));
      }
    }
    return out.toString();
  }

  /** Also escapes braces, so that a value is never taken for a place in a path. */
  private static String escape(String v) {
    return URLEncoder.encode(v, StandardCharsets.UTF_8).replace("+", "%20");
  }

  private InputStream send(String method, String path, HttpRequest.BodyPublisher body, String type)
      throws IOException, InterruptedException {
    var none = HttpRequest.BodyPublishers.noBody();
    var r = HttpRequest.newBuilder(URI.create(origin + "/_noglobe/v1" + path)).method(method, body == null ? none : body);
    r.header("Origin", origin);
    if (body != null) {
      r.header("Content-Type", type);
    }
    if (cookie != null) {
      r.header("Cookie", cookie);
    }
    if (csrf != null && !"GET".equals(method)) {
      r.header("X-CSRF-Token", csrf);
    }
    HttpResponse<InputStream> a = http.send(r.build(), HttpResponse.BodyHandlers.ofInputStream());
    a.headers().firstValue("set-cookie").ifPresent(v -> cookie = v.split(";", 2)[0]);
    if (a.statusCode() / 100 == 2) {
      return a.body();
    }
    try (InputStream in = a.body()) {
      String text = new String(in.readNBytes(1 << 16), StandardCharsets.UTF_8);
      JsonNode e;
      try {
        e = JSON.readTree(text);
      } catch (IOException notJson) {
        e = JSON.createObjectNode();
      }
      String message = text.substring(0, Math.min(text.length(), 200));
      throw new NoglobeException(
          a.statusCode(), e.path("error").asText("Unknown"), e.path("message").asText(message));
    }
  }

  private <T> T read(InputStream answer, Class<T> type) throws IOException {
    try (answer) {
      byte[] text = answer.readAllBytes();
      if (text.length == 0) {
        return null;
      }
      JsonNode n = JSON.readTree(text);
      if (n.hasNonNull("csrf_token")) {
        csrf = n.get("csrf_token").asText();
      }
      return type == Void.class ? null : JSON.treeToValue(n, type);
    }
  }
}
