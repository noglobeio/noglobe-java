// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param startedAt Unix seconds; null: requested, not begun
 *
 * @param finishedAt Unix seconds; null: running
 *
 * @param chunks chunks
 *
 * @param bytes bytes
 *
 * @param replaced Bad copies that are replaced from good ones
 *
 * @param lost Bad copies without a good one
 *
 * @param lostObjects lost objects
 *
 * @param stopped Why the check ended early
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record DiskCheck(
    @JsonProperty("started_at") Long startedAt,
    @JsonProperty("finished_at") Long finishedAt,
    @JsonProperty("chunks") long chunks,
    @JsonProperty("bytes") long bytes,
    @JsonProperty("replaced") long replaced,
    @JsonProperty("lost") long lost,
    @JsonProperty("lost_objects") List<String> lostObjects,
    @JsonProperty("stopped") String stopped) {}
