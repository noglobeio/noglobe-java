// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param user user
 *
 * @param isRoot is root
 *
 * @param permissions Actions on users and the deployment, such as iam:CreateUser, that work on at least one resource. Empty until the second factor is done
 *
 * @param status One of ok, mfa_required, mfa_enrollment_required
 *
 * @param mfaEnrolled mfa enrolled
 *
 * @param hasPassword has password
 *
 * @param csrfToken csrf token
 *
 * @param expiresAtUnix Unix seconds
 *
 * @param idleTimeoutSecs idle timeout secs
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SessionInfo(
    @JsonProperty("user") String user,
    @JsonProperty("is_root") boolean isRoot,
    @JsonProperty("permissions") List<String> permissions,
    @JsonProperty("status") String status,
    @JsonProperty("mfa_enrolled") boolean mfaEnrolled,
    @JsonProperty("has_password") boolean hasPassword,
    @JsonProperty("csrf_token") String csrfToken,
    @JsonProperty("expires_at_unix") long expiresAtUnix,
    @JsonProperty("idle_timeout_secs") long idleTimeoutSecs) {}
