// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link Noglobe#rebalance}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class RebalanceRequest {
  @JsonProperty("running")
  final Boolean running;

  public RebalanceRequest(Boolean running) {
    this.running = java.util.Objects.requireNonNull(running, "running");
  }

}
