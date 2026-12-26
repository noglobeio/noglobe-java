package io.noglobe.client;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublisher;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Flow;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Signs and sends; what both clients have in common. */
final class Connection {
  static final JsonMapper JSON =
      JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();

  /** A request may take as long as it needs, but not this long without any data. */
  static final Duration IDLE = Duration.ofSeconds(60);

  private static final int ATTEMPTS = 3;
  private static final Set<Integer> TEMPORARY = Set.of(500, 502, 503, 504);
  private static final int LONGEST_ERROR = 1 << 16;

  final Address address;
  final Signer signer;
  private final HttpClient http;
  private final Duration idle;

  /** {@code http}: the one of the caller, or {@code null}. */
  Connection(Address address, Signer signer, HttpClient http, Duration idle) {
    // After a redirect the signature would be wrong and the data somewhere else.
    if (http != null && http.followRedirects() != HttpClient.Redirect.NEVER) {
      throw new IllegalArgumentException("httpClient must not follow redirects");
    }
    this.address = address;
    this.signer = signer;
    this.http = http != null ? http : HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    this.idle = idle;
  }

  /**
   * Sends a request, again if that may help, and returns the answer if it is a success. Its body
   * must be read or closed.
   *
   * @param path encoded
   * @param query encoded, without the question mark
   * @param repeat whether the request can be sent twice without harm
   */
  HttpResponse<InputStream> send(
      String method, String path, String query, Map<String, String> headers, Body body, boolean repeat) {
    URI uri = URI.create(address.origin() + path + (query.isEmpty() ? "" : "?" + query));
    int attempts = repeat && body.repeatable() ? ATTEMPTS : 1;
    for (int attempt = 1; ; attempt++) {
      var request = HttpRequest.newBuilder(uri).version(HttpClient.Version.HTTP_1_1);
      signer.headers(method, address.host(), path, query, headers, body.hash, Instant.now()).forEach(request::header);
      try {
        HttpResponse<InputStream> answer = exchange(request, method, body.publisher);
        if (answer.statusCode() / 100 == 2) {
          return answer;
        }
        NoglobeException refusal = refusal(method, answer);
        if (attempt == attempts || !TEMPORARY.contains(refusal.status())) {
          throw refusal;
        }
      } catch (InterruptedIOException e) {
        throw new UncheckedIOException(e);
      } catch (IOException e) {
        if (attempt == attempts) {
          RuntimeException reason = body.failure();
          throw reason != null ? reason : new UncheckedIOException(e);
        }
      }
      pause(attempt);
    }
  }

  /** Reads what is left of an answer, so that its connection can be used again. */
  static byte[] read(HttpResponse<InputStream> answer) {
    try (InputStream in = answer.body()) {
      return in.readAllBytes();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private HttpResponse<InputStream> exchange(HttpRequest.Builder request, String method, BodyPublisher body)
      throws IOException {
    var sent = new Watched(body);
    var answer = http.sendAsync(request.method(method, sent).build(), head -> new BodyStream(idle));
    while (true) {
      long left = idle.toNanos() - (System.nanoTime() - sent.last);
      if (left <= 0 && answer.cancel(true)) {
        throw new HttpTimeoutException("no data for " + idle.toSeconds() + " seconds");
      }
      try {
        return answer.get(left, TimeUnit.NANOSECONDS);
      } catch (TimeoutException e) {
        // Look again: the body may have moved in the meantime.
      } catch (InterruptedException e) {
        answer.cancel(true);
        throw interrupted();
      } catch (ExecutionException e) {
        throw e.getCause() instanceof IOException io ? io : new IOException(e.getCause());
      }
    }
  }

  private static void pause(int attempt) {
    double millis = 200 * Math.pow(3, attempt - 1) * (0.5 + ThreadLocalRandom.current().nextDouble());
    try {
      Thread.sleep((long) millis);
    } catch (InterruptedException e) {
      throw new UncheckedIOException(interrupted());
    }
  }

  private static InterruptedIOException interrupted() {
    Thread.currentThread().interrupt();
    return new InterruptedIOException("interrupted while waiting for the server");
  }

  /** What the server says about a failure: the S3 API in XML, the management API in JSON. */
  private static NoglobeException refusal(String method, HttpResponse<InputStream> answer) throws IOException {
    int status = answer.statusCode();
    byte[] text;
    try (InputStream in = answer.body()) {
      text = method.equals("HEAD") ? new byte[0] : in.readNBytes(LONGEST_ERROR);
    }
    String code = switch (status) {
      case 403 -> "AccessDenied";
      case 404 -> "NotFound";
      case 412 -> "PreconditionFailed";
      default -> "Unknown";
    };
    String message = "status " + status;
    try {
      if (text.length > 0 && text[0] == '{') {
        JsonNode json = JSON.readTree(text);
        code = json.path("error").asText(code);
        message = json.path("message").asText(message);
      } else if (text.length > 0) {
        Xml xml = Xml.parse(text);
        code = xml.text("Code", code);
        message = xml.text("Message", message);
      }
    } catch (JacksonException | Xml.Malformed e) {
      // Not from noglobe, but for example from a proxy in front of it.
    }
    String id = answer.headers().firstValue("x-amz-request-id").orElse("");
    return new NoglobeException(status, code, message, id);
  }

  @Override
  public String toString() {
    return address.origin();
  }

  /** A body that remembers when the last piece of it was sent. */
  private static final class Watched implements BodyPublisher {
    private final BodyPublisher body;
    volatile long last = System.nanoTime();

    Watched(BodyPublisher body) {
      this.body = body;
    }

    @Override
    public long contentLength() {
      return body.contentLength();
    }

    @Override
    public void subscribe(Flow.Subscriber<? super ByteBuffer> to) {
      body.subscribe(new Flow.Subscriber<>() {
        @Override
        public void onSubscribe(Flow.Subscription subscription) {
          to.onSubscribe(subscription);
        }

        @Override
        public void onNext(ByteBuffer piece) {
          last = System.nanoTime();
          to.onNext(piece);
        }

        @Override
        public void onError(Throwable e) {
          to.onError(e);
        }

        @Override
        public void onComplete() {
          last = System.nanoTime();
          to.onComplete();
        }
      });
    }
  }
}
