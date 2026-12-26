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
 * @param kind One of webhook, s3
 *
 * @param url url
 *
 * @param region region
 *
 * @param accessKey access key
 *
 * @param hasSecret has secret
 *
 * @param ca Certificate authority in PEM format; empty: the public ones
 *
 * @param buckets Buckets that use it
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Target(
    @JsonProperty("name") String name,
    @JsonProperty("kind") String kind,
    @JsonProperty("url") String url,
    @JsonProperty("region") String region,
    @JsonProperty("access_key") String accessKey,
    @JsonProperty("has_secret") boolean hasSecret,
    @JsonProperty("ca") String ca,
    @JsonProperty("buckets") List<String> buckets) {}
