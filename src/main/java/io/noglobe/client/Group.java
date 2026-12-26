// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param name name
 *
 * @param createdAt Unix seconds
 *
 * @param members members
 *
 * @param policies policies
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Group(
    @JsonProperty("name") String name,
    @JsonProperty("created_at") long createdAt,
    @JsonProperty("members") List<String> members,
    @JsonProperty("policies") List<String> policies) {}
