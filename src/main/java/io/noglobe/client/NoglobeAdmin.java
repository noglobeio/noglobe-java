package io.noglobe.client;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.http.HttpClient;
import java.util.HashMap;
import java.util.Map;

/**
 * Buckets, users, access keys, policies and the cluster.
 *
 * <pre>{@code
 * NoglobeAdmin admin = NoglobeAdmin.builder()
 *     .endpoint("https://console.example.com")
 *     .accessKey(accessKey)
 *     .secretKey(secretKey)
 *     .build();
 *
 * admin.createBucket(new CreateBucketRequest("statements"));
 * }</pre>
 *
 * <p>What a call needs is in the constructor of its request, the rest is set by name. What administers
 * people or the deployment needs an access key with a policy of its own that allows the {@code iam:} or
 * {@code admin:} actions; other keys get {@code AccessDenied}.
 *
 * <p>There is no login and nothing to close, and any number of threads can use one object. What the
 * calls throw is described at {@link NoglobeException}. Only calls that read are tried again by
 * themselves.
 */
public final class NoglobeAdmin extends Calls {
  private final Connection connection;

  private NoglobeAdmin(Connection connection) {
    this.connection = connection;
  }

  /** Starts with an empty builder; address and keys are needed. */
  public static Builder builder() {
    return new Builder();
  }

  /** Any call of the management API without arguments; see {@link #request(String, String, Map, Object)}. */
  public JsonNode request(String method, String path) {
    return request(method, path, Map.of(), null);
  }

  /**
   * Any call of the management API, for what has no method here.
   *
   * @param method for example {@code GET}
   * @param path for example {@code /buckets}; special characters in it as {@code %XX}
   * @param query names and values after the question mark; {@code null} values are left out
   * @param body anything that Jackson can write, or {@code null} for nothing
   * @return the answer, or {@code null} if it is empty
   */
  public JsonNode request(String method, String path, Map<String, ?> query, Object body) {
    if (!path.matches("/([A-Za-z0-9._~/-]|%[0-9A-F]{2})*")) {
      throw new IllegalArgumentException("the path must start with / and have special characters as %XX");
    }
    return send(method, path, Texts.query(query), body, JsonNode.class);
  }

  /** The generated methods append their query to the path. */
  @Override
  <T> T call(String method, String path, Object body, Class<T> type) {
    String[] parts = path.split("\\?", 2);
    return send(method, parts[0], parts.length == 1 ? "" : parts[1], body, type);
  }

  @Override
  String path(String template, String... values) {
    String out = template;
    for (String value : values) {
      int from = out.indexOf('{');
      int to = out.indexOf('}');
      if (value == null || value.isEmpty()) {
        throw new IllegalArgumentException(out.substring(from + 1, to) + " is missing");
      }
      out = out.substring(0, from) + Texts.encode(value) + out.substring(to + 1);
    }
    return out;
  }

  @Override
  String query(Object... pairs) {
    Map<String, Object> values = new HashMap<>();
    for (int i = 0; i < pairs.length; i += 2) {
      values.put((String) pairs[i], pairs[i + 1]);
    }
    return "?" + Texts.query(values);
  }

  private <T> T send(String method, String path, String query, Object body, Class<T> type) {
    try {
      Body json = body == null ? Body.NONE : Body.of(Connection.JSON.writeValueAsBytes(body));
      Map<String, String> headers = body == null ? Map.of() : Map.of("content-type", "application/json");
      byte[] answer = Connection.read(
          connection.send(method, "/_noglobe/v1" + path, query, headers, json, method.equals("GET")));
      return answer.length == 0 || type == Void.class ? null : Connection.JSON.readValue(answer, type);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** The address, without the keys. */
  @Override
  public String toString() {
    return "NoglobeAdmin[" + connection + "]";
  }

  /** Settings of a {@link NoglobeAdmin}. */
  public static final class Builder {
    private String endpoint;
    private String accessKey;
    private String secretKey;
    private String region = "us-east-1";
    private HttpClient http;

    private Builder() {}

    /** Needed: the address of the console, for example {@code https://console.example.com}. */
    public Builder endpoint(String value) {
      endpoint = value;
      return this;
    }

    /** Needed: the access key. */
    public Builder accessKey(String value) {
      accessKey = value;
      return this;
    }

    /** Needed: the secret key that belongs to the access key. */
    public Builder secretKey(String value) {
      secretKey = value;
      return this;
    }

    /** The region of the server, if it is not {@code us-east-1}. */
    public Builder region(String value) {
      region = value;
      return this;
    }

    /**
     * An HTTP client of your own, for example with an {@code sslContext} that knows the certificate
     * authority of the company, or with a {@code proxy}. It must not follow redirects, which is how
     * {@link HttpClient#newBuilder} makes it. Without this, 10 seconds are allowed to connect.
     */
    public Builder httpClient(HttpClient value) {
      http = value;
      return this;
    }

    /**
     * Checks the settings. The server is not asked.
     *
     * @throws IllegalArgumentException if the address or a key is missing or cannot be right
     */
    public NoglobeAdmin build() {
      Address address = Address.of("endpoint", endpoint);
      return new NoglobeAdmin(
          new Connection(address, new Signer(accessKey, secretKey, region), http, Connection.IDLE));
    }
  }
}
