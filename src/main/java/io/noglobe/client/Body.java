package io.noglobe.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.http.HttpRequest.BodyPublisher;
import java.net.http.HttpRequest.BodyPublishers;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.function.Supplier;

/** What a request carries. */
final class Body {
  static final Body NONE = of(new byte[0]);

  final BodyPublisher publisher;
  /** SHA-256, or {@code null} for a stream, which can be read only once. */
  final String hash;
  private final Source source;

  private Body(BodyPublisher publisher, String hash, Source source) {
    this.publisher = publisher;
    this.hash = hash;
    this.source = source;
  }

  static Body of(byte[] data) {
    return new Body(BodyPublishers.ofByteArray(data), Signer.hex(Signer.sha256().digest(data)), null);
  }

  /** Reads the file once for the digest; it is read again to send it. */
  static Body of(Path file) throws IOException {
    MessageDigest digest = Signer.sha256();
    try (InputStream in = new DigestInputStream(Files.newInputStream(file), digest)) {
      in.transferTo(OutputStream.nullOutputStream());
    }
    return new Body(BodyPublishers.ofFile(file), Signer.hex(digest.digest()), null);
  }

  /** A stream of exactly {@code size} bytes, which is not closed. */
  static Body of(InputStream data, long size) {
    if (size < 0) {
      throw new IllegalArgumentException("a stream needs its size");
    }
    Source source = new Source(data, size);
    if (size == 0) {
      // The HTTP client would not read it at all.
      source.checkEnd();
      if (source.failure != null) {
        throw source.failure.get();
      }
      return NONE;
    }
    return new Body(BodyPublishers.fromPublisher(BodyPublishers.ofInputStream(() -> source), size), null, source);
  }

  boolean repeatable() {
    return source == null;
  }

  /** What was wrong with the stream, or {@code null}. */
  RuntimeException failure() {
    return source == null || source.failure == null ? null : source.failure.get();
  }

  /**
   * Remembers what goes wrong, because the HTTP client does not tell. The last bytes are given only
   * when it is sure that no more follow: otherwise the server would have a whole file by then.
   */
  private static final class Source extends InputStream {
    private final InputStream in;
    private long left;
    volatile Supplier<RuntimeException> failure;

    Source(InputStream in, long size) {
      this.in = in;
      this.left = size;
    }

    @Override
    public int read() throws IOException {
      byte[] one = new byte[1];
      return read(one, 0, 1) == -1 ? -1 : one[0] & 0xff;
    }

    @Override
    public int read(byte[] to, int from, int most) throws IOException {
      if (left == 0) {
        return -1;
      }
      int n;
      try {
        n = in.read(to, from, (int) Math.min(most, left));
      } catch (IOException e) {
        failure = () -> new UncheckedIOException(e);
        throw e;
      }
      if (n == -1) {
        failure = () -> new IllegalArgumentException("the stream is shorter than its size");
        throw new IOException("the stream is shorter than its size");
      }
      left -= n;
      if (left == 0) {
        checkEnd();
        if (failure != null) {
          throw new IOException("the stream did not end");
        }
      }
      return n;
    }

    void checkEnd() {
      try {
        if (in.read() != -1) {
          failure = () -> new IllegalArgumentException("the stream is longer than its size");
        }
      } catch (IOException e) {
        failure = () -> new UncheckedIOException(e);
      }
    }
  }
}
