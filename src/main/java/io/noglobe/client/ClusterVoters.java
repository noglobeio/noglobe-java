// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param total total
 *
 * @param online online
 *
 * @param needed needed
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClusterVoters(
    @JsonProperty("total") long total,
    @JsonProperty("online") long online,
    @JsonProperty("needed") long needed) {}
