package eu.isygoit.ui.edyra.studio.views.common;

import java.util.Optional;

/**
 * Reads the explanation a studio service gives when it refuses a request.
 *
 * <p>Coded refusals (status workflow, timetable Plan) are answered with the status code and, as body, the message
 * already translated by the service into the caller's language. Feign puts a truncated copy of that body in the
 * exception text, so the full body is read from the Feign exception itself, searching the whole cause chain (an
 * asynchronous wrapper repeats the truncated text as its own message). Stateless and thread-safe.
 */
public final class ServiceErrors {

    private ServiceErrors() {
    }

    /**
     * The plain-text body of the first Feign error found in the cause chain; empty when there is none, when the
     * body is empty, or when it is not a plain message (JSON or HTML error pages are not shown to users).
     */
    public static Optional<String> detail(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause() == cause ? null : cause.getCause()) {
            if (cause instanceof feign.FeignException feignException) {
                String body = feignException.contentUTF8();
                if (body != null) {
                    String text = body.trim();
                    if (!text.isEmpty() && !text.startsWith("{") && !text.startsWith("<")) {
                        return Optional.of(text);
                    }
                }
            }
        }
        return Optional.empty();
    }
}
