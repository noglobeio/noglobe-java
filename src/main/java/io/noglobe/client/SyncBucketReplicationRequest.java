// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#syncBucketReplication}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class SyncBucketReplicationRequest {
  @JsonProperty("id")
  final String id;

  public SyncBucketReplicationRequest(String id) {
    this.id = java.util.Objects.requireNonNull(id, "id");
  }

}
