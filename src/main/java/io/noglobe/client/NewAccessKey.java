// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param accessKeyId access key id
 *
 * @param owner owner
 *
 * @param status One of active, inactive
 *
 * @param createdAt Unix seconds
 *
 * @param expiresAt expires at
 *
 * @param serviceAccount service account
 *
 * @param description description
 *
 * @param secretKey Returned only here
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record NewAccessKey(
    @JsonProperty("access_key_id") String accessKeyId,
    @JsonProperty("owner") String owner,
    @JsonProperty("status") String status,
    @JsonProperty("created_at") long createdAt,
    @JsonProperty("expires_at") Long expiresAt,
    @JsonProperty("service_account") boolean serviceAccount,
    @JsonProperty("description") String description,
    @JsonProperty("secret_key") String secretKey) {
  /** Without the secret. */
  @Override
  public String toString() {
    return "NewAccessKey[accessKeyId=" + accessKeyId + ", ...]";
  }
}
