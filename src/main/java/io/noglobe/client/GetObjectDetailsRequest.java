// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Arguments of {@link Noglobe#getObjectDetails}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class GetObjectDetailsRequest {
  final transient String key;

  public GetObjectDetailsRequest(String key) {
    this.key = java.util.Objects.requireNonNull(key, "key");
  }

}
