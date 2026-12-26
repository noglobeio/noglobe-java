// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link Noglobe#startMfaEnrollment}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class StartMfaEnrollmentRequest {
  @JsonProperty("current_password")
  String currentPassword;

  public StartMfaEnrollmentRequest() {}

  /** Optional: current password. */
  public StartMfaEnrollmentRequest currentPassword(String value) {
    this.currentPassword = value;
    return this;
  }
}
