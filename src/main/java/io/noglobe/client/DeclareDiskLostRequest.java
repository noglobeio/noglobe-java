// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#declareDiskLost}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class DeclareDiskLostRequest {
  @JsonProperty("disk_id")
  final String diskId;

  public DeclareDiskLostRequest(String diskId) {
    this.diskId = java.util.Objects.requireNonNull(diskId, "diskId");
  }

}
