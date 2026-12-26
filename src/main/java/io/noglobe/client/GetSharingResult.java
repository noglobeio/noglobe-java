// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param enabled enabled
 *
 * @param base base
 *
 * @param publicValue public
 *
 * @param links links
 *
 * @param canPublishAll can publish all
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record GetSharingResult(
    @JsonProperty("enabled") boolean enabled,
    @JsonProperty("base") String base,
    @JsonProperty("public") List<GetSharingResultPublic> publicValue,
    @JsonProperty("links") List<Link> links,
    @JsonProperty("can_publish_all") boolean canPublishAll) {}
