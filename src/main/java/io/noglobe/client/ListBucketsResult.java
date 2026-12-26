// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param buckets buckets
 *
 * @param canCreate can create
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ListBucketsResult(
    @JsonProperty("buckets") List<Bucket> buckets,
    @JsonProperty("can_create") boolean canCreate) {}
