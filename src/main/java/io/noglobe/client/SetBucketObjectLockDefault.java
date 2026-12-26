// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param mode One of GOVERNANCE, COMPLIANCE
 *
 * @param period period
 *
 * @param years years
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SetBucketObjectLockDefault(
    @JsonProperty("mode") String mode,
    @JsonProperty("period") long period,
    @JsonProperty("years") boolean years) {}
