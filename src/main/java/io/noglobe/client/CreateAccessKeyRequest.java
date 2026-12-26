// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#createAccessKey}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class CreateAccessKeyRequest {
  @JsonProperty("description")
  String description;
  @JsonProperty("expires_in_days")
  Long expiresInDays;
  @JsonProperty("policy")
  String policy;

  public CreateAccessKeyRequest() {}

  /** Optional: description. */
  public CreateAccessKeyRequest description(String value) {
    this.description = value;
    return this;
  }

  /** Optional: expires in days. */
  public CreateAccessKeyRequest expiresInDays(Long value) {
    this.expiresInDays = value;
    return this;
  }

  /** Optional: policy. */
  public CreateAccessKeyRequest policy(String value) {
    this.policy = value;
    return this;
  }
}
