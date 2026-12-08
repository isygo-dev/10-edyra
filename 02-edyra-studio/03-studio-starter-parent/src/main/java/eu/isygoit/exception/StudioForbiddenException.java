package eu.isygoit.exception;

/**
 * The signed-in user is not a linked teacher, or the record or class is not theirs. Mapped to HTTP 403.
 */
public class StudioForbiddenException extends RuntimeException {

    public StudioForbiddenException(String message) {
        super(message);
    }
}
