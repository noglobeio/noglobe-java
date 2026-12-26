package io.noglobe.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.http.HttpRequest.BodyPublishers;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

class NoglobeTest {
  @Test
  void totpFollowsRfc6238() {
    assertEquals("287082", Noglobe.totp("GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ", Instant.ofEpochSecond(59)));
  }

  /** Needs a fresh test instance whose root user has no second factor yet. */
  @Test
  @EnabledIfEnvironmentVariable(named = "NOGLOBE_TEST_ADDRESS", matches = ".+")
  void server() throws Exception {
    String password = System.getenv("NOGLOBE_TEST_PASSWORD");
    var c = new Noglobe(System.getenv("NOGLOBE_TEST_ADDRESS"));
    assertEquals(401, assertThrows(NoglobeException.class, () -> c.login("root", "wrong password")).status());
    assertEquals("mfa_enrollment_required", c.login("root", password).status());
    var e = c.startMfaEnrollment(new StartMfaEnrollmentRequest());
    var code = Noglobe.totp(e.secret(), Instant.now());
    var done = c.finishMfaEnrollment(new FinishMfaEnrollmentRequest(e.enrollmentToken(), code));

    c.createBucket(new CreateBucketRequest("java-test").versioning(true));
    var key = "a b/ü?.txt";
    c.putObject("java-test", new PutObjectRequest(key), BodyPublishers.ofString("one"));
    var again = assertThrows(NoglobeException.class,
        () -> c.putObject("java-test", new PutObjectRequest(key), BodyPublishers.ofString("two")));
    assertEquals("ObjectExists", again.code());
    c.putObject("java-test", new PutObjectRequest(key).overwrite(true), BodyPublishers.ofString("two"));
    try (var in = c.getObject("java-test", new GetObjectRequest(key))) {
      assertEquals("two", new String(in.readAllBytes()));
    }
    var id = c.beginUpload("java-test", new BeginUploadRequest("large")).id();
    var pieces = java.util.List.of("1".repeat(5 << 20), "2".repeat(100));
    var parts = new java.util.ArrayList<CompleteUploadPart>();
    for (long n = 1; n <= pieces.size(); n++) {
      var sent = c.uploadPart("java-test", new UploadPartRequest("large", id, n), BodyPublishers.ofString(pieces.get((int) n - 1)));
      parts.add(new CompleteUploadPart(n, sent.etag()));
    }
    c.completeUpload("java-test", new CompleteUploadRequest("large", id, parts));
    try (var in = c.getObject("java-test", new GetObjectRequest("large"))) {
      assertEquals(String.join("", pieces), new String(in.readAllBytes()));
    }
    var versions = c.listObjectVersions("java-test", new ListObjectVersionsRequest(key)).versions();
    assertEquals(3L, versions.get(1).size());

    c.createUser(new CreateUserRequest("robot"));
    var k = c.createKey("root", new CreateKeyRequest().description("java"));
    assertEquals(k.secretKey(), c.s3Settings(k, "us-east-1").secretAccessKey());
    c.deleteKey(k.accessKeyId());
    c.deleteUser("robot");
    var rule = new LifecycleRule("r", true, "", null, null, 3L, null, null, null, null, null, null);
    c.putBucketLifecycle("java-test", new PutBucketLifecycleRequest(List.of(rule)));
    assertEquals(3L, c.getBucketLifecycle("java-test").rules().get(0).expireDays());
    c.createTarget(new CreateTargetRequest("hook", "webhook", "http://127.0.0.1:9/"));
    assertFalse(c.testTarget("hook").ok());
    var note = new NotificationRule("n", "hook", List.of("s3:ObjectCreated:*"), null, null, null);
    c.putBucketNotifications("java-test", new PutBucketNotificationsRequest(List.of(note)));
    var notes = c.getBucketNotifications("java-test").rules();
    assertEquals(0L, notes.get(0).queue().waiting());
    c.putBucketNotifications("java-test", new PutBucketNotificationsRequest(notes));
    c.logout();
    assertThrows(NoglobeException.class, c::listBuckets);
    c.login("root", password, new SecondFactor.RecoveryCode(done.recoveryCodes().get(0)));
  }
}
