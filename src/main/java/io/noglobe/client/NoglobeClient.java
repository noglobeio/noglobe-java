package io.noglobe.client;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpResponse;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Files and links, for applications.
 *
 * <pre>{@code
 * NoglobeClient storage = NoglobeClient.builder()
 *     .endpoint("https://files.example.com")
 *     .accessKey(accessKey)
 *     .secretKey(secretKey)
 *     .build();
 *
 * storage.upload("statements", "2026/12/customer-1842.pdf", pdf,
 *     new UploadOptions().expiresIn(Duration.ofDays(90)));
 * String link = storage.createLink("statements", "2026/12/customer-1842.pdf", Duration.ofDays(30));
 * }</pre>
 *
 * <p>There is no login and nothing to close: each request is signed with the access key. One object
 * is enough for an application, and any number of threads can use it. What the calls throw is
 * described at {@link NoglobeException}. A broken connection or an overloaded server is tried again,
 * up to three times, except for uploads from a stream or with {@code overwrite(false)}.
 */
public final class NoglobeClient {
  private static final Duration SECOND = Duration.ofSeconds(1);
  private static final Duration LONGEST_LINK = Duration.ofDays(366);
  private static final Duration LONGEST_UPLOAD_LINK = Duration.ofDays(7);

  private final Connection connection;
  private final Address publicAddress;

  private NoglobeClient(Connection connection, Address publicAddress) {
    this.connection = connection;
    this.publicAddress = publicAddress;
  }

  /** Starts with an empty builder; address and keys are needed. */
  public static Builder builder() {
    return new Builder();
  }

  // ------------------------------------------------------------------ upload

  /** Stores bytes under a key. An older file with this key is replaced. */
  public UploadResult upload(String bucket, String key, byte[] data) {
    return upload(bucket, key, data, new UploadOptions());
  }

  /** Stores bytes under a key. */
  public UploadResult upload(String bucket, String key, byte[] data, UploadOptions options) {
    String path = Texts.objectPath(bucket, key);
    return put(path, key, Body.of(data), options);
  }

  /** Stores a text in UTF-8. An older file with this key is replaced. */
  public UploadResult upload(String bucket, String key, String text) {
    return upload(bucket, key, text, new UploadOptions());
  }

  /** Stores a text in UTF-8. For the content of a file, use {@link #uploadFile}. */
  public UploadResult upload(String bucket, String key, String text, UploadOptions options) {
    return upload(bucket, key, text.getBytes(UTF_8), options);
  }

  /** Stores what a stream gives; see {@link #upload(String, String, InputStream, long, UploadOptions)}. */
  public UploadResult upload(String bucket, String key, InputStream data, long size) {
    return upload(bucket, key, data, size, new UploadOptions());
  }

  /**
   * Stores what a stream gives. The stream is not closed. As it can be read only once, a failed
   * upload is not tried again by itself.
   *
   * @param size exact number of bytes in the stream
   * @throws IllegalArgumentException if the stream is longer or shorter; nothing is stored then
   */
  public UploadResult upload(String bucket, String key, InputStream data, long size, UploadOptions options) {
    String path = Texts.objectPath(bucket, key);
    return put(path, key, Body.of(data, size), options);
  }

  /** Stores a file from the disk. An older file with this key is replaced. */
  public UploadResult uploadFile(String bucket, String key, Path file) {
    return uploadFile(bucket, key, file, new UploadOptions());
  }

  /** Stores a file from the disk, at most 5 GiB. It is read twice: for the signature, and to send it. */
  public UploadResult uploadFile(String bucket, String key, Path file, UploadOptions options) {
    String path = Texts.objectPath(bucket, key);
    try {
      return put(path, key, Body.of(file), options);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private UploadResult put(String path, String key, Body body, UploadOptions options) {
    var answer = connection.send("PUT", path, "", options.headers(key), body, options.overwrites());
    Connection.read(answer);
    HttpHeaders h = answer.headers();
    return new UploadResult(text(h, "etag"), text(h, "x-amz-version-id"), expiresAt(h));
  }

  // ---------------------------------------------------------------- download

  /**
   * The content of a file. Close the stream, also if it was not read to its end:
   *
   * <pre>{@code
   * try (InputStream in = storage.download("notes", "todo.txt")) {
   *   String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
   * }
   * }</pre>
   *
   * <p>Reading throws an {@link IOException} if the connection breaks before the end.
   */
  public InputStream download(String bucket, String key) {
    return get(bucket, key).body();
  }

  /**
   * Writes the content into a file on the disk. The file appears, or replaces an older one, only when
   * it is complete.
   */
  public void downloadFile(String bucket, String key, Path file) {
    var answer = get(bucket, key);
    Path part = file.resolveSibling(file.getFileName() + "." + UUID.randomUUID() + ".part");
    try {
      try (InputStream in = answer.body();
          var out = FileChannel.open(part, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
        long size = in.transferTo(Channels.newOutputStream(out));
        if (size != answer.headers().firstValueAsLong("content-length").orElse(-1)) {
          throw new IOException("the download is not complete");
        }
        out.force(true);
      }
      Files.move(part, file, StandardCopyOption.ATOMIC_MOVE);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    } finally {
      part.toFile().delete(); // nothing is there after a success
    }
  }

  private HttpResponse<InputStream> get(String bucket, String key) {
    return connection.send("GET", Texts.objectPath(bucket, key), "", Map.of(), Body.NONE, true);
  }

  // --------------------------------------------------- information, deleting

  /** Size, type, times and metadata of a file, without its content. */
  public ObjectInfo getInfo(String bucket, String key) {
    HttpHeaders h = head(bucket, key);
    Map<String, String> metadata = new TreeMap<>();
    h.map().forEach((name, values) -> {
      String lower = name.toLowerCase(Locale.ROOT);
      if (lower.startsWith("x-amz-meta-")) {
        metadata.put(lower.substring("x-amz-meta-".length()), values.get(0));
      }
    });
    return new ObjectInfo(
        h.firstValueAsLong("content-length").orElse(0),
        text(h, "content-type"),
        text(h, "etag"),
        h.firstValue("last-modified").map(t -> Instant.from(DateTimeFormatter.RFC_1123_DATE_TIME.parse(t))).orElse(null),
        text(h, "x-amz-version-id"),
        expiresAt(h),
        Collections.unmodifiableMap(metadata));
  }

  /**
   * Whether there is such a file. Every failure except 404 is thrown, for example a wrong key.
   *
   * <p>The access key must be allowed to list the bucket ({@code s3:ListBucket}). Without that right
   * the server answers {@code AccessDenied} for a file that is missing, and that is thrown too.
   */
  public boolean exists(String bucket, String key) {
    try {
      head(bucket, key);
      return true;
    } catch (NoglobeException e) {
      if (e.status() == 404) {
        return false;
      }
      throw e;
    }
  }

  private HttpHeaders head(String bucket, String key) {
    var answer = connection.send("HEAD", Texts.objectPath(bucket, key), "", Map.of(), Body.NONE, true);
    Connection.read(answer);
    return answer.headers();
  }

  /** Deletes a file. It is no error if there is none. */
  public void delete(String bucket, String key) {
    Connection.read(connection.send("DELETE", Texts.objectPath(bucket, key), "", Map.of(), Body.NONE, true));
  }

  // -------------------------------------------------------------------- list

  /** Every file of a bucket; see {@link #list(String, String)}. */
  public Stream<ObjectEntry> list(String bucket) {
    return list(bucket, "");
  }

  /**
   * Every file whose key starts with {@code prefix}, in the order of the keys. The stream asks the
   * server for the next thousand when it needs them, so it can be longer than the memory. It does not
   * have to be closed.
   */
  public Stream<ObjectEntry> list(String bucket, String prefix) {
    var files = new Listing(Texts.bucketPath(bucket), prefix);
    int order = Spliterator.ORDERED | Spliterator.NONNULL;
    return StreamSupport.stream(Spliterators.spliteratorUnknownSize(files, order), false);
  }

  private final class Listing implements Iterator<ObjectEntry> {
    private final String path;
    private final Map<String, String> query = new HashMap<>();
    private Iterator<ObjectEntry> page = Collections.emptyIterator();
    private boolean more = true;

    Listing(String path, String prefix) {
      this.path = path;
      query.putAll(Map.of("encoding-type", "url", "list-type", "2", "max-keys", "1000", "prefix", prefix));
    }

    @Override
    public boolean hasNext() {
      while (more && !page.hasNext()) {
        load();
      }
      return page.hasNext();
    }

    @Override
    public ObjectEntry next() {
      if (!hasNext()) {
        throw new NoSuchElementException();
      }
      return page.next();
    }

    private void load() {
      Xml xml;
      try {
        xml = Xml.parse(
            Connection.read(connection.send("GET", path, Texts.query(query), Map.of(), Body.NONE, true)));
      } catch (IOException e) {
        throw new UncheckedIOException(e);
      }
      page = xml.all("Contents").stream().map(NoglobeClient::entry).iterator();
      String token = xml.text("NextContinuationToken", null);
      query.put("continuation-token", token);
      more = xml.text("IsTruncated", "").equals("true");
      if (more && (token == null || token.isEmpty())) {
        throw new UncheckedIOException(
            new IOException("the list is cut off: the server gave no token for the rest"));
      }
    }
  }

  private static ObjectEntry entry(Xml xml) {
    return new ObjectEntry(
        URLDecoder.decode(xml.text("Key", ""), UTF_8),
        Long.parseLong(xml.text("Size", "0")),
        xml.text("ETag", null),
        Instant.parse(xml.text("LastModified", "")));
  }

  // ------------------------------------------------------------------- links

  /**
   * A link that opens this one file until it ends, for anybody who has it. The browser shows the file
   * if it can. The link is computed here; the server is not asked, and the file may come later.
   *
   * @param expiresIn 1 second to 366 days; parts of a second do not count
   */
  public String createLink(String bucket, String key, Duration expiresIn) {
    return createLink(bucket, key, expiresIn, null);
  }

  /**
   * A link like {@link #createLink(String, String, Duration)}, but the browser saves the file instead
   * of showing it.
   *
   * @param expiresIn 1 second to 366 days; parts of a second do not count
   * @param downloadAs name of the saved file, for example {@code Statement December 2026.pdf}
   */
  public String createLink(String bucket, String key, Duration expiresIn, String downloadAs) {
    return createLink(bucket, key, expiresIn, downloadAs, Instant.now());
  }

  String createLink(String bucket, String key, Duration expiresIn, String downloadAs, Instant now) {
    String path = Texts.objectPath(bucket, key);
    Texts.seconds(expiresIn, SECOND, LONGEST_LINK);
    Map<String, String> query = downloadAs == null
        ? Map.of()
        : Map.of("response-content-disposition", "attachment; filename=\"" + downloadAs.replaceAll("[^A-Za-z0-9 ._-]", "_")
            + "\"; filename*=UTF-8''" + Texts.encode(downloadAs));
    return connection.signer.link("GET", publicAddress, path, query, expiresIn, now);
  }

  /**
   * A link that takes one file: whoever has it sends the content with {@code PUT}, for example the
   * browser of a user. Until the link ends, sending again replaces the file.
   *
   * @param expiresIn 1 second to 7 days; parts of a second do not count
   */
  public String createUploadLink(String bucket, String key, Duration expiresIn) {
    String path = Texts.objectPath(bucket, key);
    Texts.seconds(expiresIn, SECOND, LONGEST_UPLOAD_LINK);
    return connection.signer.link("PUT", publicAddress, path, Map.of(), expiresIn, Instant.now());
  }

  /**
   * A signed HTML form for a browser to POST a file straight to {@code bucket}, without the access
   * key reaching the browser. Unlike {@link #createUploadLink}, it carries a POST policy that limits
   * the key prefix, the size and the content type. It does not ask the server. Render {@code url} as
   * the form action with {@code method=post enctype=multipart/form-data}, {@code fields} as hidden
   * inputs and {@code <input type=file name=file>} last.
   */
  public UploadForm createUploadForm(String bucket, UploadFormOptions options) {
    return createUploadForm(bucket, options, Instant.now());
  }

  UploadForm createUploadForm(String bucket, UploadFormOptions options, Instant now) {
    String path = Texts.bucketPath(bucket);
    Duration expires = options.expiresIn != null ? options.expiresIn : Duration.ofHours(1);
    Texts.seconds(expires, SECOND, LONGEST_UPLOAD_LINK);
    Map<String, String> fields = connection.signer.uploadPolicy(
        bucket, options.keyPrefix, options.maxBytes, expires, options.contentType, now);
    return new UploadForm(publicAddress.origin() + path, fields);
  }

  private static String text(HttpHeaders headers, String name) {
    return headers.firstValue(name).orElse(null);
  }

  private static Instant expiresAt(HttpHeaders headers) {
    return headers.firstValue("x-noglobe-expires-at").map(s -> Instant.ofEpochSecond(Long.parseLong(s))).orElse(null);
  }

  /** The address, without the keys. */
  @Override
  public String toString() {
    return "NoglobeClient[" + connection + "]";
  }

  /** Settings of a {@link NoglobeClient}. */
  public static final class Builder {
    private String endpoint;
    private String publicEndpoint;
    private String accessKey;
    private String secretKey;
    private String region = "us-east-1";
    private HttpClient http;
    Duration idle = Connection.IDLE;

    private Builder() {}

    /** Needed: the S3 address of the server, for example {@code https://files.example.com}. */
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

    /** The address in links, if people reach the server under another one than this application. */
    public Builder publicEndpoint(String value) {
      publicEndpoint = value;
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
    public NoglobeClient build() {
      Address address = Address.of("endpoint", endpoint);
      Address links = publicEndpoint == null ? address : Address.of("publicEndpoint", publicEndpoint);
      Signer signer = new Signer(accessKey, secretKey, region);
      return new NoglobeClient(new Connection(address, signer, http, idle), links);
    }
  }
}
