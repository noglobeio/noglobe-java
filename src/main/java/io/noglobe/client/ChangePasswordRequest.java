// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link Noglobe#changePassword}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class ChangePasswordRequest {
  @JsonProperty("current_password")
  final String currentPassword;
  @JsonProperty("new_password")
  final String newPassword;

  public ChangePasswordRequest(String currentPassword, String newPassword) {
    this.currentPassword = java.util.Objects.requireNonNull(currentPassword, "currentPassword");
    this.newPassword = java.util.Objects.requireNonNull(newPassword, "newPassword");
  }

}
