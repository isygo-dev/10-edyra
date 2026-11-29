package eu.isygoit.exception;

import eu.isygoit.annotation.MsgLocale;
import org.springframework.http.HttpStatus;

import java.util.List;

/**
 * A refusal while building or submitting a timetable Plan request. One class for every refusal: the code, status
 * and arguments are carried by {@link CodedManagedException}; the message key is
 * {@code timetable.plan.error.<code>}.
 */
@MsgLocale(httpStatus = HttpStatus.BAD_REQUEST, value = "timetable.plan.exception")
public class TimetablePlanException extends CodedManagedException {

    /**
     * Prefix of the bundle keys, followed by the code.
     */
    public static final String KEY_PREFIX = "timetable.plan.error.";

    /**
     * @param status HTTP status of the answer
     * @param code   stable code, e.g. {@code requirement.noRoom}
     * @param reason English explanation for the logs
     * @param args   values of the {@code {n}} placeholders of the translated text
     */
    public TimetablePlanException(HttpStatus status, String code, String reason, Object... args) {
        super(status, code, reason, args);
    }

    private TimetablePlanException(HttpStatus status, String code, String reason, List<String> args,
                                   List<TimetablePlanException> causes) {
        super(status, code, reason, args, causes);
    }

    /**
     * Every problem found while building the request, reported together so that the user corrects them in one go.
     * The text of {@code requirements.problems} receives the number of problems as {@code {0}}.
     */
    public static TimetablePlanException problems(List<TimetablePlanException> problems) {
        return new TimetablePlanException(HttpStatus.BAD_REQUEST, "requirements.problems",
                problems.size() + " problems prevent the timetable request from being built.",
                List.of(String.valueOf(problems.size())), problems);
    }

    @Override
    protected String keyPrefix() {
        return KEY_PREFIX;
    }
}
