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
 * @param latest latest
 *
 * @param marker marker
 *
 * @param size size
 *
 * @param etag etag
 *
 * @param modified Unix seconds
 *
 * @param legalHold legal hold
 *
 * @param retention retention
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ObjectVersion(
    @JsonProperty("id") String id,
    @JsonProperty("latest") boolean latest,
    @JsonProperty("marker") boolean marker,
    @JsonProperty("size") Long size,
    @JsonProperty("etag") String etag,
    @JsonProperty("modified") long modified,
    @JsonProperty("legal_hold") boolean legalHold,
    @JsonProperty("retention") ObjectVersionRetention retention) {}
