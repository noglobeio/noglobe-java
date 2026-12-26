// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#changeObjectVersion}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class ChangeObjectVersionRequest {
  @JsonProperty("key")
  final String key;
  @JsonProperty("id")
  final String id;
  @JsonProperty("action")
  final String action;

  public ChangeObjectVersionRequest(String key, String id, String action) {
    this.key = java.util.Objects.requireNonNull(key, "key");
    this.id = java.util.Objects.requireNonNull(id, "id");
    this.action = java.util.Objects.requireNonNull(action, "action");
  }

}
