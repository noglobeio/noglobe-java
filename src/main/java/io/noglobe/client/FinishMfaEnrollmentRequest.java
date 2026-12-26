// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link Noglobe#finishMfaEnrollment}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class FinishMfaEnrollmentRequest {
  @JsonProperty("enrollment_token")
  final String enrollmentToken;
  @JsonProperty("code")
  final String code;

  public FinishMfaEnrollmentRequest(String enrollmentToken, String code) {
    this.enrollmentToken = java.util.Objects.requireNonNull(enrollmentToken, "enrollmentToken");
    this.code = java.util.Objects.requireNonNull(code, "code");
  }

}
