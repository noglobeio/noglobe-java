package io.noglobe.client;

import java.time.Instant;
import java.util.Map;

/**
 * What is known about a file without its content.
 *
 * @param size in bytes
 * @param contentType for example {@code application/pdf}
 * @param etag identifies the content; with quotes, as in HTTP
 * @param lastModified when it was stored
 * @param versionId version, or {@code null} if the bucket keeps no versions
 * @param expiresAt when the server deletes the file, or {@code null} if it stays
 * @param metadata as given to {@link UploadOptions#metadata}, with names in lower case
 */
public record ObjectInfo(
    long size,
    String contentType,
    String etag,
    Instant lastModified,
    String versionId,
    Instant expiresAt,
    Map<String, String> metadata) {}
