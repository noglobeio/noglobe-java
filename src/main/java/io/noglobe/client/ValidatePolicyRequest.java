// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#validatePolicy}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class ValidatePolicyRequest {
  @JsonProperty("document")
  final String document;

  public ValidatePolicyRequest(String document) {
    this.document = java.util.Objects.requireNonNull(document, "document");
  }

}
