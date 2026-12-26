// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/** Arguments of {@link Noglobe#putObjectTags}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class PutObjectTagsRequest {
  final transient String key;
  @JsonProperty("tags")
  final Map<String, String> tags;

  public PutObjectTagsRequest(String key, Map<String, String> tags) {
    this.key = java.util.Objects.requireNonNull(key, "key");
    this.tags = java.util.Objects.requireNonNull(tags, "tags");
  }

}
