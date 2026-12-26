// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#addGroupMember}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class AddGroupMemberRequest {
  @JsonProperty("user")
  final String user;

  public AddGroupMemberRequest(String user) {
    this.user = java.util.Objects.requireNonNull(user, "user");
  }

}
