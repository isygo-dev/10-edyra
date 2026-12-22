package eu.isygoit.service;

import org.springframework.util.StringUtils;

/**
 * Small input rules shared by the teacher-activity services.
 */
final class StudioTexts {

    private StudioTexts() {
    }

    /**
     * Trimmed text, or null when blank.
     */
    static String clean(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    /**
     * Trimmed text; fails when blank or longer than {@code max}.
     */
    static String required(String value, int max, String field) {
        String cleaned = clean(value);
        if (cleaned == null) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return limit(cleaned, max, field);
    }

    /**
     * Trimmed text or null; fails when longer than {@code max}.
     */
    static String optional(String value, int max, String field) {
        return limit(clean(value), max, field);
    }

    private static String limit(String value, int max, String field) {
        if (value != null && value.length() > max) {
            throw new IllegalArgumentException(field + " must not exceed " + max + " characters.");
        }
        return value;
    }

    /**
     * LIKE pattern for a case-insensitive "contains" search, or null when there is nothing to search.
     */
    static String likePattern(String search) {
        String cleaned = clean(search);
        return cleaned == null ? null
                : "%" + cleaned.toLowerCase().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }
}
