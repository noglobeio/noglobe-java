// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#restoreDeletedObject}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class RestoreDeletedObjectRequest {
  @JsonProperty("key")
  final String key;
  @JsonProperty("id")
  final String id;

  public RestoreDeletedObjectRequest(String key, String id) {
    this.key = java.util.Objects.requireNonNull(key, "key");
    this.id = java.util.Objects.requireNonNull(id, "id");
  }

}
