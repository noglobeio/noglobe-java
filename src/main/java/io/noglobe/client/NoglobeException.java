package io.noglobe.client;

import java.io.IOException;

/** The server refused a call. */
public final class NoglobeException extends IOException {
  private static final long serialVersionUID = 1L;

  private final int status;
  private final String code;

  NoglobeException(int status, String code, String message) {
    super(message);
    this.status = status;
    this.code = code;
  }

  /** HTTP status. */
  public int status() {
    return status;
  }

  /** Stable code, for example {@code AccessDenied}. */
  public String code() {
    return code;
  }
}
