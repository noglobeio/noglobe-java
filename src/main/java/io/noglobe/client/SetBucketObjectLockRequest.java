// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#setBucketObjectLock}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class SetBucketObjectLockRequest {
  @JsonProperty("default")
  final SetBucketObjectLockDefault defaultValue;

  public SetBucketObjectLockRequest(SetBucketObjectLockDefault defaultValue) {
    this.defaultValue = java.util.Objects.requireNonNull(defaultValue, "defaultValue");
  }

}
