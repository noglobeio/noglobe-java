// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Part of an answer or a request. What the server may leave out is {@code null}.
 *
 * @param mode One of standalone, distributed
 *
 * @param node node
 *
 * @param leader leader
 *
 * @param voters voters
 *
 * @param nodes nodes
 *
 * @param disks disks
 *
 * @param repair repair
 *
 * @param scrub scrub
 *
 * @param rebalance rebalance
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Cluster(
    @JsonProperty("mode") String mode,
    @JsonProperty("node") long node,
    @JsonProperty("leader") Long leader,
    @JsonProperty("voters") ClusterVoters voters,
    @JsonProperty("nodes") List<ClusterNode> nodes,
    @JsonProperty("disks") List<ClusterDisk> disks,
    @JsonProperty("repair") ClusterRepair repair,
    @JsonProperty("scrub") ClusterScrub scrub,
    @JsonProperty("rebalance") ClusterRebalance rebalance) {}
