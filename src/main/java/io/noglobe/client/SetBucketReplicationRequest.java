// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Arguments of {@link NoglobeAdmin#setBucketReplication}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class SetBucketReplicationRequest {
  @JsonProperty("rules")
  final List<ReplicationRule> rules;

  public SetBucketReplicationRequest(List<ReplicationRule> rules) {
    this.rules = java.util.Objects.requireNonNull(rules, "rules");
  }

}
