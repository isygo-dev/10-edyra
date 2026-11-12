package eu.isygoit.exception;

import eu.isygoit.annotation.MsgLocale;
import org.springframework.http.HttpStatus;

import java.util.Arrays;
import java.util.List;

/**
 * A refusal while building or submitting a timetable Plan request.
 *
 * <p>One class for every refusal, with the usual managed-exception translation: the message key is
 * {@code timetable.plan.error.<code>} (resolved by {@link #getMsgLocale()}) and the HTTP status is the one given at
 * construction (resolved by {@link #getHttpStatus()}), so {@code ControllerExceptionHandler} answers with the text of
 * the service bundle ({@code i18n/messages_*.properties}) in the caller's language. {@link #getArgs()} fills the
 * {@code {0}}, {@code {1}} placeholders of that text. The annotation value is the fallback key, used if a subclass
 * does not override anything.
 *
 * <p>The exception message stays English (logs, diagnostics). Codes are part of the API: add the translation to
 * every bundle when introducing one.
 */
@MsgLocale(httpStatus = HttpStatus.BAD_REQUEST, value = "timetable.plan.exception")
public class TimetablePlanException extends ManagedException {

    /**
     * Prefix of the bundle keys, followed by the code.
     */
    public static final String KEY_PREFIX = "timetable.plan.error.";

    /** An argument starting with this prefix is a bundle key whose text replaces the argument in the message. */
    public static final String TRANSLATED_ARG_PREFIX = "i18n:";

    private final String code;
    private final HttpStatus status;
    private final List<String> args;

    /**
     * @param status HTTP status of the answer
     * @param code   stable code, e.g. {@code requirement.noRoom}
     * @param reason English explanation for the logs
     * @param args   values of the {@code {n}} placeholders of the translated text
     */
    public TimetablePlanException(HttpStatus status, String code, String reason, Object... args) {
        super(reason);
        this.status = status;
        this.code = code;
        this.args = Arrays.stream(args == null ? new Object[0] : args).map(String::valueOf).toList();
    }

    /**
     * Stable message code.
     */
    public String getCode() {
        return code;
    }

    /**
     * Placeholder values, already rendered as text.
     */
    public List<String> getArgs() {
        return args;
    }

    @Override
    public String getMsgLocale() {
        return KEY_PREFIX + code;
    }

    @Override
    public HttpStatus getHttpStatus() {
        return status;
    }
}
