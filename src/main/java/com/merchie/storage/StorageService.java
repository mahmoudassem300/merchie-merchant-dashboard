package com.merchie.storage;

import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

/**
 * Abstraction over binary file storage (product images, media library, store logo).
 * The dev implementation writes to the local filesystem; a production implementation
 * would push to object storage / a CDN and return the public URL. Files are namespaced
 * per tenant by the implementation, using the current {@code TenantContext}.
 */
public interface StorageService {

    /**
     * Persists an uploaded file under the given logical folder.
     *
     * @return the stored file's key (for later deletion) and public URL.
     */
    StoredFile store(MultipartFile file, String folder);

    /** Best-effort deletion of a previously stored file by its key; no-op if absent. */
    void delete(String key);

    /** Reverses a public URL back to its storage key, or empty if the URL is not ours. */
    Optional<String> keyForUrl(String url);
}
