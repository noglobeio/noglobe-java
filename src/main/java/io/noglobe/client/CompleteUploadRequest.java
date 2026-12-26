// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Arguments of {@link Noglobe#completeUpload}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class CompleteUploadRequest {
  @JsonProperty("key")
  final String key;
  @JsonProperty("id")
  final String id;
  @JsonProperty("parts")
  final List<CompleteUploadPart> parts;
  @JsonProperty("overwrite")
  Boolean overwrite;

  public CompleteUploadRequest(String key, String id, List<CompleteUploadPart> parts) {
    this.key = java.util.Objects.requireNonNull(key, "key");
    this.id = java.util.Objects.requireNonNull(id, "id");
    this.parts = java.util.Objects.requireNonNull(parts, "parts");
  }

  /** Optional: overwrite. */
  public CompleteUploadRequest overwrite(Boolean value) {
    this.overwrite = value;
    return this;
  }
}
