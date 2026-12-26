// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Arguments of {@link NoglobeAdmin#setBucketLifecycle}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class SetBucketLifecycleRequest {
  @JsonProperty("rules")
  final List<LifecycleRule> rules;

  public SetBucketLifecycleRequest(List<LifecycleRule> rules) {
    this.rules = java.util.Objects.requireNonNull(rules, "rules");
  }

}
