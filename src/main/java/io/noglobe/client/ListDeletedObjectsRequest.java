// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Arguments of {@link NoglobeAdmin#listDeletedObjects}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class ListDeletedObjectsRequest {
  transient String prefix;
  transient String after;

  public ListDeletedObjectsRequest() {}

  /** Optional: prefix. */
  public ListDeletedObjectsRequest prefix(String value) {
    this.prefix = value;
    return this;
  }

  /** Optional: after. */
  public ListDeletedObjectsRequest after(String value) {
    this.after = value;
    return this;
  }
}
