package com.medisync;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Minimal CSV serialiser for read-only exports.
 *
 * <p>Cells are quoted when they contain a delimiter, quote or newline. Values
 * that a spreadsheet could interpret as a formula are prefixed with an
 * apostrophe to prevent CSV injection.
 */
public final class CsvSupport {

    private CsvSupport() {
    }

    public static String escape(String value) {
        String text = value == null ? "" : value;
        if (!text.isEmpty() && "=+-@".indexOf(text.charAt(0)) >= 0) {
            text = "'" + text;
        }
        if (text.contains(",") || text.contains("\"") || text.contains("\n") || text.contains("\r")) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }

    public static String row(Object... values) {
        return List.of(values).stream()
            .map(value -> escape(value == null ? null : String.valueOf(value)))
            .collect(Collectors.joining(","));
    }
}
