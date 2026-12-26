// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Arguments of {@link NoglobeAdmin#listObjectVersions}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class ListObjectVersionsRequest {
  final transient String key;

  public ListObjectVersionsRequest(String key) {
    this.key = java.util.Objects.requireNonNull(key, "key");
  }

}
