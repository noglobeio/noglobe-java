// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link Noglobe#setPublic}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class SetPublicRequest {
  @JsonProperty("path")
  final String path;
  @JsonProperty("public")
  final Boolean publicValue;

  public SetPublicRequest(String path, Boolean publicValue) {
    this.path = java.util.Objects.requireNonNull(path, "path");
    this.publicValue = java.util.Objects.requireNonNull(publicValue, "publicValue");
  }

}
