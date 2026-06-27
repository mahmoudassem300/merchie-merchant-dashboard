package com.merchie.storage;

import com.merchie.common.error.BusinessException;
import com.merchie.multitenancy.TenantContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Local-filesystem {@link StorageService} for development. Writes under
 * {@code storage.local.base-dir} as {@code <tenant>/<folder>/<uuid>.<ext>} and
 * serves the files via {@code StorageWebConfig}'s static resource handler at
 * {@code storage.public-base-url}. Swap for an object-storage/CDN implementation in
 * production (this bean would then be replaced).
 */
@Service
public class LocalStorageService implements StorageService {

    private final Path baseDir;
    private final String publicBaseUrl;

    public LocalStorageService(
            @Value("${storage.local.base-dir:uploads}") String baseDir,
            @Value("${storage.public-base-url:http://localhost:8080/uploads}") String publicBaseUrl) {
        this.baseDir = Paths.get(baseDir).toAbsolutePath().normalize();
        this.publicBaseUrl = publicBaseUrl.endsWith("/")
                ? publicBaseUrl.substring(0, publicBaseUrl.length() - 1)
                : publicBaseUrl;
    }

    @Override
    public StoredFile store(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw BusinessException.unprocessable("EMPTY_FILE", "No file was provided");
        }
        String tenant = sanitizeSegment(TenantContext.getTenant(), "shared");
        String safeFolder = sanitizeSegment(folder, "general");
        String original = originalName(file.getOriginalFilename());
        String extension = extensionOf(original);
        String storedName = UUID.randomUUID() + (extension.isEmpty() ? "" : "." + extension);
        String key = tenant + "/" + safeFolder + "/" + storedName;

        Path target = baseDir.resolve(key).normalize();
        if (!target.startsWith(baseDir)) {
            throw BusinessException.unprocessable("INVALID_PATH", "Resolved storage path escapes the storage root");
        }
        try {
            Files.createDirectories(target.getParent());
            try (var in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to store uploaded file", e);
        }
        return new StoredFile(key, publicBaseUrl + "/" + key,
                original != null ? original : storedName, file.getSize(), file.getContentType());
    }

    @Override
    public void delete(String key) {
        if (key == null || key.isBlank()) {
            return;
        }
        Path target = baseDir.resolve(key).normalize();
        if (!target.startsWith(baseDir)) {
            return;
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException ignored) {
            // Best-effort: a missing/locked file must not fail the request.
        }
    }

    @Override
    public Optional<String> keyForUrl(String url) {
        if (url == null) {
            return Optional.empty();
        }
        String prefix = publicBaseUrl + "/";
        return url.startsWith(prefix) ? Optional.of(url.substring(prefix.length())) : Optional.empty();
    }

    // ---- helpers -------------------------------------------------------------

    private static String originalName(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        String cleaned = name.replace('\\', '/');
        int slash = cleaned.lastIndexOf('/');
        return slash >= 0 ? cleaned.substring(slash + 1) : cleaned;
    }

    private static String extensionOf(String name) {
        if (name == null) {
            return "";
        }
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) {
            return "";
        }
        String ext = name.substring(dot + 1).toLowerCase(Locale.ROOT);
        return ext.replaceAll("[^a-z0-9]", "");
    }

    private static String sanitizeSegment(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        String sanitized = value.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "_");
        return sanitized.isBlank() ? fallback : sanitized;
    }
}
