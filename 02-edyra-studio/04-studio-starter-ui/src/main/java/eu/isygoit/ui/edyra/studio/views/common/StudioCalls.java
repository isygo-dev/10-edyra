package eu.isygoit.ui.edyra.studio.views.common;

import eu.isygoit.i18n.I18n;
import feign.FeignException;
import org.springframework.http.ResponseEntity;

/**
 * Small helpers for calling the STUDIO service from a view: unwrap a response, and turn a failure into a sentence
 * the teacher can act on (never a stack trace or a raw status).
 */
public final class StudioCalls {

    private StudioCalls() {
    }

    /**
     * The body of a successful response.
     *
     * @throws IllegalStateException when the response is missing, not successful, or empty
     */
    public static <T> T body(ResponseEntity<T> response) {
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new IllegalStateException("The service answered without data"
                    + (response == null ? "" : " (" + response.getStatusCode() + ")"));
        }
        return response.getBody();
    }

    /**
     * A message for the user, chosen from the HTTP status of the failure (searching the whole cause chain).
     */
    public static String userMessage(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause() == cause ? null : cause.getCause()) {
            if (cause instanceof FeignException feign) {
                return I18n.t(switch (feign.status()) {
                    case 400 -> "edyra.studio.error.invalid";
                    case 403 -> "edyra.studio.error.forbidden";
                    case 404 -> "edyra.studio.error.not-found";
                    case 409 -> "edyra.studio.error.conflict";
                    default -> "edyra.studio.error.unavailable";
                });
            }
        }
        return I18n.t("edyra.studio.error.unavailable");
    }
}
