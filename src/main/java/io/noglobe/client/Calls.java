// Written by clients/generate.mjs from docs/api/openapi.json.
package io.noglobe.client;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpRequest;

/** The calls of the API; see {@link Noglobe}. */
abstract class Calls {
  abstract <T> T call(String method, String path, Object body, Class<T> type) throws IOException, InterruptedException;

  abstract <T> T upload(String method, String path, HttpRequest.BodyPublisher data, Class<T> type)
      throws IOException, InterruptedException;

  abstract InputStream stream(String method, String path) throws IOException, InterruptedException;

  abstract String path(String template, String... values);

  abstract String query(Object... pairs);

  /** Begin two-factor enrollment. */
  public StartMfaEnrollmentResult startMfaEnrollment(StartMfaEnrollmentRequest request) throws IOException, InterruptedException {
    return call("POST", "/auth/mfa/enroll/start", request, StartMfaEnrollmentResult.class);
  }

  /** Confirm two-factor enrollment. */
  public FinishMfaEnrollmentResult finishMfaEnrollment(FinishMfaEnrollmentRequest request) throws IOException, InterruptedException {
    return call("POST", "/auth/mfa/enroll/finish", request, FinishMfaEnrollmentResult.class);
  }

  /** Who is signed in, and what they may administer. */
  public SessionInfo getSession() throws IOException, InterruptedException {
    return call("GET", "/auth/session", null, SessionInfo.class);
  }

  /** Change your password. */
  public void changePassword(ChangePasswordRequest request) throws IOException, InterruptedException {
    call("POST", "/auth/password", request, Void.class);
  }

  /** Providers offered on the sign-in page. */
  public JsonNode listSignInProviders() throws IOException, InterruptedException {
    return call("GET", "/auth/providers", null, JsonNode.class);
  }

  /** List buckets. */
  public ListBucketsResult listBuckets() throws IOException, InterruptedException {
    return call("GET", "/buckets", null, ListBucketsResult.class);
  }

  /** Create a bucket. */
  public void createBucket(CreateBucketRequest request) throws IOException, InterruptedException {
    call("POST", "/buckets", request, Void.class);
  }

  /** Details of a bucket. */
  public JsonNode getBucket(String bucket) throws IOException, InterruptedException {
    return call("GET", path("/buckets/{bucket}", bucket), null, JsonNode.class);
  }

  /** Delete an empty bucket. */
  public void deleteBucket(String bucket) throws IOException, InterruptedException {
    call("DELETE", path("/buckets/{bucket}", bucket), null, Void.class);
  }

  /** Read the bucket policy. */
  public GetBucketPolicyResult getBucketPolicy(String bucket) throws IOException, InterruptedException {
    return call("GET", path("/buckets/{bucket}/policy", bucket), null, GetBucketPolicyResult.class);
  }

  /** Replace the bucket policy. */
  public void putBucketPolicy(String bucket, PutBucketPolicyRequest request) throws IOException, InterruptedException {
    call("PUT", path("/buckets/{bucket}/policy", bucket), request, Void.class);
  }

  /** Remove the bucket policy. */
  public void deleteBucketPolicy(String bucket) throws IOException, InterruptedException {
    call("DELETE", path("/buckets/{bucket}/policy", bucket), null, Void.class);
  }

  /** Turn versioning on or suspend it. */
  public void setBucketVersioning(String bucket, SetBucketVersioningRequest request) throws IOException, InterruptedException {
    call("PUT", path("/buckets/{bucket}/versioning", bucket), request, Void.class);
  }

  /** Encrypt new objects on disk. */
  public void setBucketEncryption(String bucket, SetBucketEncryptionRequest request) throws IOException, InterruptedException {
    call("PUT", path("/buckets/{bucket}/encryption", bucket), request, Void.class);
  }

  /** Turn object lock on, or change the default retention. */
  public void setBucketObjectLock(String bucket, SetBucketObjectLockRequest request) throws IOException, InterruptedException {
    call("PUT", path("/buckets/{bucket}/object-lock", bucket), request, Void.class);
  }

  /** Read the lifecycle rules. */
  public GetBucketLifecycleResult getBucketLifecycle(String bucket) throws IOException, InterruptedException {
    return call("GET", path("/buckets/{bucket}/lifecycle", bucket), null, GetBucketLifecycleResult.class);
  }

  /** Replace the lifecycle rules; an empty list removes them. */
  public void putBucketLifecycle(String bucket, PutBucketLifecycleRequest request) throws IOException, InterruptedException {
    call("PUT", path("/buckets/{bucket}/lifecycle", bucket), request, Void.class);
  }

  /** Replace the tags of a bucket. */
  public void putBucketTags(String bucket, PutBucketTagsRequest request) throws IOException, InterruptedException {
    call("PUT", path("/buckets/{bucket}/tags", bucket), request, Void.class);
  }

  /** Replace the rules for web pages of other origins; an empty list removes them. */
  public void putBucketCors(String bucket, PutBucketCorsRequest request) throws IOException, InterruptedException {
    call("PUT", path("/buckets/{bucket}/cors", bucket), request, Void.class);
  }

  /** Read the notification rules and what waits to be sent. */
  public GetBucketNotificationsResult getBucketNotifications(String bucket) throws IOException, InterruptedException {
    return call("GET", path("/buckets/{bucket}/notifications", bucket), null, GetBucketNotificationsResult.class);
  }

  /** Replace the notification rules; the field queue is ignored. */
  public void putBucketNotifications(String bucket, PutBucketNotificationsRequest request) throws IOException, InterruptedException {
    call("PUT", path("/buckets/{bucket}/notifications", bucket), request, Void.class);
  }

  /** Read the replication rules and what waits to be sent. */
  public GetBucketReplicationResult getBucketReplication(String bucket) throws IOException, InterruptedException {
    return call("GET", path("/buckets/{bucket}/replication", bucket), null, GetBucketReplicationResult.class);
  }

  /** Replace the replication rules; the field queue is ignored. */
  public void putBucketReplication(String bucket, PutBucketReplicationRequest request) throws IOException, InterruptedException {
    call("PUT", path("/buckets/{bucket}/replication", bucket), request, Void.class);
  }

  /** Copy all objects again that the other side does not have. */
  public void syncBucketReplication(String bucket, SyncBucketReplicationRequest request) throws IOException, InterruptedException {
    call("POST", path("/buckets/{bucket}/replication/sync", bucket), request, Void.class);
  }

  /** List web hooks and S3 servers. */
  public ListTargetsResult listTargets() throws IOException, InterruptedException {
    return call("GET", "/admin/targets", null, ListTargetsResult.class);
  }

  /** Add a web hook or an S3 server. */
  public void createTarget(CreateTargetRequest request) throws IOException, InterruptedException {
    call("POST", "/admin/targets", request, Void.class);
  }

  /** Change a target. */
  public void putTarget(String target, PutTargetRequest request) throws IOException, InterruptedException {
    call("PUT", path("/admin/targets/{name}", target), request, Void.class);
  }

  /** Remove a target that no bucket uses. */
  public void deleteTarget(String target) throws IOException, InterruptedException {
    call("DELETE", path("/admin/targets/{name}", target), null, Void.class);
  }

  /** Try to reach a target with its credentials. */
  public TestTargetResult testTarget(String target) throws IOException, InterruptedException {
    return call("POST", path("/admin/targets/{name}/test", target), null, TestTargetResult.class);
  }

  /** Replace the tags of an object. */
  public void putObjectTags(String bucket, PutObjectTagsRequest request) throws IOException, InterruptedException {
    call("PUT", path("/buckets/{bucket}/object/tags", bucket) + query("key", request.key), request, Void.class);
  }

  /** Versions of one object, newest first. */
  public ListObjectVersionsResult listObjectVersions(String bucket, ListObjectVersionsRequest request) throws IOException, InterruptedException {
    return call("GET", path("/buckets/{bucket}/versions", bucket) + query("key", request.key), null, ListObjectVersionsResult.class);
  }

  /** Make a version the current one, or delete it for good. */
  public void changeObjectVersion(String bucket, ChangeObjectVersionRequest request) throws IOException, InterruptedException {
    call("POST", path("/buckets/{bucket}/versions", bucket), request, Void.class);
  }

  /** Objects hidden by a delete marker. */
  public ListDeletedObjectsResult listDeletedObjects(String bucket, ListDeletedObjectsRequest request) throws IOException, InterruptedException {
    return call("GET", path("/buckets/{bucket}/deleted", bucket) + query("prefix", request.prefix, "after", request.after), null, ListDeletedObjectsResult.class);
  }

  /** Bring a deleted object back. */
  public void undeleteObject(String bucket, UndeleteObjectRequest request) throws IOException, InterruptedException {
    call("POST", path("/buckets/{bucket}/undelete", bucket), request, Void.class);
  }

  /** List one folder level. */
  public JsonNode listObjects(String bucket, ListObjectsRequest request) throws IOException, InterruptedException {
    return call("GET", path("/buckets/{bucket}/objects", bucket) + query("prefix", request.prefix, "after", request.after), null, JsonNode.class);
  }

  /** What people without an account can read. */
  public GetSharingResult getSharing(String bucket, GetSharingRequest request) throws IOException, InterruptedException {
    return call("GET", path("/buckets/{bucket}/sharing", bucket) + query("key", request.key), null, GetSharingResult.class);
  }

  /** Make an object, a folder or the bucket public or private. */
  public SetPublicResult setPublic(String bucket, SetPublicRequest request) throws IOException, InterruptedException {
    return call("PUT", path("/buckets/{bucket}/sharing/public", bucket), request, SetPublicResult.class);
  }

  /** Create a link to an object. */
  public Link createLink(String bucket, CreateLinkRequest request) throws IOException, InterruptedException {
    return call("POST", path("/buckets/{bucket}/sharing/links", bucket), request, Link.class);
  }

  /** End a link. */
  public void endLink(String bucket, EndLinkRequest request) throws IOException, InterruptedException {
    call("DELETE", path("/buckets/{bucket}/sharing/links", bucket) + query("id", request.id), null, Void.class);
  }

  /** Details of an object. */
  public JsonNode getObjectDetails(String bucket, GetObjectDetailsRequest request) throws IOException, InterruptedException {
    return call("GET", path("/buckets/{bucket}/object", bucket) + query("key", request.key), null, JsonNode.class);
  }

  /** Upload an object (the body is its content). */
  public PutObjectResult putObject(String bucket, PutObjectRequest request, HttpRequest.BodyPublisher data) throws IOException, InterruptedException {
    return upload("PUT", path("/buckets/{bucket}/object", bucket) + query("key", request.key, "overwrite", request.overwrite), data, PutObjectResult.class);
  }

  /** Download an object. */
  public InputStream getObject(String bucket, GetObjectRequest request) throws IOException, InterruptedException {
    return stream("GET", path("/buckets/{bucket}/download", bucket) + query("key", request.key, "version", request.version));
  }

  /** Delete keys or a whole prefix, up to 500 objects per call. */
  public void deleteObjects(String bucket, DeleteObjectsRequest request) throws IOException, InterruptedException {
    call("POST", path("/buckets/{bucket}/delete", bucket), request, Void.class);
  }

  /** Unfinished multipart uploads. */
  public JsonNode listUploads(String bucket) throws IOException, InterruptedException {
    return call("GET", path("/buckets/{bucket}/uploads", bucket), null, JsonNode.class);
  }

  /** Begin to upload a large object in parts. */
  public BeginUploadResult beginUpload(String bucket, BeginUploadRequest request) throws IOException, InterruptedException {
    return call("POST", path("/buckets/{bucket}/uploads", bucket), request, BeginUploadResult.class);
  }

  /** Abort a multipart upload. */
  public void abortUpload(String bucket, AbortUploadRequest request) throws IOException, InterruptedException {
    call("DELETE", path("/buckets/{bucket}/uploads", bucket) + query("key", request.key, "id", request.id), null, Void.class);
  }

  /** Upload one part (the body is its content): 5 MiB to 5 GiB, the last may be smaller. */
  public UploadPartResult uploadPart(String bucket, UploadPartRequest request, HttpRequest.BodyPublisher data) throws IOException, InterruptedException {
    return upload("PUT", path("/buckets/{bucket}/uploads/part", bucket) + query("key", request.key, "id", request.id, "part", request.part), data, UploadPartResult.class);
  }

  /** Make an object of the parts. */
  public CompleteUploadResult completeUpload(String bucket, CompleteUploadRequest request) throws IOException, InterruptedException {
    return call("POST", path("/buckets/{bucket}/uploads/complete", bucket), request, CompleteUploadResult.class);
  }

  /** List users. */
  public ListUsersResult listUsers() throws IOException, InterruptedException {
    return call("GET", "/iam/users", null, ListUsersResult.class);
  }

  /** Create a user. */
  public void createUser(CreateUserRequest request) throws IOException, InterruptedException {
    call("POST", "/iam/users", request, Void.class);
  }

  /** Details of a user. */
  public UserDetail getUser(String user) throws IOException, InterruptedException {
    return call("GET", path("/iam/users/{name}", user), null, UserDetail.class);
  }

  /** Delete a user. */
  public void deleteUser(String user) throws IOException, InterruptedException {
    call("DELETE", path("/iam/users/{name}", user), null, Void.class);
  }

  /** Enable or disable a user. */
  public void setUserStatus(String user, SetUserStatusRequest request) throws IOException, InterruptedException {
    call("POST", path("/iam/users/{name}/status", user), request, Void.class);
  }

  /** Set a user's password. */
  public void setUserPassword(String user, SetUserPasswordRequest request) throws IOException, InterruptedException {
    call("POST", path("/iam/users/{name}/password", user), request, Void.class);
  }

  /** Remove a user's second factor. */
  public void resetUserMfa(String user) throws IOException, InterruptedException {
    call("POST", path("/iam/users/{name}/mfa/reset", user), null, Void.class);
  }

  /** Attach a policy. */
  public void attachUserPolicy(String user, AttachUserPolicyRequest request) throws IOException, InterruptedException {
    call("POST", path("/iam/users/{name}/policies", user), request, Void.class);
  }

  /** Detach a policy. */
  public void detachUserPolicy(String user, String policy) throws IOException, InterruptedException {
    call("DELETE", path("/iam/users/{name}/policies/{policy}", user, policy), null, Void.class);
  }

  /** Open sessions of a user. */
  public JsonNode listUserSessions(String user) throws IOException, InterruptedException {
    return call("GET", path("/iam/users/{name}/sessions", user), null, JsonNode.class);
  }

  /** End a session. */
  public void endSession(String sessionId) throws IOException, InterruptedException {
    call("DELETE", path("/iam/sessions/{id}", sessionId), null, Void.class);
  }

  /** List a user's access keys. */
  public ListUserKeysResult listUserKeys(String user) throws IOException, InterruptedException {
    return call("GET", path("/iam/users/{name}/keys", user), null, ListUserKeysResult.class);
  }

  /** Create an access key or service account. */
  public NewAccessKey createKey(String user, CreateKeyRequest request) throws IOException, InterruptedException {
    return call("POST", path("/iam/users/{name}/keys", user), request, NewAccessKey.class);
  }

  /** Enable or disable a key. */
  public void setKeyStatus(String keyId, SetKeyStatusRequest request) throws IOException, InterruptedException {
    call("POST", path("/iam/keys/{id}/status", keyId), request, Void.class);
  }

  /** Delete a key. */
  public void deleteKey(String keyId) throws IOException, InterruptedException {
    call("DELETE", path("/iam/keys/{id}", keyId), null, Void.class);
  }

  /** List groups. */
  public ListGroupsResult listGroups() throws IOException, InterruptedException {
    return call("GET", "/iam/groups", null, ListGroupsResult.class);
  }

  /** Create a group. */
  public void createGroup(CreateGroupRequest request) throws IOException, InterruptedException {
    call("POST", "/iam/groups", request, Void.class);
  }

  /** Details of a group. */
  public Group getGroup(String group) throws IOException, InterruptedException {
    return call("GET", path("/iam/groups/{name}", group), null, Group.class);
  }

  /** Delete a group. */
  public void deleteGroup(String group) throws IOException, InterruptedException {
    call("DELETE", path("/iam/groups/{name}", group), null, Void.class);
  }

  /** Add a member. */
  public void addGroupMember(String group, AddGroupMemberRequest request) throws IOException, InterruptedException {
    call("POST", path("/iam/groups/{name}/members", group), request, Void.class);
  }

  /** Remove a member. */
  public void removeGroupMember(String group, String user) throws IOException, InterruptedException {
    call("DELETE", path("/iam/groups/{name}/members/{user}", group, user), null, Void.class);
  }

  /** Attach a policy. */
  public void attachGroupPolicy(String group, AttachGroupPolicyRequest request) throws IOException, InterruptedException {
    call("POST", path("/iam/groups/{name}/policies", group), request, Void.class);
  }

  /** Detach a policy. */
  public void detachGroupPolicy(String group, String policy) throws IOException, InterruptedException {
    call("DELETE", path("/iam/groups/{name}/policies/{policy}", group, policy), null, Void.class);
  }

  /** List policies. */
  public JsonNode listPolicies() throws IOException, InterruptedException {
    return call("GET", "/iam/policies", null, JsonNode.class);
  }

  /** Create or change a policy. */
  public void putPolicy(PutPolicyRequest request) throws IOException, InterruptedException {
    call("POST", "/iam/policies", request, Void.class);
  }

  /** A policy with its versions. */
  public JsonNode getPolicy(String policy) throws IOException, InterruptedException {
    return call("GET", path("/iam/policies/{name}", policy), null, JsonNode.class);
  }

  /** Delete a policy. */
  public void deletePolicy(String policy) throws IOException, InterruptedException {
    call("DELETE", path("/iam/policies/{name}", policy), null, Void.class);
  }

  /** Check a document without saving. */
  public CheckPolicyResult checkPolicy(CheckPolicyRequest request) throws IOException, InterruptedException {
    return call("POST", "/iam/policy-check", request, CheckPolicyResult.class);
  }

  /** Known actions, conditions and operators. */
  public JsonNode getPolicyCatalogue() throws IOException, InterruptedException {
    return call("GET", "/iam/policy-catalogue", null, JsonNode.class);
  }

  /** Would this request be allowed?. */
  public SimulateResult simulate(SimulateRequest request) throws IOException, InterruptedException {
    return call("POST", "/iam/simulate", request, SimulateResult.class);
  }

  /** List providers. */
  public JsonNode listIdentityProviders() throws IOException, InterruptedException {
    return call("GET", "/iam/identity-providers", null, JsonNode.class);
  }

  /** Add a provider. */
  public void createIdentityProvider(CreateIdentityProviderRequest request) throws IOException, InterruptedException {
    call("POST", "/iam/identity-providers", request, Void.class);
  }

  /** A provider. */
  public Provider getIdentityProvider(String provider) throws IOException, InterruptedException {
    return call("GET", path("/iam/identity-providers/{id}", provider), null, Provider.class);
  }

  /** Change a provider. */
  public void putIdentityProvider(String provider, PutIdentityProviderRequest request) throws IOException, InterruptedException {
    call("PUT", path("/iam/identity-providers/{id}", provider), request, Void.class);
  }

  /** Remove a provider. */
  public void deleteIdentityProvider(String provider) throws IOException, InterruptedException {
    call("DELETE", path("/iam/identity-providers/{id}", provider), null, Void.class);
  }

  /** Read a provider's configuration. */
  public void testIdentityProvider(TestIdentityProviderRequest request) throws IOException, InterruptedException {
    call("POST", "/iam/identity-provider-test", request, Void.class);
  }

  /** Findings for the security center. */
  public JsonNode getSecurityOverview() throws IOException, InterruptedException {
    return call("GET", "/security/overview", null, JsonNode.class);
  }

  /** Every access key. */
  public ListAllKeysResult listAllKeys() throws IOException, InterruptedException {
    return call("GET", "/security/keys", null, ListAllKeysResult.class);
  }

  /** Every open session. */
  public JsonNode listAllSessions() throws IOException, InterruptedException {
    return call("GET", "/security/sessions", null, JsonNode.class);
  }

  /** Version and disks of this node. */
  public JsonNode getSystemInfo() throws IOException, InterruptedException {
    return call("GET", "/system/info", null, JsonNode.class);
  }

  /** Nodes, disks and repairs. */
  public Cluster getCluster() throws IOException, InterruptedException {
    return call("GET", "/cluster", null, Cluster.class);
  }

  /** Declare a missing disk lost. */
  public void declareDiskLost(DeclareDiskLostRequest request) throws IOException, InterruptedException {
    call("POST", "/cluster/lost-disks", request, Void.class);
  }

  /** Remove a stopped node. */
  public void removeNode(String node) throws IOException, InterruptedException {
    call("DELETE", path("/cluster/nodes/{id}", node), null, Void.class);
  }

  /** Check all stored data now. */
  public void checkDisks() throws IOException, InterruptedException {
    call("POST", "/cluster/scrub", null, Void.class);
  }

  /** Start or stop moving data to disks and nodes that were added. */
  public void rebalance(RebalanceRequest request) throws IOException, InterruptedException {
    call("POST", "/cluster/rebalance", request, Void.class);
  }
}
