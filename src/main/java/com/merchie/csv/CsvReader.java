package com.merchie.csv;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Minimal RFC-4180 CSV reader. Parses bytes into records (honoring quotes, escaped
 * quotes, and CRLF/LF/CR line endings) and maps each data row onto the lower-cased
 * header names. Tolerant of a leading UTF-8 BOM and ragged rows.
 */
public final class CsvReader {

    private CsvReader() {
    }

    public static List<Map<String, String>> parse(byte[] content) {
        if (content == null || content.length == 0) {
            return List.of();
        }
        String text = new String(content, StandardCharsets.UTF_8);
        if (text.startsWith("﻿")) {
            text = text.substring(1);
        }
        List<List<String>> records = parseRecords(text);
        if (records.isEmpty()) {
            return List.of();
        }
        List<String> headers = new ArrayList<>();
        for (String header : records.get(0)) {
            headers.add(header.trim().toLowerCase(Locale.ROOT));
        }
        List<Map<String, String>> rows = new ArrayList<>();
        for (int r = 1; r < records.size(); r++) {
            List<String> record = records.get(r);
            if (record.size() == 1 && record.get(0).isBlank()) {
                continue;
            }
            Map<String, String> row = new LinkedHashMap<>();
            for (int c = 0; c < headers.size(); c++) {
                row.put(headers.get(c), c < record.size() ? record.get(c) : null);
            }
            rows.add(row);
        }
        return rows;
    }

    private static List<List<String>> parseRecords(String text) {
        List<List<String>> records = new ArrayList<>();
        List<String> current = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        int i = 0;
        int n = text.length();
        while (i < n) {
            char ch = text.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < n && text.charAt(i + 1) == '"') {
                        field.append('"');
                        i += 2;
                    } else {
                        inQuotes = false;
                        i++;
                    }
                } else {
                    field.append(ch);
                    i++;
                }
                continue;
            }
            switch (ch) {
                case '"' -> {
                    inQuotes = true;
                    i++;
                }
                case ',' -> {
                    current.add(field.toString());
                    field.setLength(0);
                    i++;
                }
                case '\r' -> {
                    current.add(field.toString());
                    field.setLength(0);
                    records.add(current);
                    current = new ArrayList<>();
                    i += (i + 1 < n && text.charAt(i + 1) == '\n') ? 2 : 1;
                }
                case '\n' -> {
                    current.add(field.toString());
                    field.setLength(0);
                    records.add(current);
                    current = new ArrayList<>();
                    i++;
                }
                default -> {
                    field.append(ch);
                    i++;
                }
            }
        }
        if (field.length() > 0 || !current.isEmpty()) {
            current.add(field.toString());
            records.add(current);
        }
        return records;
    }
}
