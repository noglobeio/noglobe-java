// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Arguments of {@link NoglobeAdmin#setBucketNotifications}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class SetBucketNotificationsRequest {
  @JsonProperty("rules")
  final List<NotificationRule> rules;

  public SetBucketNotificationsRequest(List<NotificationRule> rules) {
    this.rules = java.util.Objects.requireNonNull(rules, "rules");
  }

}
