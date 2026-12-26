package io.noglobe.client;

/**
 * The server refused a request.
 *
 * <p>Nothing in this library throws a checked exception, except the stream that {@link
 * NoglobeClient#download} returns:
 *
 * <ul>
 *   <li>{@code NoglobeException}: the server answered, but not with success.
 *   <li>{@link java.io.UncheckedIOException}: there was no answer, the connection broke, or a local
 *       file could not be read or written. The cause is the {@link java.io.IOException}. If the thread
 *       was interrupted, the cause is a {@link java.io.InterruptedIOException} and the thread is still
 *       marked as interrupted.
 *   <li>{@link IllegalArgumentException}: an argument cannot be right; nothing was stored.
 * </ul>
 */
public final class NoglobeException extends RuntimeException {
  private static final long serialVersionUID = 1L;

  private final int status;
  private final String code;
  private final String requestId;

  /**
   * Public so that tests of an application can throw it.
   *
   * @param status HTTP status
   * @param code stable code
   * @param message what the server says about it
   * @param requestId identifier of the request, or an empty text
   */
  public NoglobeException(int status, String code, String message, String requestId) {
    super(message);
    this.status = status;
    this.code = code;
    this.requestId = requestId;
  }

  /** HTTP status, for example 404. */
  public int status() {
    return status;
  }

  /** Stable code, for example {@code NoSuchKey} or {@code AccessDenied}. */
  public String code() {
    return code;
  }

  /** Finds the request in the log of the server; empty if the server gave none. */
  public String requestId() {
    return requestId;
  }

  /** With status, code and request, because this is what a log shows. */
  @Override
  public String toString() {
    String request = requestId.isEmpty() ? "" : ", request " + requestId;
    return super.toString() + " (status " + status + ", code " + code + request + ")";
  }
}
