// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#createGroup}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class CreateGroupRequest {
  @JsonProperty("name")
  final String name;

  public CreateGroupRequest(String name) {
    this.name = java.util.Objects.requireNonNull(name, "name");
  }

}
