// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link Noglobe#beginUpload}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class BeginUploadRequest {
  @JsonProperty("key")
  final String key;
  @JsonProperty("content_type")
  String contentType;
  @JsonProperty("overwrite")
  Boolean overwrite;

  public BeginUploadRequest(String key) {
    this.key = java.util.Objects.requireNonNull(key, "key");
  }

  /** Optional: content type. */
  public BeginUploadRequest contentType(String value) {
    this.contentType = value;
    return this;
  }

  /** Optional: overwrite. */
  public BeginUploadRequest overwrite(Boolean value) {
    this.overwrite = value;
    return this;
  }
}
