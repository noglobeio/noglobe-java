// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param running running
 *
 * @param startedAt started at
 *
 * @param finishedAt finished at
 *
 * @param checked checked
 *
 * @param moved moved
 *
 * @param bytes bytes
 *
 * @param failed failed
 *
 * @param waiting Why it does not go on at the moment
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClusterRebalance(
    @JsonProperty("running") boolean running,
    @JsonProperty("started_at") Long startedAt,
    @JsonProperty("finished_at") Long finishedAt,
    @JsonProperty("checked") long checked,
    @JsonProperty("moved") long moved,
    @JsonProperty("bytes") long bytes,
    @JsonProperty("failed") long failed,
    @JsonProperty("waiting") String waiting) {}
