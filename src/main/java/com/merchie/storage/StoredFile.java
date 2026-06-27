package com.merchie.storage;

/**
 * Metadata for a file persisted by a {@link StorageService}.
 *
 * @param key         storage key (relative path under the storage root); used for deletion
 * @param url         public URL the file is served from
 * @param filename    original uploaded filename (best-effort)
 * @param sizeBytes   size of the stored content
 * @param contentType MIME type reported by the upload
 */
public record StoredFile(String key, String url, String filename, long sizeBytes, String contentType) {
}
