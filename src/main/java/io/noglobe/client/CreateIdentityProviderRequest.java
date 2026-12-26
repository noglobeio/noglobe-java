// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

/** Arguments of {@link NoglobeAdmin#createIdentityProvider}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class CreateIdentityProviderRequest {
  @JsonProperty("display_name")
  final String displayName;
  @JsonProperty("enabled")
  final Boolean enabled;
  @JsonProperty("issuer")
  final String issuer;
  @JsonProperty("client_id")
  final String clientId;
  @JsonProperty("scopes")
  final List<String> scopes;
  @JsonProperty("username_claim")
  final String usernameClaim;
  @JsonProperty("create_users")
  final Boolean createUsers;
  @JsonProperty("id")
  String id;
  @JsonProperty("client_secret")
  String clientSecret;
  @JsonProperty("groups_claim")
  String groupsClaim;
  @JsonProperty("group_mappings")
  Map<String, List<String>> groupMappings;
  @JsonProperty("default_groups")
  List<String> defaultGroups;
  @JsonProperty("remove_client_secret")
  Boolean removeClientSecret;

  public CreateIdentityProviderRequest(String displayName, Boolean enabled, String issuer, String clientId, List<String> scopes, String usernameClaim, Boolean createUsers) {
    this.displayName = java.util.Objects.requireNonNull(displayName, "displayName");
    this.enabled = java.util.Objects.requireNonNull(enabled, "enabled");
    this.issuer = java.util.Objects.requireNonNull(issuer, "issuer");
    this.clientId = java.util.Objects.requireNonNull(clientId, "clientId");
    this.scopes = java.util.Objects.requireNonNull(scopes, "scopes");
    this.usernameClaim = java.util.Objects.requireNonNull(usernameClaim, "usernameClaim");
    this.createUsers = java.util.Objects.requireNonNull(createUsers, "createUsers");
  }

  /** Optional: id. */
  public CreateIdentityProviderRequest id(String value) {
    this.id = value;
    return this;
  }

  /** Write only; leave out to keep it. */
  public CreateIdentityProviderRequest clientSecret(String value) {
    this.clientSecret = value;
    return this;
  }

  /** Optional: groups claim. */
  public CreateIdentityProviderRequest groupsClaim(String value) {
    this.groupsClaim = value;
    return this;
  }

  /** Optional: group mappings. */
  public CreateIdentityProviderRequest groupMappings(Map<String, List<String>> value) {
    this.groupMappings = value;
    return this;
  }

  /** Optional: default groups. */
  public CreateIdentityProviderRequest defaultGroups(List<String> value) {
    this.defaultGroups = value;
    return this;
  }

  /** Only when changing a provider. */
  public CreateIdentityProviderRequest removeClientSecret(Boolean value) {
    this.removeClientSecret = value;
    return this;
  }
}
