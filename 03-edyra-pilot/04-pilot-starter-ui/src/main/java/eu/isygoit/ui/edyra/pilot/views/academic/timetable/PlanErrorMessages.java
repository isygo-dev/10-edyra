package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import java.util.Optional;

/**
 * Reads the explanation the Edyra Pilot service gives when it refuses a timetable Plan request.
 *
 * <p>The service answers a {@code TimetablePlanException} like any managed exception: the status code and, as body,
 * the message translated into the caller's language from its own bundle ({@code timetable.plan.error.<code>}).
 * Feign embeds that body at the end of the exception text ({@code ...: [<body>]}); this class extracts it. Nothing is
 * translated here, so the language always follows the service. Stateless and thread-safe.
 */
final class PlanErrorMessages {

    private static final String BODY_MARKER = "]: [";

    private PlanErrorMessages() {
    }

    /**
     * The service's message found anywhere in the cause chain, or empty when the failure carries none (network error,
     * server error with a JSON body, ...): the caller then shows its own generic message.
     */
    static Optional<String> translate(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause() == cause ? null : cause.getCause()) {
            String text = cause.getMessage();
            if (text == null) {
                continue;
            }
            int marker = text.lastIndexOf(BODY_MARKER);
            if (marker < 0 || !text.endsWith("]")) {
                continue;
            }
            String body = text.substring(marker + BODY_MARKER.length(), text.length() - 1).trim();
            if (!body.isEmpty() && !body.startsWith("{") && !body.startsWith("<")) {
                return Optional.of(body);
            }
        }
        return Optional.empty();
    }
}
