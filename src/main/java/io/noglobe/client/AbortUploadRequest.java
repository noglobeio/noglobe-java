// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Arguments of {@link NoglobeAdmin#abortUpload}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class AbortUploadRequest {
  final transient String key;
  final transient String id;

  public AbortUploadRequest(String key, String id) {
    this.key = java.util.Objects.requireNonNull(key, "key");
    this.id = java.util.Objects.requireNonNull(id, "id");
  }

}
