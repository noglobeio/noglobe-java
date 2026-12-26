// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link Noglobe#setKeyStatus}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class SetKeyStatusRequest {
  @JsonProperty("status")
  final String status;

  public SetKeyStatusRequest(String status) {
    this.status = java.util.Objects.requireNonNull(status, "status");
  }

}
