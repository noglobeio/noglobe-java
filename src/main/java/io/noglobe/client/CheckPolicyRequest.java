// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link Noglobe#checkPolicy}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class CheckPolicyRequest {
  @JsonProperty("document")
  final String document;

  public CheckPolicyRequest(String document) {
    this.document = java.util.Objects.requireNonNull(document, "document");
  }

}
