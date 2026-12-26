// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param key key
 *
 * @param id id
 *
 * @param deletedAt Unix seconds
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ListDeletedObjectsResultEntry(
    @JsonProperty("key") String key,
    @JsonProperty("id") String id,
    @JsonProperty("deleted_at") long deletedAt) {}
