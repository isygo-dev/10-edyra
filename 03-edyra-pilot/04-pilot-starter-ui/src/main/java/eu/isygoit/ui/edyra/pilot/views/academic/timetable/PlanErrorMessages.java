package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts a concise user-facing explanation from timetable service failures.
 */
final class PlanErrorMessages {

    private static final int MAX_DETAIL_LENGTH = 8000;
    private static final String BODY_MARKER = "]: [";
    private static final Pattern JSON_DETAIL =
            Pattern.compile("\"(?:message|detail)\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");

    private PlanErrorMessages() {
    }

    /**
     * A useful explanation from the service response or root cause, when available. Transport details containing
     * request URLs are intentionally excluded from the user-facing message.
     */
    static Optional<String> detail(Throwable failure) {
        Throwable root = null;
        for (Throwable cause = failure; cause != null; cause = cause.getCause() == cause ? null : cause.getCause()) {
            root = cause;
            String text = cause.getMessage();
            if (text == null) {
                continue;
            }
            int marker = text.lastIndexOf(BODY_MARKER);
            if (marker >= 0 && text.endsWith("]")) {
                String body = text.substring(marker + BODY_MARKER.length(), text.length() - 1).trim();
                if (!body.isEmpty() && !body.startsWith("{") && !body.startsWith("<")) {
                    return Optional.of(limit(body));
                }
            }
            Matcher matcher = JSON_DETAIL.matcher(text);
            if (matcher.find()) {
                String body = matcher.group(1).replace("\\n", "\n").replace("\\r", "\r")
                        .replace("\\\"", "\"").trim();
                if (!body.isEmpty()) {
                    return Optional.of(limit(body));
                }
            }
        }
        if (root == null || root.getMessage() == null) {
            return Optional.empty();
        }
        String message = root.getMessage().trim();
        if (message.isEmpty() || message.contains(" during [") || message.matches("(?is).*https?://\\S+.*")) {
            return Optional.empty();
        }
        return Optional.of(limit(message));
    }

    static List<String> items(String detail) {
        return Arrays.stream(detail.split("\\s*;\\s*|\\R+"))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .toList();
    }

    private static String limit(String detail) {
        return detail.length() <= MAX_DETAIL_LENGTH
                ? detail : detail.substring(0, MAX_DETAIL_LENGTH - 3) + "...";
    }
}
