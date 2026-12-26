// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param id id
 *
 * @param displayName display name
 *
 * @param enabled enabled
 *
 * @param issuer issuer
 *
 * @param clientId client id
 *
 * @param clientSecret Write only; leave out to keep it
 *
 * @param scopes scopes
 *
 * @param usernameClaim username claim
 *
 * @param groupsClaim groups claim
 *
 * @param groupMappings group mappings
 *
 * @param defaultGroups default groups
 *
 * @param createUsers Create an account at the first sign-in
 *
 * @param removeClientSecret Only when changing a provider
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Provider(
    @JsonProperty("id") String id,
    @JsonProperty("display_name") String displayName,
    @JsonProperty("enabled") boolean enabled,
    @JsonProperty("issuer") String issuer,
    @JsonProperty("client_id") String clientId,
    @JsonProperty("client_secret") String clientSecret,
    @JsonProperty("scopes") List<String> scopes,
    @JsonProperty("username_claim") String usernameClaim,
    @JsonProperty("groups_claim") String groupsClaim,
    @JsonProperty("group_mappings") Map<String, List<String>> groupMappings,
    @JsonProperty("default_groups") List<String> defaultGroups,
    @JsonProperty("create_users") boolean createUsers,
    @JsonProperty("remove_client_secret") Boolean removeClientSecret) {
  /** Without the secret. */
  @Override
  public String toString() {
    return "Provider[id=" + id + ", ...]";
  }
}
