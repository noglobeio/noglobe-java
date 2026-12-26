package io.noglobe.client;

import java.time.Instant;

/**
 * One file in a list.
 *
 * @param key name in the bucket
 * @param size in bytes
 * @param etag identifies the content; with quotes, as in HTTP
 * @param lastModified when it was stored
 */
public record ObjectEntry(String key, long size, String etag, Instant lastModified) {}
