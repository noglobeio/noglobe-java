// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param id id
 *
 * @param enabled enabled
 *
 * @param prefix prefix
 *
 * @param largerThan larger than
 *
 * @param smallerThan smaller than
 *
 * @param expireDays expire days
 *
 * @param expireDate Unix seconds, midnight UTC
 *
 * @param expireMarkers expire markers
 *
 * @param noncurrentDays noncurrent days
 *
 * @param noncurrentKeep noncurrent keep
 *
 * @param abortDays abort days
 *
 * @param tags Only objects with all of these tags
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record LifecycleRule(
    @JsonProperty("id") String id,
    @JsonProperty("enabled") boolean enabled,
    @JsonProperty("prefix") String prefix,
    @JsonProperty("larger_than") Long largerThan,
    @JsonProperty("smaller_than") Long smallerThan,
    @JsonProperty("expire_days") Long expireDays,
    @JsonProperty("expire_date") Long expireDate,
    @JsonProperty("expire_markers") Boolean expireMarkers,
    @JsonProperty("noncurrent_days") Long noncurrentDays,
    @JsonProperty("noncurrent_keep") Long noncurrentKeep,
    @JsonProperty("abort_days") Long abortDays,
    @JsonProperty("tags") Map<String, String> tags) {}
