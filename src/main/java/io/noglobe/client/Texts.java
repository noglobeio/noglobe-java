package io.noglobe.client;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.time.Duration;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Arguments, checked and written as the server expects them. */
final class Texts {
  private static final HexFormat HEX = HexFormat.of().withUpperCase();
  private static final Map<String, String> TYPES = Map.ofEntries(
      Map.entry("pdf", "application/pdf"),
      Map.entry("txt", "text/plain; charset=utf-8"),
      Map.entry("csv", "text/csv; charset=utf-8"),
      Map.entry("html", "text/html; charset=utf-8"),
      Map.entry("json", "application/json"),
      Map.entry("xml", "application/xml"),
      Map.entry("zip", "application/zip"),
      Map.entry("png", "image/png"),
      Map.entry("jpg", "image/jpeg"),
      Map.entry("jpeg", "image/jpeg"),
      Map.entry("gif", "image/gif"),
      Map.entry("webp", "image/webp"),
      Map.entry("svg", "image/svg+xml"),
      Map.entry("mp4", "video/mp4"),
      Map.entry("mp3", "audio/mpeg"),
      Map.entry("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
      Map.entry("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));

  private Texts() {}

  /** Every byte except {@code A-Z a-z 0-9 - . _ ~} as {@code %XX}. */
  static String encode(String text) {
    ByteBuffer bytes;
    try {
      bytes = UTF_8.newEncoder().encode(CharBuffer.wrap(text));
    } catch (CharacterCodingException e) {
      throw new IllegalArgumentException("this text is not valid Unicode", e);
    }
    StringBuilder out = new StringBuilder(bytes.remaining() * 2);
    while (bytes.hasRemaining()) {
      byte b = bytes.get();
      boolean plain = b >= 'A' && b <= 'Z' || b >= 'a' && b <= 'z' || b >= '0' && b <= '9' || "-._~".indexOf(b) >= 0;
      if (plain) {
        out.append((char) b);
      } else {
        out.append('%').append(HEX.toHexDigits(b));
      }
    }
    return out.toString();
  }

  /** Encoded and sorted, without the question mark. What is {@code null} is left out. */
  static String query(Map<String, ?> values) {
    Map<String, String> sorted = new TreeMap<>();
    values.forEach((name, value) -> {
      if (value != null) {
        sorted.put(encode(name), encode(value.toString()));
      }
    });
    return sorted.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).collect(Collectors.joining("&"));
  }

  static String bucketPath(String bucket) {
    if (bucket == null || !bucket.matches("[a-z0-9][a-z0-9.-]+")) {
      throw new IllegalArgumentException("this is not a bucket name: " + bucket);
    }
    return "/" + bucket;
  }

  static String objectPath(String bucket, String key) {
    String path = bucketPath(bucket);
    if (key == null || key.isEmpty()) {
      throw new IllegalArgumentException("the key is empty");
    }
    String[] parts = key.split("/", -1);
    if (Arrays.stream(parts).anyMatch(p -> p.equals(".") || p.equals(".."))) {
      throw new IllegalArgumentException("a key cannot have \".\" or \"..\" between slashes");
    }
    return path + "/" + Arrays.stream(parts).map(Texts::encode).collect(Collectors.joining("/"));
  }

  static String contentType(String key) {
    String ending = key.substring(key.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    return key.contains(".") ? TYPES.getOrDefault(ending, "application/octet-stream") : "application/octet-stream";
  }

  static long seconds(Duration value, Duration least, Duration most) {
    if (value == null || value.compareTo(least) < 0 || value.compareTo(most) > 0) {
      throw new IllegalArgumentException(
          "expiresIn must be " + least.toSeconds() + " to " + most.toSeconds() + " seconds");
    }
    return value.toSeconds();
  }
}
