package io.noglobe.client;

import java.util.Map;

/**
 * A signed browser upload form; see {@link NoglobeClient#createUploadForm}.
 *
 * @param url the form action, for a {@code <form method=post enctype=multipart/form-data>}
 * @param fields the hidden inputs; render {@code <input type=file name=file>} after them
 */
public record UploadForm(String url, Map<String, String> fields) {}
