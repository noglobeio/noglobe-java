// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#attachGroupPolicy}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class AttachGroupPolicyRequest {
  @JsonProperty("policy")
  final String policy;

  public AttachGroupPolicyRequest(String policy) {
    this.policy = java.util.Objects.requireNonNull(policy, "policy");
  }

}
