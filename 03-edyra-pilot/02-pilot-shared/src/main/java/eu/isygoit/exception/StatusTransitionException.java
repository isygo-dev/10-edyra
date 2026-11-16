package eu.isygoit.exception;

import eu.isygoit.annotation.MsgLocale;
import org.springframework.http.HttpStatus;

/**
 * A refusal of the status workflow of a student or an enrollment (transition not allowed, reason missing,
 * precondition not met, status changed outside the workflow). Message key: {@code status.transition.error.<code>}.
 */
@MsgLocale(httpStatus = HttpStatus.BAD_REQUEST, value = "status.transition.exception")
public class StatusTransitionException extends CodedManagedException {

    /**
     * Prefix of the bundle keys, followed by the code.
     */
    public static final String KEY_PREFIX = "status.transition.error.";

    /**
     * @param status HTTP status of the answer
     * @param code   stable code, e.g. {@code notAllowed}
     * @param reason English explanation for the logs
     * @param args   values of the {@code {n}} placeholders of the translated text
     */
    public StatusTransitionException(HttpStatus status, String code, String reason, Object... args) {
        super(status, code, reason, args);
    }

    /**
     * Shortcut for the usual 400 refusal.
     */
    public static StatusTransitionException refused(String code, String reason, Object... args) {
        return new StatusTransitionException(HttpStatus.BAD_REQUEST, code, reason, args);
    }

    @Override
    protected String keyPrefix() {
        return KEY_PREFIX;
    }
}
