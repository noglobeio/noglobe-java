// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param waiting Events that are not sent yet
 *
 * @param lost Events dropped because too many were waiting
 *
 * @param error Why the last attempt failed
 *
 * @param since Unix seconds
 *
 * @param syncing Existing objects are being copied
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Queue(
    @JsonProperty("waiting") long waiting,
    @JsonProperty("lost") long lost,
    @JsonProperty("error") String error,
    @JsonProperty("since") Long since,
    @JsonProperty("syncing") Boolean syncing) {}
