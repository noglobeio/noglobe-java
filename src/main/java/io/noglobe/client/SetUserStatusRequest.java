// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#setUserStatus}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class SetUserStatusRequest {
  @JsonProperty("status")
  final String status;

  public SetUserStatusRequest(String status) {
    this.status = java.util.Objects.requireNonNull(status, "status");
  }

}
