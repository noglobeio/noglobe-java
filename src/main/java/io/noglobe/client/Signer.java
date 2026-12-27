package io.noglobe.client;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** AWS Signature Version 4 with one access key. */
final class Signer {
  private static final String ALGORITHM = "AWS4-HMAC-SHA256";
  private static final String UNSIGNED = "UNSIGNED-PAYLOAD";
  private static final DateTimeFormatter TIME =
      DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'", Locale.ROOT).withZone(ZoneOffset.UTC);
  private static final DateTimeFormatter ISO =
      DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT).withZone(ZoneOffset.UTC);

  private final String accessKey;
  private final String secretKey;
  private final String region;
  private volatile DayKey dayKey;

  /** The key for signatures is the same for a whole day. */
  private record DayKey(String day, byte[] key) {}

  Signer(String accessKey, String secretKey, String region) {
    if (accessKey == null || !accessKey.matches("[!-~]+")) {
      throw new IllegalArgumentException("accessKey is missing, or it is not an access key");
    }
    if (secretKey == null || secretKey.isBlank()) {
      throw new IllegalArgumentException("secretKey is missing");
    }
    if (region == null || !region.matches("[A-Za-z0-9-]+")) {
      throw new IllegalArgumentException("region must be like us-east-1");
    }
    this.accessKey = accessKey;
    this.secretKey = secretKey;
    this.region = region;
  }

  /**
   * The headers with the signature and everything it needs. {@code host} is signed, but not in the
   * result, because the HTTP client writes it.
   *
   * @param hash SHA-256 of the body, or {@code null} if it is not known
   */
  Map<String, String> headers(
      String method, String host, String path, String query, Map<String, String> headers, String hash, Instant at) {
    String time = TIME.format(at);
    String payload = hash == null ? UNSIGNED : hash;
    Map<String, String> all = new TreeMap<>(headers);
    all.put("x-amz-content-sha256", payload);
    all.put("x-amz-date", time);

    Map<String, String> signed = new TreeMap<>(all);
    signed.keySet().removeIf(n -> !n.equals("content-type") && !n.startsWith("x-amz-") && !n.startsWith("x-noglobe-"));
    signed.put("host", host);
    StringBuilder lines = new StringBuilder();
    signed.forEach((name, value) -> lines.append(name).append(':').append(value.replaceAll(" +", " ")).append('\n'));
    String names = String.join(";", signed.keySet());

    String signature = sign(time, String.join("\n", method, path, query, lines, names, payload));
    all.put("authorization", ALGORITHM + " Credential=" + accessKey + "/" + scope(time)
        + ", SignedHeaders=" + names + ", Signature=" + signature);
    return all;
  }

  /** An address that works without the key until it ends. */
  String link(String method, Address base, String path, Map<String, String> query, Duration expires, Instant at) {
    String time = TIME.format(at);
    Map<String, String> all = new TreeMap<>(query);
    all.put("X-Amz-Algorithm", ALGORITHM);
    all.put("X-Amz-Credential", accessKey + "/" + scope(time));
    all.put("X-Amz-Date", time);
    all.put("X-Amz-Expires", String.valueOf(expires.toSeconds()));
    all.put("X-Amz-SignedHeaders", "host");
    String text = Texts.query(all);
    String signature =
        sign(time, String.join("\n", method, path, text, "host:" + base.host() + "\n", "host", UNSIGNED));
    return base.origin() + path + "?" + text + "&X-Amz-Signature=" + signature;
  }

  /** The signed fields of a browser POST upload form. */
  Map<String, String> uploadPolicy(
      String bucket, String keyPrefix, Long maxBytes, Duration expires, String contentType, Instant at) {
    String time = TIME.format(at);
    String expiration = ISO.format(at.plus(expires));
    StringBuilder conditions = new StringBuilder();
    conditions.append("{\"bucket\":").append(jsonString(bucket)).append("},");
    conditions.append("[\"starts-with\",\"$key\",").append(jsonString(keyPrefix)).append("]");
    if (maxBytes != null) {
      conditions.append(",[\"content-length-range\",0,").append(maxBytes.longValue()).append("]");
    }
    if (contentType != null) {
      conditions.append(",{\"Content-Type\":").append(jsonString(contentType)).append("}");
    }
    String json = "{\"expiration\":" + jsonString(expiration) + ",\"conditions\":[" + conditions + "]}";
    String policy = Base64.getEncoder().encodeToString(json.getBytes(UTF_8));
    String signature = hex(hmac(key(time.substring(0, 8)), policy));
    Map<String, String> fields = new LinkedHashMap<>();
    fields.put("key", keyPrefix + "${filename}");
    fields.put("x-amz-algorithm", ALGORITHM);
    fields.put("x-amz-credential", accessKey + "/" + scope(time));
    fields.put("x-amz-date", time);
    fields.put("policy", policy);
    fields.put("x-amz-signature", signature);
    if (contentType != null) {
      fields.put("Content-Type", contentType);
    }
    return fields;
  }

  private static String jsonString(String s) {
    StringBuilder b = new StringBuilder("\"");
    for (int i = 0; i < s.length(); i++) {
      char c = s.charAt(i);
      switch (c) {
        case '"' -> b.append("\\\"");
        case '\\' -> b.append("\\\\");
        case '\n' -> b.append("\\n");
        case '\r' -> b.append("\\r");
        case '\t' -> b.append("\\t");
        default -> {
          if (c < 0x20) {
            b.append(String.format(Locale.ROOT, "\\u%04x", (int) c));
          } else {
            b.append(c);
          }
        }
      }
    }
    return b.append('"').toString();
  }

  private String scope(String time) {
    return time.substring(0, 8) + "/" + region + "/s3/aws4_request";
  }

  private String sign(String time, String canonical) {
    String digest = hex(sha256().digest(canonical.getBytes(UTF_8)));
    return hex(hmac(key(time.substring(0, 8)), String.join("\n", ALGORITHM, time, scope(time), digest)));
  }

  private byte[] key(String day) {
    DayKey known = dayKey;
    if (known == null || !known.day().equals(day)) {
      byte[] key = ("AWS4" + secretKey).getBytes(UTF_8);
      for (String part : List.of(day, region, "s3", "aws4_request")) {
        key = hmac(key, part);
      }
      known = new DayKey(day, key);
      dayKey = known;
    }
    return known.key();
  }

  private static byte[] hmac(byte[] key, String text) {
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(key, "HmacSHA256"));
      return mac.doFinal(text.getBytes(UTF_8));
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException(e);
    }
  }

  static MessageDigest sha256() {
    try {
      return MessageDigest.getInstance("SHA-256");
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException(e);
    }
  }

  static String hex(byte[] bytes) {
    return HexFormat.of().formatHex(bytes);
  }
}
