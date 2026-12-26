package io.noglobe.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Flow;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * The body of an answer as a stream. Unlike the one of the HTTP client it fails when nothing arrives
 * for some time, however long the whole transfer takes.
 */
final class BodyStream extends InputStream implements HttpResponse.BodySubscriber<InputStream> {
  /** Compared by identity. */
  private static final List<ByteBuffer> END = new ArrayList<>();

  private final Duration idle;
  private final BlockingQueue<List<ByteBuffer>> arrived = new LinkedBlockingQueue<>();
  private final Queue<ByteBuffer> buffers = new ArrayDeque<>();
  private volatile Flow.Subscription subscription;
  private volatile Throwable failure;
  private volatile boolean closed;
  private boolean ended;

  BodyStream(Duration idle) {
    this.idle = idle;
  }

  // ---- called by the HTTP client

  @Override
  public CompletionStage<InputStream> getBody() {
    return CompletableFuture.completedStage(this);
  }

  @Override
  public synchronized void onSubscribe(Flow.Subscription s) {
    subscription = s;
    if (closed) {
      s.cancel();
    } else {
      s.request(1);
    }
  }

  @Override
  public void onNext(List<ByteBuffer> piece) {
    arrived.add(piece);
  }

  @Override
  public void onError(Throwable e) {
    failure = e;
    arrived.add(END);
  }

  @Override
  public void onComplete() {
    arrived.add(END);
  }

  // ---- called by the reader

  @Override
  public int read() throws IOException {
    byte[] one = new byte[1];
    return read(one, 0, 1) == -1 ? -1 : one[0] & 0xff;
  }

  @Override
  public int read(byte[] to, int from, int most) throws IOException {
    Objects.checkFromIndexSize(from, most, to.length);
    if (closed) {
      throw new IOException("the stream is closed");
    }
    if (most == 0) {
      return 0;
    }
    while (buffers.isEmpty() || !buffers.element().hasRemaining()) {
      if (buffers.poll() == null && !receive()) {
        return -1;
      }
    }
    int n = Math.min(most, buffers.element().remaining());
    buffers.element().get(to, from, n);
    return n;
  }

  /** Waits for the next piece; false at the end. */
  private boolean receive() throws IOException {
    if (!ended) {
      List<ByteBuffer> piece;
      try {
        piece = arrived.poll(idle.toMillis(), TimeUnit.MILLISECONDS);
      } catch (InterruptedException e) {
        close();
        Thread.currentThread().interrupt();
        throw new InterruptedIOException("interrupted while waiting for the server");
      }
      if (piece == null) {
        close();
        throw new HttpTimeoutException("the server sent nothing for " + idle.toSeconds() + " seconds");
      }
      if (piece != END) {
        buffers.addAll(piece);
        subscription.request(1);
        return true;
      }
      ended = true;
    }
    if (failure != null) {
      throw new IOException("the connection broke: " + failure.getMessage(), failure);
    }
    return false;
  }

  /** Without having read all, this also ends the connection. */
  @Override
  public synchronized void close() {
    closed = true;
    if (subscription != null) {
      subscription.cancel();
    }
  }
}
