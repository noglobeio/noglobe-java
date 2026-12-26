// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param days Every disk is checked so often; 0: never
 *
 * @param disks By disk id
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClusterScrub(
    @JsonProperty("days") long days,
    @JsonProperty("disks") Map<String, DiskCheck> disks) {}
