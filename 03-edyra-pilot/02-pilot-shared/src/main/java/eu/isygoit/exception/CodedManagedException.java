package eu.isygoit.exception;

import org.springframework.http.HttpStatus;

import java.util.Arrays;
import java.util.List;

/**
 * A managed exception that carries its own message code, HTTP status and message arguments, so that one class can
 * stand for a family of refusals instead of one class per message.
 *
 * <p>The message key is {@link #keyPrefix()} + {@code code}, resolved by {@link #getMsgLocale()}; the exception
 * handler of the service translates it from its bundle ({@code i18n/messages_*.properties}) in the caller's
 * language and fills the {@code {n}} placeholders with {@link #getArgs()}. An argument written
 * {@link #TRANSLATED_ARG_PREFIX}{@code <key>} is a bundle key whose text replaces the argument (an enum constant,
 * a blocker name...). The exception message itself stays English, for logs.
 *
 * <p>Subclasses only provide the key prefix and the {@code @MsgLocale} fallback annotation required by the
 * managed-exception scanner. Codes are part of the API: add the translation to every bundle when introducing one.
 */
public abstract class CodedManagedException extends ManagedException {

    /**
     * An argument starting with this prefix is a bundle key whose text replaces the argument in the message.
     */
    public static final String TRANSLATED_ARG_PREFIX = "i18n:";

    private final String code;
    private final HttpStatus status;
    private final List<String> args;
    private final List<CodedManagedException> causes;

    protected CodedManagedException(HttpStatus status, String code, String reason, Object... args) {
        super(reason);
        this.status = status;
        this.code = code;
        this.args = Arrays.stream(args == null ? new Object[0] : args).map(String::valueOf).toList();
        this.causes = List.of();
    }

    /**
     * A refusal that groups several others (every problem found in one pass, not only the first one).
     *
     * @param args   placeholder values of the grouping message
     * @param causes the individual refusals; the handler lists their summaries and merges their corrections
     */
    protected CodedManagedException(HttpStatus status, String code, String reason, List<String> args,
                                    List<? extends CodedManagedException> causes) {
        super(reason);
        this.status = status;
        this.code = code;
        this.args = List.copyOf(args);
        this.causes = List.copyOf(causes);
    }

    /**
     * The individual refusals grouped by this one (empty for an ordinary refusal).
     */
    public List<CodedManagedException> getCauses() {
        return causes;
    }

    /**
     * Bundle key prefix of the messages of this family, e.g. {@code "timetable.plan.error."}.
     */
    protected abstract String keyPrefix();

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
        return keyPrefix() + code;
    }

    @Override
    public HttpStatus getHttpStatus() {
        return status;
    }
}
