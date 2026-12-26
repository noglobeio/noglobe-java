// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Arguments of {@link Noglobe#getObject}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class GetObjectRequest {
  final transient String key;
  transient String version;

  public GetObjectRequest(String key) {
    this.key = java.util.Objects.requireNonNull(key, "key");
  }

  /** Optional: version. */
  public GetObjectRequest version(String value) {
    this.version = value;
    return this;
  }
}
