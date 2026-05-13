package org.neonark.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lightweight JSON field extractor for vanilla Java (no external libraries).
 * Handles flat string/number fields and arrays of objects.
 */
public class JsonParser {

    /** Extract a string value: "key": "value" */
    public static String getString(String json, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*?)\"");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : null;
    }

    /** Extract a numeric value: "key": 123 */
    public static String getNumber(String json, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : null;
    }

    /** Returns true if "key": null */
    public static boolean isNull(String json, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*null");
        return p.matcher(json).find();
    }

    /**
     * Extract the raw content of an array field: "key": [ ... ]
     * Returns the content between the outer brackets.
     */
    public static String getArrayContent(String json, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*\\[");
        Matcher m = p.matcher(json);
        if (!m.find()) return null;
        int start = m.end();
        int depth = 1;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '[') depth++;
            else if (c == ']') {
                depth--;
                if (depth == 0) return json.substring(start, i);
            }
        }
        return null;
    }

    /**
     * Split a JSON array string (content between [ and ]) into individual
     * object strings by tracking brace depth.
     */
    public static List<String> splitObjects(String arrayContent) {
        List<String> items = new ArrayList<>();
        if (arrayContent == null || arrayContent.isBlank()) return items;
        int depth = 0;
        int start = -1;
        for (int i = 0; i < arrayContent.length(); i++) {
            char c = arrayContent.charAt(i);
            if (c == '{') {
                if (depth == 0) start = i;
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0 && start != -1) {
                    items.add(arrayContent.substring(start, i + 1));
                    start = -1;
                }
            }
        }
        return items;
    }

    /**
     * Parse a top-level JSON array response into individual object strings.
     * Strips the outer [ ] then delegates to splitObjects.
     */
    public static List<String> parseArray(String json) {
        String trimmed = json.trim();
        if (trimmed.startsWith("[")) trimmed = trimmed.substring(1);
        if (trimmed.endsWith("]")) trimmed = trimmed.substring(0, trimmed.length() - 1);
        return splitObjects(trimmed);
    }

    /** Extract error message from {"error": "..."} */
    public static String getError(String json) {
        String msg = getString(json, "error");
        return msg != null ? msg : json;
    }
}
