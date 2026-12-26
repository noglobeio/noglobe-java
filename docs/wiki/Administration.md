# Administration

`NoglobeAdmin` does from a program what the web console does: buckets, users, access keys, policies, the cluster. Most applications
do not need it. They store files with `NoglobeClient` and a key that can do nothing else.

- [The key it needs](#the-key-it-needs)
- Common tasks: [make a bucket](#make-a-bucket), [a key for an application](#make-a-key-for-an-application),
  [disable or replace a key](#disable-or-replace-a-key), [people and groups](#people-and-groups),
  [try a policy](#try-a-policy), [delete old files by a rule](#delete-old-files-by-a-rule), [delete many files](#delete-many-files),
  [protect files from being deleted](#protect-files-from-being-deleted)
- [All calls](#all-calls)
- [Any other call](#any-other-call)

## The key it needs

A key administers only if it has **a policy of its own** that names what it may do. A personal key never can, also not that of `root`.

Make it in the console, signed in as somebody who may do these things:

1. Open **My access keys** and press **Create access key**.
2. Choose the type **Service account**, and an end under **Expires**.
3. Put the policy into **Session policy**. This one is enough for the tasks on this page:

```json
{ "Version": "2012-10-17",
  "Statement": [{
    "Effect": "Allow",
    "Action": [
      "s3:ListAllMyBuckets", "s3:CreateBucket", "s3:ListBucket", "s3:DeleteObject",
      "s3:GetLifecycleConfiguration", "s3:PutLifecycleConfiguration", "s3:PutBucketCors",
      "iam:ListUsers", "iam:GetUser", "iam:CreateUser", "iam:AttachUserPolicy", "iam:UpdateUser",
      "iam:ListGroups", "iam:CreateGroup", "iam:AttachGroupPolicy", "iam:AddUserToGroup",
      "iam:ListAccessKeys", "iam:CreateServiceAccount", "iam:CreateAccessKey", "iam:UpdateAccessKey", "iam:DeleteServiceAccount",
      "iam:CreatePolicy", "iam:CreatePolicyVersion", "iam:SimulatePolicy"],
    "Resource": "*" }] }
```

Take out what your program does not do. The policy editor under **Policies** lists all actions.

- The key can never do more than the user it belongs to.
- It cannot change its own user, and it cannot give anybody administrative rights that it does not have.
- It works without a second factor. Store it like the password of an administrator, and never in the application that stores files.

The object is made like a `NoglobeClient`. The address is that of the console; on a single server that is the same one as for files.

```java
import io.noglobe.client.NoglobeAdmin;

NoglobeAdmin admin = NoglobeAdmin.builder()
    .endpoint("https://console.example.com")
    .accessKey(System.getenv("NOGLOBE_ADMIN_ACCESS_KEY"))
    .secretKey(System.getenv("NOGLOBE_ADMIN_SECRET_KEY"))
    .build();
```

The examples below continue this one. Their `import` lines belong at the top of your file.

**How the calls are built.** Names in the address come first. Everything else is in one request object: what the server needs is in its
constructor, the rest is set by name. A call returns a record with the answer, a `JsonNode` from Jackson where the answer has no fixed
form, or nothing. Times in the answers are seconds since 1970: `Instant.ofEpochSecond(user.createdAt())`.

## Make a bucket

```java
import io.noglobe.client.Bucket;
import io.noglobe.client.CreateBucketRequest;

admin.createBucket(new CreateBucketRequest("statements"));

for (Bucket bucket : admin.listBuckets().buckets()) {
  System.out.println(bucket.name() + ": " + bucket.objects() + " files, " + bucket.bytes() + " bytes");
}
```

If you already have a bucket with this name, you get a `NoglobeException` with the code `BucketAlreadyOwnedByYou`. A program that may run
twice can ignore just that:

```java
import io.noglobe.client.CreateBucketRequest;
import io.noglobe.client.NoglobeException;

try {
  admin.createBucket(new CreateBucketRequest("statements"));
} catch (NoglobeException e) {
  if (!e.code().equals("BucketAlreadyOwnedByYou")) throw e;
}
```

The request also has `versioning(true)`, which keeps the older versions of replaced and deleted files, `encryption(true)` and
`objectLock(true)`. The [documentation of the server](https://noglobe.io/docs/buckets-and-objects.html) explains them.

## Make a key for an application

This is what **Connect an application** in the console does. The key belongs to a user, and may do what the policies of the user **and** its
own policy allow. So make a user without a password for your applications, and give each application a key with a narrow policy:

```java
import io.noglobe.client.CreateAccessKeyRequest;
import io.noglobe.client.CreateUserRequest;
import io.noglobe.client.NewAccessKey;
import java.util.List;

admin.createUser(new CreateUserRequest("applications").policies(List.of("ReadWrite")));

String onlyStatements = """
    { "Version": "2012-10-17",
      "Statement": [{ "Effect": "Allow",
        "Action": ["s3:PutObject", "s3:GetObject"],
        "Resource": "arn:aws:s3:::statements/*" }] }
    """;
NewAccessKey key = admin.createAccessKey("applications", new CreateAccessKeyRequest()
    .description("statement mailer")
    .policy(onlyStatements)
    .expiresInDays(365L));

System.out.println(key.accessKeyId());
// key.secretKey() is shown only now. Put it where your application gets its secrets from.
```

Without `policy`, the key may do everything with files that its user may do. A user can have two such keys.

`ReadWrite` is a policy that every server has: everything with files, and no administration. When the key expires, the links that it made
end too.

## Disable or replace a key

```java
import io.noglobe.client.AccessKey;
import io.noglobe.client.SetAccessKeyStatusRequest;

for (AccessKey each : admin.listUserAccessKeys("applications").accessKeys()) {
  System.out.println(each.accessKeyId() + " " + each.description() + " " + each.status());
}

admin.setAccessKeyStatus(key.accessKeyId(), new SetAccessKeyStatusRequest("inactive")); // or "active"
admin.deleteAccessKey(key.accessKeyId());
```

Disabling and deleting both work at once, also for all links that the key made. To replace a key without a gap, make the new one, give it to the
application, wait until the links of the old one have ended, and only then delete the old one.

## People and groups

```java
import io.noglobe.client.AddGroupMemberRequest;
import io.noglobe.client.AttachGroupPolicyRequest;
import io.noglobe.client.CreateGroupRequest;
import io.noglobe.client.CreateUserRequest;
import io.noglobe.client.SetUserStatusRequest;

admin.createGroup(new CreateGroupRequest("support"));
admin.attachGroupPolicy("support", new AttachGroupPolicyRequest("ReadOnly"));

admin.createUser(new CreateUserRequest("anna").password("a long first password"));
admin.addGroupMember("support", new AddGroupMemberRequest("anna"));

System.out.println(admin.getUser("anna").groups()); // [support]
admin.setUserStatus("anna", new SetUserStatusRequest("disabled")); // or "active"
```

A password has at least 12 characters. A user without one can own keys, but cannot sign in to the console.

## Try a policy

```java
import io.noglobe.client.SetPolicyRequest;
import io.noglobe.client.SimulatePolicyRequest;

admin.setPolicy(new SetPolicyRequest("read-statements", """
    { "Version": "2012-10-17",
      "Statement": [{ "Effect": "Allow", "Action": "s3:GetObject", "Resource": "arn:aws:s3:::statements/*" }] }
    """));

boolean allowed = admin.simulatePolicy(new SimulatePolicyRequest(
    "applications", "s3:DeleteBucket", "arn:aws:s3:::statements")).allowed();
System.out.println(allowed); // true: ReadWrite allows everything with buckets and files
```

`setPolicy` makes a policy or replaces it. A mistake in the document is refused with the code `MalformedPolicy` and a message that says where it is.
How policies are written is in the [documentation of the server](https://noglobe.io/docs/users-and-policies.html).

## Delete old files by a rule

The server can delete everything under a prefix some days after it was stored:

```java
import io.noglobe.client.LifecycleRule;
import io.noglobe.client.SetBucketLifecycleRequest;
import java.util.List;

admin.setBucketLifecycle("statements", new SetBucketLifecycleRequest(List.of(new LifecycleRule(
    "forgotten-uploads", // a name for the rule
    true,                // switched on
    "incoming/",         // for keys that begin like this
    null, null,          // larger than, smaller than
    7L,                  // delete after so many days
    null, null,          // or on a date; remove what is left of deleted files
    null, null,          // older versions: after so many days, except so many
    1L,                  // unfinished uploads: after so many days
    null))));            // only files with these tags

System.out.println(admin.getBucketLifecycle("statements").rules().size()); // 1
```

The call replaces all rules of the bucket. To add one, read them first and send them all; an empty list removes them. For a single file, an
[end of its own](Files.md#a-file-that-ends-by-itself) is simpler.

## Delete many files

```java
import io.noglobe.client.DeleteObjectsRequest;
import io.noglobe.client.DeleteObjectsResult;

DeleteObjectsResult result;
do {
  result = admin.deleteObjects("statements", new DeleteObjectsRequest().prefix("2025/"));
} while (result.more());
```

Each call deletes a part, and `more()` says whether there is anything left. Instead of the prefix, which ends with `/`, you can give up to 1000 keys
with `keys(List.of(…))`.

## Protect files from being deleted

*Object lock* keeps every version of a file for some time. Nobody can delete it before, which some laws ask for. A bucket with object lock keeps versions too.

```java
import io.noglobe.client.CreateBucketRequest;
import io.noglobe.client.SetBucketObjectLockDefault;
import io.noglobe.client.SetBucketObjectLockRequest;

admin.createBucket(new CreateBucketRequest("archive").objectLock(true));

// Every new file is kept for 30 days (true instead of false: 30 years):
admin.setBucketObjectLock("archive", new SetBucketObjectLockRequest(
    new SetBucketObjectLockDefault("GOVERNANCE", 30, false)));

// No default for new files any more. Files that are there stay locked:
admin.setBucketObjectLock("archive", new SetBucketObjectLockRequest(null));
```

`GOVERNANCE` lets somebody with a special right delete earlier, `COMPLIANCE` nobody at all. Read the
[documentation of the server](https://noglobe.io/docs/buckets-and-objects.html) before you use it: object lock cannot be switched off again. For this example the key also needs
the action `s3:PutBucketObjectLockConfiguration`.

## All calls

The names begin with what they do: `list`, `get`, `create`, `update` and `delete`. `set` replaces a setting as a whole, `add` and `remove` are for members,
`attach` and `detach` for policies.

In the column *Request*, what is in the parentheses is needed, and what comes after "and" may be set. A request goes into the call as its
last argument.

### Buckets

| Call | Does | Request | Gives |
|---|---|---|---|
| `listBuckets()` | List buckets |  | `ListBucketsResult` |
| `createBucket(request)` | Create a bucket | `new CreateBucketRequest(name)` and `versioning`, `objectLock`, `encryption` |  |
| `getBucket(bucket)` | Details of a bucket |  | `JsonNode` |
| `deleteBucket(bucket)` | Delete an empty bucket |  |  |
| `getBucketPolicy(bucket)` | Read the bucket policy |  | `GetBucketPolicyResult` |
| `setBucketPolicy(bucket, request)` | Replace the bucket policy | `new SetBucketPolicyRequest(document)` |  |
| `deleteBucketPolicy(bucket)` | Remove the bucket policy |  |  |
| `setBucketVersioning(bucket, request)` | Turn versioning on or suspend it | `new SetBucketVersioningRequest(enabled)` |  |
| `setBucketEncryption(bucket, request)` | Encrypt new objects on disk | `new SetBucketEncryptionRequest(enabled)` |  |
| `setBucketObjectLock(bucket, request)` | Turn object lock on, or change the default retention | `new SetBucketObjectLockRequest(defaultValue)` |  |
| `getBucketLifecycle(bucket)` | Read the lifecycle rules |  | `GetBucketLifecycleResult` |
| `setBucketLifecycle(bucket, request)` | Replace the lifecycle rules; an empty list removes them | `new SetBucketLifecycleRequest(rules)` |  |
| `setBucketTags(bucket, request)` | Replace the tags of a bucket | `new SetBucketTagsRequest(tags)` |  |
| `setBucketCors(bucket, request)` | Replace the rules for web pages of other origins; an empty list removes them | `new SetBucketCorsRequest(rules)` |  |

### Files in a bucket

| Call | Does | Request | Gives |
|---|---|---|---|
| `setObjectTags(bucket, request)` | Replace the tags of an object | `new SetObjectTagsRequest(key, tags)` |  |
| `listObjectVersions(bucket, request)` | Versions of one object, newest first | `new ListObjectVersionsRequest(key)` | `ListObjectVersionsResult` |
| `changeObjectVersion(bucket, request)` | Make a version the current one, or delete it for good | `new ChangeObjectVersionRequest(key, id, action)` |  |
| `listDeletedObjects(bucket, request)` | Objects hidden by a delete marker | `new ListDeletedObjectsRequest()` and `prefix`, `after` | `ListDeletedObjectsResult` |
| `restoreDeletedObject(bucket, request)` | Bring a deleted object back | `new RestoreDeletedObjectRequest(key, id)` |  |
| `deleteObjects(bucket, request)` | Delete up to 1000 keys, or a folder: repeat it while more is true | `new DeleteObjectsRequest()` and `keys`, `prefix` | `DeleteObjectsResult` |
| `listUnfinishedUploads(bucket)` | Unfinished multipart uploads |  | `JsonNode` |
| `abortUpload(bucket, request)` | Abort a multipart upload | `new AbortUploadRequest(key, id)` |  |

### Sharing

| Call | Does | Request | Gives |
|---|---|---|---|
| `getSharing(bucket, request)` | What people without an account can read | `new GetSharingRequest()` and `key` | `GetSharingResult` |
| `setPublicAccess(bucket, request)` | Make an object, a folder or the bucket public or private | `new SetPublicAccessRequest(path, publicValue)` | `SetPublicAccessResult` |
| `createShareLink(bucket, request)` | Create a link to an object | `new CreateShareLinkRequest(key, seconds, download)` | `Link` |
| `deleteShareLink(bucket, request)` | End a link | `new DeleteShareLinkRequest(id)` |  |

### Notifications, replication, targets

| Call | Does | Request | Gives |
|---|---|---|---|
| `getBucketNotifications(bucket)` | Read the notification rules and what waits to be sent |  | `GetBucketNotificationsResult` |
| `setBucketNotifications(bucket, request)` | Replace the notification rules; the field queue is ignored | `new SetBucketNotificationsRequest(rules)` |  |
| `getBucketReplication(bucket)` | Read the replication rules and what waits to be sent |  | `GetBucketReplicationResult` |
| `setBucketReplication(bucket, request)` | Replace the replication rules; the field queue is ignored | `new SetBucketReplicationRequest(rules)` |  |
| `syncBucketReplication(bucket, request)` | Copy all objects again that the other side does not have | `new SyncBucketReplicationRequest(id)` |  |
| `listTargets()` | List web hooks and S3 servers |  | `ListTargetsResult` |
| `createTarget(request)` | Add a web hook or an S3 server | `new CreateTargetRequest(name, kind, url)` and `region`, `accessKey`, `secret`, `ca` |  |
| `updateTarget(target, request)` | Change a target | `new UpdateTargetRequest(kind, url)` and `region`, `accessKey`, `secret`, `ca` |  |
| `deleteTarget(target)` | Remove a target that no bucket uses |  |  |
| `testTarget(target)` | Try to reach a target with its credentials |  | `TestTargetResult` |

### Users

| Call | Does | Request | Gives |
|---|---|---|---|
| `listUsers()` | List users |  | `ListUsersResult` |
| `createUser(request)` | Create a user | `new CreateUserRequest(name)` and `password`, `policies`, `groups` |  |
| `getUser(user)` | Details of a user |  | `UserDetail` |
| `deleteUser(user)` | Delete a user |  |  |
| `setUserStatus(user, request)` | Enable or disable a user | `new SetUserStatusRequest(status)` |  |
| `setUserPassword(user, request)` | Set a user's password | `new SetUserPasswordRequest(password)` |  |
| `resetUserMfa(user)` | Remove a user's second factor |  |  |
| `attachUserPolicy(user, request)` | Attach a policy | `new AttachUserPolicyRequest(policy)` |  |
| `detachUserPolicy(user, policy)` | Detach a policy |  |  |

### Access keys and sessions

| Call | Does | Request | Gives |
|---|---|---|---|
| `listUserSessions(user)` | Open sessions of a user |  | `JsonNode` |
| `deleteSession(sessionId)` | End a session |  |  |
| `listUserAccessKeys(user)` | List a user's access keys |  | `ListUserAccessKeysResult` |
| `createAccessKey(user, request)` | Create an access key or service account | `new CreateAccessKeyRequest()` and `description`, `expiresInDays`, `policy` | `NewAccessKey` |
| `setAccessKeyStatus(keyId, request)` | Enable or disable a key | `new SetAccessKeyStatusRequest(status)` |  |
| `deleteAccessKey(keyId)` | Delete a key |  |  |
| `listAccessKeys()` | Every access key |  | `ListAccessKeysResult` |
| `listSessions()` | Every open session |  | `JsonNode` |

### Groups

| Call | Does | Request | Gives |
|---|---|---|---|
| `listGroups()` | List groups |  | `ListGroupsResult` |
| `createGroup(request)` | Create a group | `new CreateGroupRequest(name)` |  |
| `getGroup(group)` | Details of a group |  | `Group` |
| `deleteGroup(group)` | Delete a group |  |  |
| `addGroupMember(group, request)` | Add a member | `new AddGroupMemberRequest(user)` |  |
| `removeGroupMember(group, user)` | Remove a member |  |  |
| `attachGroupPolicy(group, request)` | Attach a policy | `new AttachGroupPolicyRequest(policy)` |  |
| `detachGroupPolicy(group, policy)` | Detach a policy |  |  |

### Policies

| Call | Does | Request | Gives |
|---|---|---|---|
| `listPolicies()` | List policies |  | `JsonNode` |
| `setPolicy(request)` | Create or change a policy | `new SetPolicyRequest(name, document)` |  |
| `getPolicy(policy)` | A policy with its versions |  | `JsonNode` |
| `deletePolicy(policy)` | Delete a policy |  |  |
| `validatePolicy(request)` | Check a document without saving | `new ValidatePolicyRequest(document)` | `ValidatePolicyResult` |
| `getPolicyCatalogue()` | Known actions, conditions and operators |  | `JsonNode` |
| `simulatePolicy(request)` | Would this request be allowed? | `new SimulatePolicyRequest(user, action, resource)` and `context` | `SimulatePolicyResult` |

### Single sign-on

| Call | Does | Request | Gives |
|---|---|---|---|
| `listIdentityProviders()` | List providers |  | `JsonNode` |
| `createIdentityProvider(request)` | Add a provider | `new CreateIdentityProviderRequest(displayName, enabled, issuer, clientId, scopes, usernameClaim, createUsers)` and `id`, `clientSecret`, `groupsClaim`, `groupMappings`, `defaultGroups`, `removeClientSecret` |  |
| `getIdentityProvider(provider)` | A provider |  | `Provider` |
| `updateIdentityProvider(provider, request)` | Change a provider | `new UpdateIdentityProviderRequest(displayName, enabled, issuer, clientId, scopes, usernameClaim, createUsers)` and `id`, `clientSecret`, `groupsClaim`, `groupMappings`, `defaultGroups`, `removeClientSecret` |  |
| `deleteIdentityProvider(provider)` | Remove a provider |  |  |
| `testIdentityProvider(request)` | Read a provider's configuration | `new TestIdentityProviderRequest(issuer)` |  |

### Server and cluster

| Call | Does | Request | Gives |
|---|---|---|---|
| `getSecurityOverview()` | Findings for the security center |  | `JsonNode` |
| `getSystemInfo()` | Version and disks of this node |  | `JsonNode` |
| `getCluster()` | Nodes, disks and repairs |  | `Cluster` |
| `declareDiskLost(request)` | Declare a missing disk lost | `new DeclareDiskLostRequest(diskId)` |  |
| `removeNode(node)` | Remove a stopped node |  |  |
| `startDiskCheck()` | Check all stored data now |  |  |
| `setRebalancing(request)` | Start or stop moving data to disks and nodes that were added | `new SetRebalancingRequest(running)` |  |

Values with a fixed set: the status of a user is `active` or `disabled`, of a key `active` or `inactive`. The action of `changeObjectVersion` is
`restore` or `delete`. The kind of a target is `webhook` or `s3`. The path of `setPublicAccess` is a key, a folder with `/` at the end, or an
empty text for the whole bucket.

The [description of the management API](https://noglobe.io/docs/api-reference.html) has every field.

## Any other call

`request` sends anything to the management API, for example a call that is newer than the library. It returns the answer as a `JsonNode`, or `null` if the
answer is empty.

```java
import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;

JsonNode answer = admin.request("GET", "/buckets");
System.out.println(answer.path("buckets").size());

admin.request("POST", "/buckets", Map.of(), Map.of("name", "from-request"));
```

The arguments are the method, the path after `/_noglobe/v1`, what comes after the question mark, and the body: anything that Jackson can write, or `null`.
Special characters in the path have to be written as `%XX`.
