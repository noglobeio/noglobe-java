// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#setBucketVersioning}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class SetBucketVersioningRequest {
  @JsonProperty("enabled")
  final Boolean enabled;

  public SetBucketVersioningRequest(Boolean enabled) {
    this.enabled = java.util.Objects.requireNonNull(enabled, "enabled");
  }

}
