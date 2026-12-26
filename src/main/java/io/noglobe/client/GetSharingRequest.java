// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Arguments of {@link NoglobeAdmin#getSharing}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class GetSharingRequest {
  transient String key;

  public GetSharingRequest() {}

  /** Optional: key. */
  public GetSharingRequest key(String value) {
    this.key = value;
    return this;
  }
}
