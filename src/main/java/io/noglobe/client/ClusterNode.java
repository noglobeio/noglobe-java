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
 * @param address address
 *
 * @param role One of leader, follower, joining, not a member
 *
 * @param online online
 *
 * @param thisValue this
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClusterNode(
    @JsonProperty("id") long id,
    @JsonProperty("address") String address,
    @JsonProperty("role") String role,
    @JsonProperty("online") boolean online,
    @JsonProperty("this") boolean thisValue) {}
