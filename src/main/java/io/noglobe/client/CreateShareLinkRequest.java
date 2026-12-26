// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#createShareLink}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class CreateShareLinkRequest {
  @JsonProperty("key")
  final String key;
  @JsonProperty("seconds")
  final Long seconds;
  @JsonProperty("download")
  final Boolean download;

  public CreateShareLinkRequest(String key, Long seconds, Boolean download) {
    this.key = java.util.Objects.requireNonNull(key, "key");
    this.seconds = java.util.Objects.requireNonNull(seconds, "seconds");
    this.download = java.util.Objects.requireNonNull(download, "download");
  }

}
