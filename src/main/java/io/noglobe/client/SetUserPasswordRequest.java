// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#setUserPassword}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class SetUserPasswordRequest {
  @JsonProperty("password")
  final String password;

  public SetUserPasswordRequest(String password) {
    this.password = java.util.Objects.requireNonNull(password, "password");
  }

}
