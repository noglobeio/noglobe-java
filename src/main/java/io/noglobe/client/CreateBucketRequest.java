// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#createBucket}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class CreateBucketRequest {
  @JsonProperty("name")
  final String name;
  @JsonProperty("versioning")
  Boolean versioning;
  @JsonProperty("object_lock")
  Boolean objectLock;
  @JsonProperty("encryption")
  Boolean encryption;

  public CreateBucketRequest(String name) {
    this.name = java.util.Objects.requireNonNull(name, "name");
  }

  /** Optional: versioning. */
  public CreateBucketRequest versioning(Boolean value) {
    this.versioning = value;
    return this;
  }

  /** Optional: object lock. */
  public CreateBucketRequest objectLock(Boolean value) {
    this.objectLock = value;
    return this;
  }

  /** Optional: encryption. */
  public CreateBucketRequest encryption(Boolean value) {
    this.encryption = value;
    return this;
  }
}
