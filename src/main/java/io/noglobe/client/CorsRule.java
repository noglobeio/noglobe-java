// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param id id
 *
 * @param origins origins
 *
 * @param methods methods
 *
 * @param headers headers
 *
 * @param expose expose
 *
 * @param maxAge Seconds
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CorsRule(
    @JsonProperty("id") String id,
    @JsonProperty("origins") List<String> origins,
    @JsonProperty("methods") List<String> methods,
    @JsonProperty("headers") List<String> headers,
    @JsonProperty("expose") List<String> expose,
    @JsonProperty("max_age") Long maxAge) {}
