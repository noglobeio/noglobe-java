// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param id id
 *
 * @param node node
 *
 * @param status One of online, missing, lost
 *
 * @param inUse in use
 *
 * @param sizeBytes size bytes
 *
 * @param freeBytes free bytes
 *
 * @param acceptsData False if too little space is left for new data
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClusterDisk(
    @JsonProperty("id") String id,
    @JsonProperty("node") Long node,
    @JsonProperty("status") String status,
    @JsonProperty("in_use") boolean inUse,
    @JsonProperty("size_bytes") Long sizeBytes,
    @JsonProperty("free_bytes") Long freeBytes,
    @JsonProperty("accepts_data") Boolean acceptsData) {}
