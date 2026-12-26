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
 * @param enabled enabled
 *
 * @param target Name of an S3 server
 *
 * @param bucket Bucket on that server
 *
 * @param prefix prefix
 *
 * @param deletes Also delete there what is deleted here
 *
 * @param existing Copy the objects that exist already
 *
 * @param queue queue
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ReplicationRule(
    @JsonProperty("id") String id,
    @JsonProperty("enabled") boolean enabled,
    @JsonProperty("target") String target,
    @JsonProperty("bucket") String bucket,
    @JsonProperty("prefix") String prefix,
    @JsonProperty("deletes") Boolean deletes,
    @JsonProperty("existing") Boolean existing,
    @JsonProperty("queue") Queue queue) {}
