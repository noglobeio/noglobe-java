// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/** Arguments of {@link Noglobe#putBucketTags}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class PutBucketTagsRequest {
  @JsonProperty("tags")
  final Map<String, String> tags;

  public PutBucketTagsRequest(Map<String, String> tags) {
    this.tags = java.util.Objects.requireNonNull(tags, "tags");
  }

}
