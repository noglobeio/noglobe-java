// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Arguments of {@link NoglobeAdmin#deleteShareLink}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class DeleteShareLinkRequest {
  final transient String id;

  public DeleteShareLinkRequest(String id) {
    this.id = java.util.Objects.requireNonNull(id, "id");
  }

}
