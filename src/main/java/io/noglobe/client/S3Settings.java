package io.noglobe.client;

/**
 * What an S3 SDK needs to know. Addressing must be by path.
 *
 * @param endpoint address of the server
 * @param region region
 * @param accessKeyId access key
 * @param secretAccessKey secret key
 */
public record S3Settings(String endpoint, String region, String accessKeyId, String secretAccessKey) {}
