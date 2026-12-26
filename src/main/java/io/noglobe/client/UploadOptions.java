package io.noglobe.client;

import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * What can be set for an upload. Everything is optional.
 *
 * <pre>{@code
 * new UploadOptions().expiresIn(Duration.ofDays(90)).overwrite(false)
 * }</pre>
 */
public final class UploadOptions {
  private static final Duration LEAST = Duration.ofSeconds(60);
  private static final Duration MOST = Duration.ofDays(3650);
  private static final String PLAIN_TEXT = "[!-~]([ -~]*[!-~])?";

  private String contentType;
  private Map<String, String> metadata = Map.of();
  private Long expiresIn;
  private boolean overwrite = true;

  /** Nothing set: the key decides the type, the file stays, and it replaces an older one. */
  public UploadOptions() {}

  /** The type of the content, for example {@code application/pdf}. Without it, the ending of the key decides. */
  public UploadOptions contentType(String value) {
    if (value == null || !value.matches(PLAIN_TEXT)) {
      throw new IllegalArgumentException("contentType must be like text/plain");
    }
    contentType = value;
    return this;
  }

  /**
   * Texts to keep with the file.
   *
   * @param value names of letters, digits and {@code -}; values of plain ASCII text
   */
  public UploadOptions metadata(Map<String, String> value) {
    Map<String, String> checked = new TreeMap<>();
    value.forEach((name, text) -> {
      if (!name.matches("[A-Za-z0-9-]+")) {
        throw new IllegalArgumentException("metadata: \"" + name + "\" is not a name of letters, digits and -");
      }
      if (text == null || !(text.isEmpty() || text.matches(PLAIN_TEXT))) {
        throw new IllegalArgumentException("metadata: the value of \"" + name + "\" is not plain ASCII text");
      }
      checked.put(name.toLowerCase(Locale.ROOT), text);
    });
    metadata = checked;
    return this;
  }

  /**
   * The server deletes the file after this time.
   *
   * @param value 60 seconds to 3650 days; parts of a second do not count
   */
  public UploadOptions expiresIn(Duration value) {
    expiresIn = Texts.seconds(value, LEAST, MOST);
    return this;
  }

  /**
   * With {@code false}, a file that is there already stays as it is, and the upload fails with the
   * code {@code PreconditionFailed}. Such an upload is not tried again by itself.
   */
  public UploadOptions overwrite(boolean value) {
    overwrite = value;
    return this;
  }

  boolean overwrites() {
    return overwrite;
  }

  /** The headers that say all this to the server. */
  Map<String, String> headers(String key) {
    Map<String, String> headers = new TreeMap<>();
    headers.put("content-type", contentType != null ? contentType : Texts.contentType(key));
    metadata.forEach((name, text) -> headers.put("x-amz-meta-" + name, text));
    if (expiresIn != null) {
      headers.put("x-noglobe-expires-in", expiresIn.toString());
    }
    if (!overwrite) {
      headers.put("if-none-match", "*");
    }
    return headers;
  }
}
