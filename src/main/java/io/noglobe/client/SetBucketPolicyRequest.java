// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#setBucketPolicy}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class SetBucketPolicyRequest {
  @JsonProperty("document")
  final String document;

  public SetBucketPolicyRequest(String document) {
    this.document = java.util.Objects.requireNonNull(document, "document");
  }

}
