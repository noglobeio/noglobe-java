// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param secret secret
 *
 * @param otpauthUri otpauth uri
 *
 * @param enrollmentToken enrollment token
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record StartMfaEnrollmentResult(
    @JsonProperty("secret") String secret,
    @JsonProperty("otpauth_uri") String otpauthUri,
    @JsonProperty("enrollment_token") String enrollmentToken) {}
