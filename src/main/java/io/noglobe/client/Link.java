// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param id id
 *
 * @param key key
 *
 * @param by by
 *
 * @param createdAt Unix seconds
 *
 * @param expiresAt Unix seconds
 *
 * @param download download
 *
 * @param address Path and query of the link, for its creator and root
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Link(
    @JsonProperty("id") String id,
    @JsonProperty("key") String key,
    @JsonProperty("by") String by,
    @JsonProperty("created_at") long createdAt,
    @JsonProperty("expires_at") long expiresAt,
    @JsonProperty("download") boolean download,
    @JsonProperty("address") String address) {}
