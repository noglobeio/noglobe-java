// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#testIdentityProvider}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class TestIdentityProviderRequest {
  @JsonProperty("issuer")
  final String issuer;

  public TestIdentityProviderRequest(String issuer) {
    this.issuer = java.util.Objects.requireNonNull(issuer, "issuer");
  }

}
