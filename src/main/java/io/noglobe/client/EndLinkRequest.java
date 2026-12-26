// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Arguments of {@link Noglobe#endLink}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class EndLinkRequest {
  final transient String id;

  public EndLinkRequest(String id) {
    this.id = java.util.Objects.requireNonNull(id, "id");
  }

}
