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
 * @param isRoot is root
 *
 * @param status One of active, disabled
 *
 * @param createdAt Unix seconds
 *
 * @param mfaEnabled mfa enabled
 *
 * @param groups groups
 *
 * @param policies policies
 *
 * @param locked locked
 *
 * @param passwordSet password set
 *
 * @param isSelf is self
 *
 * @param canManage False if this user has administrative rights that the caller lacks
 *
 * @param sessionCount session count
 *
 * @param accessKeys access keys
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record UserDetail(
    @JsonProperty("name") String name,
    @JsonProperty("is_root") boolean isRoot,
    @JsonProperty("status") String status,
    @JsonProperty("created_at") long createdAt,
    @JsonProperty("mfa_enabled") boolean mfaEnabled,
    @JsonProperty("groups") List<String> groups,
    @JsonProperty("policies") List<String> policies,
    @JsonProperty("locked") boolean locked,
    @JsonProperty("password_set") boolean passwordSet,
    @JsonProperty("is_self") boolean isSelf,
    @JsonProperty("can_manage") boolean canManage,
    @JsonProperty("session_count") long sessionCount,
    @JsonProperty("access_keys") List<AccessKey> accessKeys) {}
