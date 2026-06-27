package com.merchie.csv;

import java.nio.charset.StandardCharsets;

/**
 * Minimal RFC-4180 CSV writer. Accumulates rows and renders UTF-8 bytes; fields are
 * quoted only when they contain a comma, quote, or newline. Not thread-safe — use
 * one instance per export.
 */
public final class CsvWriter {

    private final StringBuilder sb = new StringBuilder();

    public CsvWriter row(Object... cells) {
        for (int i = 0; i < cells.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escape(cells[i]));
        }
        sb.append("\r\n");
        return this;
    }

    public byte[] toBytes() {
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static String escape(Object cell) {
        if (cell == null) {
            return "";
        }
        String value = String.valueOf(cell);
        if (value.indexOf(',') >= 0 || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0) {
            return '"' + value.replace("\"", "\"\"") + '"';
        }
        return value;
    }
}
