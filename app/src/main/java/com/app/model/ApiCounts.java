package com.app.model;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/**
 * Count fields may be a JSON number (FORMAT_PROFILE_COUNTS false)
 * or a formatted string such as "1.2K" (FORMAT_PROFILE_COUNTS true).
 */
public final class ApiCounts {

    private ApiCounts() {
    }

    public static String text(String raw) {
        if (raw == null) return "0";
        String value = raw.trim();
        return value.isEmpty() ? "0" : value;
    }

    public static String text(JsonElement element) {
        if (element == null || element.isJsonNull() || !element.isJsonPrimitive()) return "0";
        try {
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            if (primitive.isNumber()) {
                String raw = primitive.getAsString();
                if (raw.indexOf('.') >= 0 || raw.indexOf('e') >= 0 || raw.indexOf('E') >= 0) {
                    return raw;
                }
                return String.valueOf(primitive.getAsLong());
            }
            if (primitive.isString()) {
                return text(primitive.getAsString());
            }
        } catch (Exception ignored) {
        }
        return "0";
    }

    /** Plain integer only. Formatted values such as "1.2K" return null. */
    public static Integer numberOrNull(String raw) {
        if (raw == null) return null;
        String value = raw.trim().replace(",", "");
        if (value.isEmpty()) return null;
        int sign = 0;
        if (value.charAt(0) == '-' || value.charAt(0) == '+') sign = 1;
        for (int i = sign; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) return null;
        }
        try {
            long parsed = Long.parseLong(value);
            if (parsed > Integer.MAX_VALUE || parsed < Integer.MIN_VALUE) return null;
            return (int) parsed;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    public static int number(String raw) {
        Integer parsed = numberOrNull(raw);
        return parsed == null ? 0 : parsed;
    }

    public static boolean isPlainNumber(String raw) {
        return numberOrNull(raw) != null;
    }
}
