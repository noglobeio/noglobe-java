// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/** Arguments of {@link NoglobeAdmin#setObjectTags}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class SetObjectTagsRequest {
  final transient String key;
  @JsonProperty("tags")
  final Map<String, String> tags;

  public SetObjectTagsRequest(String key, Map<String, String> tags) {
    this.key = java.util.Objects.requireNonNull(key, "key");
    this.tags = java.util.Objects.requireNonNull(tags, "tags");
  }

}
