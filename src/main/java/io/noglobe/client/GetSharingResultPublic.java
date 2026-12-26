// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param path path
 *
 * @param address address
 *
 * @param by by
 *
 * @param at Unix seconds
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record GetSharingResultPublic(
    @JsonProperty("path") String path,
    @JsonProperty("address") String address,
    @JsonProperty("by") String by,
    @JsonProperty("at") long at) {}
