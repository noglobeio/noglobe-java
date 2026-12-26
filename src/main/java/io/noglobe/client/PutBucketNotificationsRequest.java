// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Arguments of {@link Noglobe#putBucketNotifications}. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class PutBucketNotificationsRequest {
  @JsonProperty("rules")
  final List<NotificationRule> rules;

  public PutBucketNotificationsRequest(List<NotificationRule> rules) {
    this.rules = java.util.Objects.requireNonNull(rules, "rules");
  }

}
