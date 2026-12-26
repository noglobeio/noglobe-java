// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Arguments of {@link NoglobeAdmin#deleteObjects}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class DeleteObjectsRequest {
  @JsonProperty("keys")
  List<String> keys;
  @JsonProperty("prefix")
  String prefix;

  public DeleteObjectsRequest() {}

  /** Optional: keys. */
  public DeleteObjectsRequest keys(List<String> value) {
    this.keys = value;
    return this;
  }

  /** Folder, ending in /. */
  public DeleteObjectsRequest prefix(String value) {
    this.prefix = value;
    return this;
  }
}
