package io.noglobe.client;

import java.time.Duration;

/** Options for {@link NoglobeClient#createUploadForm}. A new instance is all defaults. */
public final class UploadFormOptions {
  String keyPrefix = "";
  Long maxBytes;
  Duration expiresIn;
  String contentType;

  public UploadFormOptions() {}

  /** The allowed key prefix; the stored key is this followed by the uploaded file's name. */
  public UploadFormOptions keyPrefix(String value) {
    this.keyPrefix = value == null ? "" : value;
    return this;
  }

  /** The largest upload in bytes. */
  public UploadFormOptions maxBytes(long value) {
    this.maxBytes = value;
    return this;
  }

  /** How long the form is valid, 1 second to 7 days; one hour by default. */
  public UploadFormOptions expiresIn(Duration value) {
    this.expiresIn = value;
    return this;
  }

  /** The required {@code Content-Type}. */
  public UploadFormOptions contentType(String value) {
    this.contentType = value;
    return this;
  }
}
