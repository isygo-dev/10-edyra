package eu.isygoit.ui.edyra.studio.views.academic.timetable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts the explanation of a refused timetable Plan request and splits it for display.
 *
 * <p>The Edyra Studio service answers with a translated, lightly structured text (see the
 * {@code timetable.plan.error.*} bundle entries):
 * <pre>
 * First line: what is wrong
 * # Title of a list of facts
 * - fact
 * #&gt; Title of the list of corrections
 * - correction
 * </pre>
 * A text without markers is a plain sentence and becomes the summary alone. Stateless and thread-safe.
 */
final class PlanErrorMessages {

    private static final int MAX_DETAIL_LENGTH = 8000;
    private static final String BODY_MARKER = "]: [";
    private static final Pattern JSON_DETAIL =
            Pattern.compile("\"(?:message|detail)\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");

    private PlanErrorMessages() {
    }

    /**
     * The full explanation from the service response or the root cause, when available. The Feign exception text
     * cuts long bodies (it ends with a byte count), so the body is read from the exception itself whenever it is a
     * Feign one. Transport details containing request URLs are never returned.
     */
    static Optional<String> detail(Throwable failure) {
        // First pass over the whole chain: the Feign exception holds the complete body. A wrapper such as
        // CompletionException repeats the (truncated) Feign message as its own, so the message of an outer cause
        // must never be parsed before the Feign exception deeper in the chain has been looked at.
        for (Throwable cause = failure; cause != null; cause = cause.getCause() == cause ? null : cause.getCause()) {
            if (cause instanceof feign.FeignException feignException) {
                String body = feignException.contentUTF8();
                if (body != null && !body.isBlank()) {
                    Optional<String> fromBody = fromBody(body);
                    if (fromBody.isPresent()) {
                        return fromBody;
                    }
                }
            }
        }
        Throwable root = null;
        for (Throwable cause = failure; cause != null; cause = cause.getCause() == cause ? null : cause.getCause()) {
            root = cause;
            String text = cause.getMessage();
            if (text == null) {
                continue;
            }
            int marker = text.lastIndexOf(BODY_MARKER);
            if (marker >= 0 && text.endsWith("]")) {
                Optional<String> fromBody = fromBody(text.substring(marker + BODY_MARKER.length(), text.length() - 1));
                if (fromBody.isPresent()) {
                    return fromBody;
                }
            }
            if (JSON_DETAIL.matcher(text).find()) {
                Optional<String> json = fromBody(text.substring(Math.max(0, text.indexOf('{'))));
                if (json.isPresent()) {
                    return json;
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

    /**
     * Splits a service message (see the class comment) into its summary and sections.
     */
    static Report report(String detail) {
        List<Section> sections = new ArrayList<>();
        StringBuilder summary = new StringBuilder();
        String title = null;
        boolean remedy = false;
        List<String> items = null;
        for (String raw : detail.split("\\R")) {
            String line = raw.strip();
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith("#")) {
                flush(sections, title, remedy, items);
                remedy = line.startsWith("#>");
                title = line.substring(remedy ? 2 : 1).strip();
                items = new ArrayList<>();
            } else if (line.startsWith("- ")) {
                if (items == null) {
                    items = new ArrayList<>();
                }
                items.add(line.substring(2).strip());
            } else if (items == null) {
                summary.append(summary.length() == 0 ? "" : " ").append(line);
            } else {
                items.add(line);
            }
        }
        flush(sections, title, remedy, items);
        return new Report(summary.toString(), List.copyOf(sections));
    }

    private static void flush(List<Section> sections, String title, boolean remedy, List<String> items) {
        if (items != null && !items.isEmpty()) {
            sections.add(new Section(title == null ? "" : title, remedy, List.copyOf(items)));
        }
    }

    private static Optional<String> fromBody(String body) {
        String trimmed = body.trim();
        if (trimmed.isEmpty() || trimmed.startsWith("<")) {
            return Optional.empty();
        }
        if (trimmed.startsWith("{")) {
            Matcher matcher = JSON_DETAIL.matcher(trimmed);
            if (!matcher.find()) {
                return Optional.empty();
            }
            String text = matcher.group(1).replace("\\n", "\n").replace("\\r", "\r")
                    .replace("\\\"", "\"").trim();
            return text.isEmpty() ? Optional.empty() : Optional.of(limit(text));
        }
        return Optional.of(limit(trimmed));
    }

    private static String limit(String detail) {
        return detail.length() <= MAX_DETAIL_LENGTH
                ? detail : detail.substring(0, MAX_DETAIL_LENGTH - 3) + "...";
    }

    /**
     * One titled list: facts found by the service, or corrections to make ({@code remedy}).
     */
    record Section(String title, boolean remedy, List<String> items) {
    }

    /**
     * What is wrong ({@code summary}, may be empty) followed by its sections.
     */
    record Report(String summary, List<Section> sections) {
    }
}
