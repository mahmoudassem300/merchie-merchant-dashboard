package com.merchie.csv;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/**
 * Helpers for returning CSV downloads from the generated {@code ResponseEntity<Resource>}
 * export endpoints.
 */
public final class CsvSupport {

    private static final MediaType TEXT_CSV = MediaType.parseMediaType("text/csv");

    private CsvSupport() {
    }

    public static ResponseEntity<Resource> download(byte[] content, String filename) {
        ByteArrayResource resource = new ByteArrayResource(content);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(TEXT_CSV)
                .contentLength(content.length)
                .body(resource);
    }
}
