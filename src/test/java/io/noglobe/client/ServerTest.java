package io.noglobe.client;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.io.TempDir;

/** Against a server: {@code node clients/test-server.mjs -- gradle -p clients/java test}. */
@EnabledIfEnvironmentVariable(named = "NOGLOBE_ENDPOINT", matches = ".+")
class ServerTest {
  private static final String ODD = "a b/ü+?&%'()*!~.txt";

  private final String endpoint = System.getenv("NOGLOBE_ENDPOINT");
  private final String accessKey = System.getenv("NOGLOBE_ACCESS_KEY");
  private final String secretKey = System.getenv("NOGLOBE_SECRET_KEY");
  private final NoglobeClient client = client(accessKey, secretKey);
  private final NoglobeAdmin admin = admin(accessKey, secretKey);
  private final HttpClient browser = HttpClient.newHttpClient();

  private NoglobeClient client(String accessKey, String secretKey) {
    return NoglobeClient.builder().endpoint(endpoint).accessKey(accessKey).secretKey(secretKey).build();
  }

  private NoglobeAdmin admin(String accessKey, String secretKey) {
    return NoglobeAdmin.builder().endpoint(endpoint).accessKey(accessKey).secretKey(secretKey).build();
  }

  private String read(NoglobeClient c, String bucket, String key) throws Exception {
    try (var in = c.download(bucket, key)) {
      return new String(in.readAllBytes(), UTF_8);
    }
  }

  private HttpResponse<String> open(String link) throws Exception {
    return browser.send(HttpRequest.newBuilder(URI.create(link)).build(), HttpResponse.BodyHandlers.ofString());
  }

  private static void refused(int status, String code, Executable call) {
    var e = assertThrows(NoglobeException.class, call);
    assertEquals(status + " " + code, e.status() + " " + e.code());
  }

  private static void near(Instant expected, Instant actual) {
    assertTrue(Duration.between(expected, actual).abs().toSeconds() < 60, actual + " is not near " + expected);
  }

  private void emptyAndDelete(String bucket) {
    client.list(bucket).toList().parallelStream().forEach(f -> client.delete(bucket, f.key()));
    admin.deleteBucket(bucket);
  }

  @Test
  void files(@TempDir Path dir) throws Exception {
    admin.createBucket(new CreateBucketRequest("java-files"));
    var up = client.upload("java-files", ODD, "hello", new UploadOptions().metadata(Map.of("Owner", "a  b", "empty", "")));
    assertNotNull(up.etag());
    assertNull(up.expiresAt());
    assertEquals("hello", read(client, "java-files", ODD));
    var info = client.getInfo("java-files", ODD);
    assertEquals(5, info.size());
    assertEquals("text/plain; charset=utf-8", info.contentType());
    assertEquals("a  b", info.metadata().get("owner"));
    assertEquals(up.etag(), info.etag());
    assertNull(info.expiresAt());
    near(Instant.now(), info.lastModified());
    refused(412, "PreconditionFailed",
        () -> client.upload("java-files", ODD, "again", new UploadOptions().overwrite(false)));

    client.upload("java-files", "empty", new byte[0]);
    assertEquals(0, client.getInfo("java-files", "empty").size());
    assertEquals("", read(client, "java-files", "empty"));

    byte[] large = new byte[3 << 20];
    Arrays.fill(large, (byte) 7);
    var closed = new AtomicBoolean();
    var stream = new ByteArrayInputStream(large) {
      @Override
      public void close() {
        closed.set(true);
      }
    };
    client.upload("java-files", "stream", stream, large.length, new UploadOptions().contentType("a/b"));
    assertFalse(closed.get());
    assertEquals("a/b", client.getInfo("java-files", "stream").contentType());
    try (var in = client.download("java-files", "stream")) {
      assertArrayEquals(large, in.readAllBytes());
    }
    client.upload("java-files", "nothing", new ByteArrayInputStream(new byte[0]), 0);
    assertEquals(0, client.getInfo("java-files", "nothing").size());
    for (int size : new int[] {-1, 0, 1, 3, 1 << 14, 1 << 20}) {
      for (int real : new int[] {2, (1 << 14) + 1, (1 << 20) + 1}) {
        if (size != real) {
          assertThrows(IllegalArgumentException.class,
              () -> client.upload("java-files", "x", new ByteArrayInputStream(new byte[real]), size),
              size + " and " + real);
        }
      }
    }
    assertFalse(client.exists("java-files", "x"));
    assertTrue(client.exists("java-files", ODD));
    refused(404, "NoSuchKey", () -> client.download("java-files", "none"));
    var e = assertThrows(NoglobeException.class, () -> client.download("java-files", "none"));
    assertFalse(e.requestId().isEmpty());

    Files.write(dir.resolve("in.pdf"), large);
    client.uploadFile("java-files", "in.pdf", dir.resolve("in.pdf"));
    assertEquals("application/pdf", client.getInfo("java-files", "in.pdf").contentType());
    client.downloadFile("java-files", "in.pdf", dir.resolve("out.pdf"));
    assertArrayEquals(large, Files.readAllBytes(dir.resolve("out.pdf")));
    client.downloadFile("java-files", ODD, dir.resolve("out.pdf"));
    assertEquals("hello", Files.readString(dir.resolve("out.pdf")));
    refused(404, "NoSuchKey", () -> client.downloadFile("java-files", "none", dir.resolve("none")));
    assertThrows(UncheckedIOException.class, () -> client.uploadFile("java-files", "x", dir.resolve("none")));
    try (var left = Files.list(dir)) {
      assertEquals(List.of("in.pdf", "out.pdf"), left.map(p -> p.getFileName().toString()).sorted().toList());
    }

    client.delete("java-files", ODD);
    client.delete("java-files", ODD);
    assertFalse(client.exists("java-files", ODD));
    emptyAndDelete("java-files");
  }

  @Test
  void links() throws Exception {
    var ninetyDays = Duration.ofDays(90);
    admin.createBucket(new CreateBucketRequest("java-links"));
    var statement = client.upload("java-links", "statement.pdf", "%PDF-1.7".getBytes(UTF_8), new UploadOptions().expiresIn(ninetyDays));
    near(Instant.now().plus(ninetyDays), statement.expiresAt());
    assertEquals(statement.expiresAt(), client.getInfo("java-links", "statement.pdf").expiresAt());

    var mail = open(client.createLink("java-links", "statement.pdf", Duration.ofDays(60), "Çıxarış.pdf"));
    assertEquals(200, mail.statusCode());
    assertEquals("%PDF-1.7", mail.body());
    assertEquals("application/pdf", mail.headers().firstValue("content-type").orElse(""));
    var name = mail.headers().firstValue("content-disposition").orElse("");
    assertTrue(name.startsWith("attachment; filename=\"__xar__.pdf\"; filename*=UTF-8''%C3%87"), name);

    client.upload("java-links", ODD, "hello");
    assertEquals("hello", open(client.createLink("java-links", ODD, Duration.ofMinutes(1))).body());

    var put = URI.create(client.createUploadLink("java-links", "from-browser.txt", Duration.ofMinutes(1)));
    var sent = HttpRequest.newBuilder(put).PUT(HttpRequest.BodyPublishers.ofString("sent")).build();
    assertEquals(200, browser.send(sent, HttpResponse.BodyHandlers.discarding()).statusCode());
    assertEquals("sent", read(client, "java-links", "from-browser.txt"));

    var wrong = client(accessKey, "wrong");
    refused(403, "AccessDenied", () -> wrong.getInfo("java-links", ODD));
    refused(403, "AccessDenied", () -> wrong.exists("java-links", ODD));
    refused(403, "SignatureDoesNotMatch", () -> wrong.download("java-links", ODD));
    refused(403, "SignatureDoesNotMatch", () -> wrong.upload("java-links", ODD, "x"));
    assertEquals(403, open(wrong.createLink("java-links", ODD, Duration.ofMinutes(1))).statusCode());

    var form = client.createUploadForm(
        "java-links", new UploadFormOptions().keyPrefix("forms/").maxBytes(1 << 20).contentType("text/plain"));
    var boundary = "----noglobejavatest";
    var body = new StringBuilder();
    form.fields().forEach((k, v) -> body.append("--").append(boundary).append("\r\n")
        .append("Content-Disposition: form-data; name=\"").append(k).append("\"\r\n\r\n").append(v).append("\r\n"));
    body.append("--").append(boundary).append("\r\n")
        .append("Content-Disposition: form-data; name=\"file\"; filename=\"note.txt\"\r\n")
        .append("Content-Type: text/plain\r\n\r\n").append("java browser upload").append("\r\n")
        .append("--").append(boundary).append("--\r\n");
    var post = HttpRequest.newBuilder(URI.create(form.url()))
        .header("Content-Type", "multipart/form-data; boundary=" + boundary)
        .POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
    assertEquals(204, browser.send(post, HttpResponse.BodyHandlers.ofString()).statusCode());
    assertEquals("java browser upload", read(client, "java-links", "forms/note.txt"));
    emptyAndDelete("java-links");
  }

  /** One client, many threads, and more than one page. */
  @Test
  void longList() {
    admin.createBucket(new CreateBucketRequest("java-many"));
    client.upload("java-many", "other", "");
    IntStream.range(0, 1001).parallel().forEach(i -> client.upload("java-many", "many/ü+ " + i, "x"));
    var keys = client.list("java-many", "many/").map(ObjectEntry::key).toList();
    assertEquals(1001, keys.size());
    assertEquals(1001, new HashSet<>(keys).size());
    assertTrue(keys.contains("many/ü+ 1000"));
    assertEquals(1002, client.list("java-many").count());
    assertEquals(0, client.list("java-many", "none").count());
    var first = client.list("java-many", "many/").findFirst().orElseThrow();
    assertEquals(1, first.size());
    assertEquals(client.getInfo("java-many", first.key()).etag(), first.etag());
    near(Instant.now(), first.lastModified());
    refused(404, "NoSuchBucket", () -> client.list("java-none").count());
    while (admin.deleteObjects("java-many", new DeleteObjectsRequest().prefix("many/")).more()) {
      // The server deletes a part each time.
    }
    emptyAndDelete("java-many");
  }

  @Test
  void administration() throws Exception {
    admin.createBucket(new CreateBucketRequest("java-admin"));
    client.upload("java-admin", "file.txt", "sent");
    var document = """
        {"Version":"2012-10-17","Statement":[
          {"Effect":"Allow","Action":"s3:GetObject","Resource":"arn:aws:s3:::java-admin/*"}]}""";
    admin.setPolicy(new SetPolicyRequest("read-java", document));
    admin.createUser(new CreateUserRequest("robot").policies(List.of("read-java")));
    admin.createGroup(new CreateGroupRequest("team"));
    admin.addGroupMember("team", new AddGroupMemberRequest("robot"));
    assertEquals(List.of("robot"), admin.getGroup("team").members());
    assertTrue(admin.simulatePolicy(
        new SimulatePolicyRequest("robot", "s3:GetObject", "arn:aws:s3:::java-admin/x")).allowed());

    var key = admin.createAccessKey("robot", new CreateAccessKeyRequest().description("java"));
    assertFalse(key.toString().contains(key.secretKey()));
    var robot = client(key.accessKeyId(), key.secretKey());
    assertEquals("sent", read(robot, "java-admin", "file.txt"));
    refused(403, "AccessDenied", () -> robot.upload("java-admin", "x", "x"));
    refused(403, "AccessDenied", () -> admin(key.accessKeyId(), key.secretKey()).listUsers());
    admin.setAccessKeyStatus(key.accessKeyId(), new SetAccessKeyStatusRequest("inactive"));
    assertEquals(403, assertThrows(NoglobeException.class, () -> robot.download("java-admin", "file.txt")).status());
    admin.deleteAccessKey(key.accessKeyId());
    admin.removeGroupMember("team", "robot");
    admin.deleteGroup("team");
    admin.deleteUser("robot");
    admin.deletePolicy("read-java");

    admin.setBucketTags("java-admin", new SetBucketTagsRequest(Map.of("team", "media")));
    assertEquals("media", admin.getBucket("java-admin").at("/tags/team").asText());
    admin.setObjectTags("java-admin", new SetObjectTagsRequest("file.txt", Map.of("a", "b")));
    assertEquals(1, admin.listObjectVersions("java-admin", new ListObjectVersionsRequest("file.txt")).versions().size());
    assertEquals(30, admin.getCluster().scrub().days());
    assertEquals("java-admin", admin.request("GET", "/buckets/java-admin").path("name").asText());
    admin.request("PUT", "/buckets/java-admin/tags", Map.of(), Map.of("tags", Map.of("team", "press")));
    assertEquals("press", admin.getBucket("java-admin").at("/tags/team").asText());
    assertEquals(409, assertThrows(NoglobeException.class, () -> admin.deleteBucket("java-admin")).status());

    admin.createBucket(new CreateBucketRequest("java-lock").objectLock(true));
    admin.setBucketObjectLock("java-lock", new SetBucketObjectLockRequest(new SetBucketObjectLockDefault("GOVERNANCE", 1, false)));
    assertEquals(1, admin.getBucket("java-lock").at("/object_lock/default/period").asInt());
    admin.setBucketObjectLock("java-lock", new SetBucketObjectLockRequest(null));
    assertTrue(admin.getBucket("java-lock").path("object_lock").isObject());
    assertTrue(admin.getBucket("java-lock").at("/object_lock/default").isNull());
    admin.deleteBucket("java-lock");
    emptyAndDelete("java-admin");
    assertEquals(404, assertThrows(NoglobeException.class, () -> admin.getBucket("java-admin")).status());
  }
}
