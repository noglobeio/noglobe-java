// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/** Arguments of {@link NoglobeAdmin#setBucketTags}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class SetBucketTagsRequest {
  @JsonProperty("tags")
  final Map<String, String> tags;

  public SetBucketTagsRequest(Map<String, String> tags) {
    this.tags = java.util.Objects.requireNonNull(tags, "tags");
  }

}
