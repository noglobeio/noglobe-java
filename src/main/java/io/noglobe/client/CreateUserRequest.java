// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Arguments of {@link NoglobeAdmin#createUser}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class CreateUserRequest {
  @JsonProperty("name")
  final String name;
  @JsonProperty("password")
  String password;
  @JsonProperty("policies")
  List<String> policies;
  @JsonProperty("groups")
  List<String> groups;

  public CreateUserRequest(String name) {
    this.name = java.util.Objects.requireNonNull(name, "name");
  }

  /** Optional: password. */
  public CreateUserRequest password(String value) {
    this.password = value;
    return this;
  }

  /** Optional: policies. */
  public CreateUserRequest policies(List<String> value) {
    this.policies = value;
    return this;
  }

  /** Optional: groups. */
  public CreateUserRequest groups(List<String> value) {
    this.groups = value;
    return this;
  }
}
