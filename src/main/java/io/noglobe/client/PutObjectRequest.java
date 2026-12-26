// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Arguments of {@link Noglobe#putObject}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class PutObjectRequest {
  final transient String key;
  transient Boolean overwrite;

  public PutObjectRequest(String key) {
    this.key = java.util.Objects.requireNonNull(key, "key");
  }

  /** Optional: overwrite. */
  public PutObjectRequest overwrite(Boolean value) {
    this.overwrite = value;
    return this;
  }
}
