// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#updateTarget}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class UpdateTargetRequest {
  @JsonProperty("kind")
  final String kind;
  @JsonProperty("url")
  final String url;
  @JsonProperty("region")
  String region;
  @JsonProperty("access_key")
  String accessKey;
  @JsonProperty("secret")
  String secret;
  @JsonProperty("ca")
  String ca;

  public UpdateTargetRequest(String kind, String url) {
    this.kind = java.util.Objects.requireNonNull(kind, "kind");
    this.url = java.util.Objects.requireNonNull(url, "url");
  }

  /** Optional: region. */
  public UpdateTargetRequest region(String value) {
    this.region = value;
    return this;
  }

  /** Optional: access key. */
  public UpdateTargetRequest accessKey(String value) {
    this.accessKey = value;
    return this;
  }

  /** Secret key, or what web hook calls are signed with. Write only; leave out to keep it. */
  public UpdateTargetRequest secret(String value) {
    this.secret = value;
    return this;
  }

  /** Optional: ca. */
  public UpdateTargetRequest ca(String value) {
    this.ca = value;
    return this;
  }
}
