// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Arguments of {@link NoglobeAdmin#createTarget}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class CreateTargetRequest {
  @JsonProperty("name")
  final String name;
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

  public CreateTargetRequest(String name, String kind, String url) {
    this.name = java.util.Objects.requireNonNull(name, "name");
    this.kind = java.util.Objects.requireNonNull(kind, "kind");
    this.url = java.util.Objects.requireNonNull(url, "url");
  }

  /** Optional: region. */
  public CreateTargetRequest region(String value) {
    this.region = value;
    return this;
  }

  /** Optional: access key. */
  public CreateTargetRequest accessKey(String value) {
    this.accessKey = value;
    return this;
  }

  /** Secret key, or what web hook calls are signed with. Write only; leave out to keep it. */
  public CreateTargetRequest secret(String value) {
    this.secret = value;
    return this;
  }

  /** Optional: ca. */
  public CreateTargetRequest ca(String value) {
    this.ca = value;
    return this;
  }
}
