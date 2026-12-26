// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link Noglobe#putBucketPolicy}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class PutBucketPolicyRequest {
  @JsonProperty("document")
  final String document;

  public PutBucketPolicyRequest(String document) {
    this.document = java.util.Objects.requireNonNull(document, "document");
  }

}
