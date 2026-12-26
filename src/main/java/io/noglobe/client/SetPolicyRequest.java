// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#setPolicy}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class SetPolicyRequest {
  @JsonProperty("name")
  final String name;
  @JsonProperty("document")
  final String document;

  public SetPolicyRequest(String name, String document) {
    this.name = java.util.Objects.requireNonNull(name, "name");
    this.document = java.util.Objects.requireNonNull(document, "document");
  }

}
