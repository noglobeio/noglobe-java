// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Arguments of {@link Noglobe#listObjects}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class ListObjectsRequest {
  transient String prefix;
  transient String after;

  public ListObjectsRequest() {}

  /** Optional: prefix. */
  public ListObjectsRequest prefix(String value) {
    this.prefix = value;
    return this;
  }

  /** Optional: after. */
  public ListObjectsRequest after(String value) {
    this.after = value;
    return this;
  }
}
