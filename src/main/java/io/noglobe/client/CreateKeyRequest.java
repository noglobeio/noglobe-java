// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link Noglobe#createKey}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class CreateKeyRequest {
  @JsonProperty("description")
  String description;
  @JsonProperty("expires_in_days")
  Long expiresInDays;
  @JsonProperty("policy")
  String policy;

  public CreateKeyRequest() {}

  /** Optional: description. */
  public CreateKeyRequest description(String value) {
    this.description = value;
    return this;
  }

  /** Optional: expires in days. */
  public CreateKeyRequest expiresInDays(Long value) {
    this.expiresInDays = value;
    return this;
  }

  /** Optional: policy. */
  public CreateKeyRequest policy(String value) {
    this.policy = value;
    return this;
  }
}
