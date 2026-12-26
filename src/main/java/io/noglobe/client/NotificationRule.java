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
 * @param target Name of a web hook
 *
 * @param events Such as s3:ObjectCreated:*
 *
 * @param prefix prefix
 *
 * @param suffix suffix
 *
 * @param queue queue
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record NotificationRule(
    @JsonProperty("id") String id,
    @JsonProperty("target") String target,
    @JsonProperty("events") List<String> events,
    @JsonProperty("prefix") String prefix,
    @JsonProperty("suffix") String suffix,
    @JsonProperty("queue") Queue queue) {}
