// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.databind.JsonNode;

/** The calls of the API; see {@link NoglobeAdmin}. */
abstract class Calls {
  abstract <T> T call(String method, String path, Object body, Class<T> type);

  abstract String path(String template, String... values);

  abstract String query(Object... pairs);

  /** List buckets. */
  public ListBucketsResult listBuckets() {
    return call("GET", "/buckets", null, ListBucketsResult.class);
  }

  /** Create a bucket. */
  public void createBucket(CreateBucketRequest request) {
    call("POST", "/buckets", request, Void.class);
  }

  /** Details of a bucket. */
  public JsonNode getBucket(String bucket) {
    return call("GET", path("/buckets/{bucket}", bucket), null, JsonNode.class);
  }

  /** Delete an empty bucket. */
  public void deleteBucket(String bucket) {
    call("DELETE", path("/buckets/{bucket}", bucket), null, Void.class);
  }

  /** Read the bucket policy. */
  public GetBucketPolicyResult getBucketPolicy(String bucket) {
    return call("GET", path("/buckets/{bucket}/policy", bucket), null, GetBucketPolicyResult.class);
  }

  /** Replace the bucket policy. */
  public void setBucketPolicy(String bucket, SetBucketPolicyRequest request) {
    call("PUT", path("/buckets/{bucket}/policy", bucket), request, Void.class);
  }

  /** Remove the bucket policy. */
  public void deleteBucketPolicy(String bucket) {
    call("DELETE", path("/buckets/{bucket}/policy", bucket), null, Void.class);
  }

  /** Turn versioning on or suspend it. */
  public void setBucketVersioning(String bucket, SetBucketVersioningRequest request) {
    call("PUT", path("/buckets/{bucket}/versioning", bucket), request, Void.class);
  }

  /** Encrypt new objects on disk. */
  public void setBucketEncryption(String bucket, SetBucketEncryptionRequest request) {
    call("PUT", path("/buckets/{bucket}/encryption", bucket), request, Void.class);
  }

  /** Turn object lock on, or change the default retention. */
  public void setBucketObjectLock(String bucket, SetBucketObjectLockRequest request) {
    call("PUT", path("/buckets/{bucket}/object-lock", bucket), request, Void.class);
  }

  /** Read the lifecycle rules. */
  public GetBucketLifecycleResult getBucketLifecycle(String bucket) {
    return call("GET", path("/buckets/{bucket}/lifecycle", bucket), null, GetBucketLifecycleResult.class);
  }

  /** Replace the lifecycle rules; an empty list removes them. */
  public void setBucketLifecycle(String bucket, SetBucketLifecycleRequest request) {
    call("PUT", path("/buckets/{bucket}/lifecycle", bucket), request, Void.class);
  }

  /** Replace the tags of a bucket. */
  public void setBucketTags(String bucket, SetBucketTagsRequest request) {
    call("PUT", path("/buckets/{bucket}/tags", bucket), request, Void.class);
  }

  /** Replace the rules for web pages of other origins; an empty list removes them. */
  public void setBucketCors(String bucket, SetBucketCorsRequest request) {
    call("PUT", path("/buckets/{bucket}/cors", bucket), request, Void.class);
  }

  /** Read the notification rules and what waits to be sent. */
  public GetBucketNotificationsResult getBucketNotifications(String bucket) {
    return call("GET", path("/buckets/{bucket}/notifications", bucket), null, GetBucketNotificationsResult.class);
  }

  /** Replace the notification rules; the field queue is ignored. */
  public void setBucketNotifications(String bucket, SetBucketNotificationsRequest request) {
    call("PUT", path("/buckets/{bucket}/notifications", bucket), request, Void.class);
  }

  /** Read the replication rules and what waits to be sent. */
  public GetBucketReplicationResult getBucketReplication(String bucket) {
    return call("GET", path("/buckets/{bucket}/replication", bucket), null, GetBucketReplicationResult.class);
  }

  /** Replace the replication rules; the field queue is ignored. */
  public void setBucketReplication(String bucket, SetBucketReplicationRequest request) {
    call("PUT", path("/buckets/{bucket}/replication", bucket), request, Void.class);
  }

  /** Copy all objects again that the other side does not have. */
  public void syncBucketReplication(String bucket, SyncBucketReplicationRequest request) {
    call("POST", path("/buckets/{bucket}/replication/sync", bucket), request, Void.class);
  }

  /** List web hooks and S3 servers. */
  public ListTargetsResult listTargets() {
    return call("GET", "/admin/targets", null, ListTargetsResult.class);
  }

  /** Add a web hook or an S3 server. */
  public void createTarget(CreateTargetRequest request) {
    call("POST", "/admin/targets", request, Void.class);
  }

  /** Change a target. */
  public void updateTarget(String target, UpdateTargetRequest request) {
    call("PUT", path("/admin/targets/{name}", target), request, Void.class);
  }

  /** Remove a target that no bucket uses. */
  public void deleteTarget(String target) {
    call("DELETE", path("/admin/targets/{name}", target), null, Void.class);
  }

  /** Try to reach a target with its credentials. */
  public TestTargetResult testTarget(String target) {
    return call("POST", path("/admin/targets/{name}/test", target), null, TestTargetResult.class);
  }

  /** Replace the tags of an object. */
  public void setObjectTags(String bucket, SetObjectTagsRequest request) {
    call("PUT", path("/buckets/{bucket}/object/tags", bucket) + query("key", request.key), request, Void.class);
  }

  /** Versions of one object, newest first. */
  public ListObjectVersionsResult listObjectVersions(String bucket, ListObjectVersionsRequest request) {
    return call("GET", path("/buckets/{bucket}/versions", bucket) + query("key", request.key), null, ListObjectVersionsResult.class);
  }

  /** Make a version the current one, or delete it for good. */
  public void changeObjectVersion(String bucket, ChangeObjectVersionRequest request) {
    call("POST", path("/buckets/{bucket}/versions", bucket), request, Void.class);
  }

  /** Objects hidden by a delete marker. */
  public ListDeletedObjectsResult listDeletedObjects(String bucket, ListDeletedObjectsRequest request) {
    return call("GET", path("/buckets/{bucket}/deleted", bucket) + query("prefix", request.prefix, "after", request.after), null, ListDeletedObjectsResult.class);
  }

  /** Bring a deleted object back. */
  public void restoreDeletedObject(String bucket, RestoreDeletedObjectRequest request) {
    call("POST", path("/buckets/{bucket}/undelete", bucket), request, Void.class);
  }

  /** What people without an account can read. */
  public GetSharingResult getSharing(String bucket, GetSharingRequest request) {
    return call("GET", path("/buckets/{bucket}/sharing", bucket) + query("key", request.key), null, GetSharingResult.class);
  }

  /** Make an object, a folder or the bucket public or private. */
  public SetPublicAccessResult setPublicAccess(String bucket, SetPublicAccessRequest request) {
    return call("PUT", path("/buckets/{bucket}/sharing/public", bucket), request, SetPublicAccessResult.class);
  }

  /** Create a link to an object. */
  public Link createShareLink(String bucket, CreateShareLinkRequest request) {
    return call("POST", path("/buckets/{bucket}/sharing/links", bucket), request, Link.class);
  }

  /** End a link. */
  public void deleteShareLink(String bucket, DeleteShareLinkRequest request) {
    call("DELETE", path("/buckets/{bucket}/sharing/links", bucket) + query("id", request.id), null, Void.class);
  }

  /** Delete up to 1000 keys, or a folder: repeat it while more is true. */
  public DeleteObjectsResult deleteObjects(String bucket, DeleteObjectsRequest request) {
    return call("POST", path("/buckets/{bucket}/delete", bucket), request, DeleteObjectsResult.class);
  }

  /** Unfinished multipart uploads. */
  public JsonNode listUnfinishedUploads(String bucket) {
    return call("GET", path("/buckets/{bucket}/uploads", bucket), null, JsonNode.class);
  }

  /** Abort a multipart upload. */
  public void abortUpload(String bucket, AbortUploadRequest request) {
    call("DELETE", path("/buckets/{bucket}/uploads", bucket) + query("key", request.key, "id", request.id), null, Void.class);
  }

  /** List users. */
  public ListUsersResult listUsers() {
    return call("GET", "/iam/users", null, ListUsersResult.class);
  }

  /** Create a user. */
  public void createUser(CreateUserRequest request) {
    call("POST", "/iam/users", request, Void.class);
  }

  /** Details of a user. */
  public UserDetail getUser(String user) {
    return call("GET", path("/iam/users/{name}", user), null, UserDetail.class);
  }

  /** Delete a user. */
  public void deleteUser(String user) {
    call("DELETE", path("/iam/users/{name}", user), null, Void.class);
  }

  /** Enable or disable a user. */
  public void setUserStatus(String user, SetUserStatusRequest request) {
    call("POST", path("/iam/users/{name}/status", user), request, Void.class);
  }

  /** Set a user's password. */
  public void setUserPassword(String user, SetUserPasswordRequest request) {
    call("POST", path("/iam/users/{name}/password", user), request, Void.class);
  }

  /** Remove a user's second factor. */
  public void resetUserMfa(String user) {
    call("POST", path("/iam/users/{name}/mfa/reset", user), null, Void.class);
  }

  /** Attach a policy. */
  public void attachUserPolicy(String user, AttachUserPolicyRequest request) {
    call("POST", path("/iam/users/{name}/policies", user), request, Void.class);
  }

  /** Detach a policy. */
  public void detachUserPolicy(String user, String policy) {
    call("DELETE", path("/iam/users/{name}/policies/{policy}", user, policy), null, Void.class);
  }

  /** Open sessions of a user. */
  public JsonNode listUserSessions(String user) {
    return call("GET", path("/iam/users/{name}/sessions", user), null, JsonNode.class);
  }

  /** End a session. */
  public void deleteSession(String sessionId) {
    call("DELETE", path("/iam/sessions/{id}", sessionId), null, Void.class);
  }

  /** List a user's access keys. */
  public ListUserAccessKeysResult listUserAccessKeys(String user) {
    return call("GET", path("/iam/users/{name}/keys", user), null, ListUserAccessKeysResult.class);
  }

  /** Create an access key or service account. */
  public NewAccessKey createAccessKey(String user, CreateAccessKeyRequest request) {
    return call("POST", path("/iam/users/{name}/keys", user), request, NewAccessKey.class);
  }

  /** Enable or disable a key. */
  public void setAccessKeyStatus(String keyId, SetAccessKeyStatusRequest request) {
    call("POST", path("/iam/keys/{id}/status", keyId), request, Void.class);
  }

  /** Delete a key. */
  public void deleteAccessKey(String keyId) {
    call("DELETE", path("/iam/keys/{id}", keyId), null, Void.class);
  }

  /** List groups. */
  public ListGroupsResult listGroups() {
    return call("GET", "/iam/groups", null, ListGroupsResult.class);
  }

  /** Create a group. */
  public void createGroup(CreateGroupRequest request) {
    call("POST", "/iam/groups", request, Void.class);
  }

  /** Details of a group. */
  public Group getGroup(String group) {
    return call("GET", path("/iam/groups/{name}", group), null, Group.class);
  }

  /** Delete a group. */
  public void deleteGroup(String group) {
    call("DELETE", path("/iam/groups/{name}", group), null, Void.class);
  }

  /** Add a member. */
  public void addGroupMember(String group, AddGroupMemberRequest request) {
    call("POST", path("/iam/groups/{name}/members", group), request, Void.class);
  }

  /** Remove a member. */
  public void removeGroupMember(String group, String user) {
    call("DELETE", path("/iam/groups/{name}/members/{user}", group, user), null, Void.class);
  }

  /** Attach a policy. */
  public void attachGroupPolicy(String group, AttachGroupPolicyRequest request) {
    call("POST", path("/iam/groups/{name}/policies", group), request, Void.class);
  }

  /** Detach a policy. */
  public void detachGroupPolicy(String group, String policy) {
    call("DELETE", path("/iam/groups/{name}/policies/{policy}", group, policy), null, Void.class);
  }

  /** List policies. */
  public JsonNode listPolicies() {
    return call("GET", "/iam/policies", null, JsonNode.class);
  }

  /** Create or change a policy. */
  public void setPolicy(SetPolicyRequest request) {
    call("POST", "/iam/policies", request, Void.class);
  }

  /** A policy with its versions. */
  public JsonNode getPolicy(String policy) {
    return call("GET", path("/iam/policies/{name}", policy), null, JsonNode.class);
  }

  /** Delete a policy. */
  public void deletePolicy(String policy) {
    call("DELETE", path("/iam/policies/{name}", policy), null, Void.class);
  }

  /** Check a document without saving. */
  public ValidatePolicyResult validatePolicy(ValidatePolicyRequest request) {
    return call("POST", "/iam/policy-check", request, ValidatePolicyResult.class);
  }

  /** Known actions, conditions and operators. */
  public JsonNode getPolicyCatalogue() {
    return call("GET", "/iam/policy-catalogue", null, JsonNode.class);
  }

  /** Would this request be allowed?. */
  public SimulatePolicyResult simulatePolicy(SimulatePolicyRequest request) {
    return call("POST", "/iam/simulate", request, SimulatePolicyResult.class);
  }

  /** List providers. */
  public JsonNode listIdentityProviders() {
    return call("GET", "/iam/identity-providers", null, JsonNode.class);
  }

  /** Add a provider. */
  public void createIdentityProvider(CreateIdentityProviderRequest request) {
    call("POST", "/iam/identity-providers", request, Void.class);
  }

  /** A provider. */
  public Provider getIdentityProvider(String provider) {
    return call("GET", path("/iam/identity-providers/{id}", provider), null, Provider.class);
  }

  /** Change a provider. */
  public void updateIdentityProvider(String provider, UpdateIdentityProviderRequest request) {
    call("PUT", path("/iam/identity-providers/{id}", provider), request, Void.class);
  }

  /** Remove a provider. */
  public void deleteIdentityProvider(String provider) {
    call("DELETE", path("/iam/identity-providers/{id}", provider), null, Void.class);
  }

  /** Read a provider's configuration. */
  public void testIdentityProvider(TestIdentityProviderRequest request) {
    call("POST", "/iam/identity-provider-test", request, Void.class);
  }

  /** Findings for the security center. */
  public JsonNode getSecurityOverview() {
    return call("GET", "/security/overview", null, JsonNode.class);
  }

  /** Every access key. */
  public ListAccessKeysResult listAccessKeys() {
    return call("GET", "/security/keys", null, ListAccessKeysResult.class);
  }

  /** Every open session. */
  public JsonNode listSessions() {
    return call("GET", "/security/sessions", null, JsonNode.class);
  }

  /** Version and disks of this node. */
  public JsonNode getSystemInfo() {
    return call("GET", "/system/info", null, JsonNode.class);
  }

  /** Nodes, disks and repairs. */
  public Cluster getCluster() {
    return call("GET", "/cluster", null, Cluster.class);
  }

  /** Declare a missing disk lost. */
  public void declareDiskLost(DeclareDiskLostRequest request) {
    call("POST", "/cluster/lost-disks", request, Void.class);
  }

  /** Remove a stopped node. */
  public void removeNode(String node) {
    call("DELETE", path("/cluster/nodes/{id}", node), null, Void.class);
  }

  /** Check all stored data now. */
  public void startDiskCheck() {
    call("POST", "/cluster/scrub", null, Void.class);
  }

  /** Start or stop moving data to disks and nodes that were added. */
  public void setRebalancing(SetRebalancingRequest request) {
    call("POST", "/cluster/rebalance", request, Void.class);
  }
}
