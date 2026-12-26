// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Arguments of {@link Noglobe#uploadPart}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class UploadPartRequest {
  final transient String key;
  final transient String id;
  final transient Long part;

  public UploadPartRequest(String key, String id, Long part) {
    this.key = java.util.Objects.requireNonNull(key, "key");
    this.id = java.util.Objects.requireNonNull(id, "id");
    this.part = java.util.Objects.requireNonNull(part, "part");
  }

}
