package io.noglobe.client;

import java.time.Instant;

/**
 * What the server says about a stored file.
 *
 * @param etag identifies the content; with quotes, as in HTTP
 * @param versionId version, or {@code null} if the bucket keeps no versions
 * @param expiresAt when the server deletes the file, or {@code null} if it stays
 */
public record UploadResult(String etag, String versionId, Instant expiresAt) {}
