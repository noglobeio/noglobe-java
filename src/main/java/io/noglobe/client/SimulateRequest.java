// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

/** Arguments of {@link Noglobe#simulate}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class SimulateRequest {
  @JsonProperty("user")
  final String user;
  @JsonProperty("action")
  final String action;
  @JsonProperty("resource")
  final String resource;
  @JsonProperty("context")
  Map<String, List<String>> context;

  public SimulateRequest(String user, String action, String resource) {
    this.user = java.util.Objects.requireNonNull(user, "user");
    this.action = java.util.Objects.requireNonNull(action, "action");
    this.resource = java.util.Objects.requireNonNull(resource, "resource");
  }

  /** Optional: context. */
  public SimulateRequest context(Map<String, List<String>> value) {
    this.context = value;
    return this;
  }
}
