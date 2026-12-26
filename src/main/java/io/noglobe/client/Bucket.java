// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param name name
 *
 * @param createdAt Unix seconds
 *
 * @param objects objects
 *
 * @param bytes bytes
 *
 * @param hasPolicy has policy
 *
 * @param publicValue Readable without an account: everything, or something in it. One of all, some, 
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Bucket(
    @JsonProperty("name") String name,
    @JsonProperty("created_at") long createdAt,
    @JsonProperty("objects") long objects,
    @JsonProperty("bytes") long bytes,
    @JsonProperty("has_policy") boolean hasPolicy,
    @JsonProperty("public") String publicValue) {}
