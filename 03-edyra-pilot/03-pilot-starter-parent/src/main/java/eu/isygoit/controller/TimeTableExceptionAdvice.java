package eu.isygoit.controller;

import eu.isygoit.exception.TimetablePlanException;
import eu.isygoit.exception.handler.PilotExceptionHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Answers a {@link TimetablePlanException} raised by {@link TimeTableController} like the rest of the API answers a
 * managed exception: the status carried by the exception and, as body, its text translated into the caller's
 * language by the pilot exception handler.
 *
 * <p>The controller methods of the Plan generation are plain (no {@code try/catch} around the service), so without
 * this advice Spring Boot would turn the exception into its default error body, which has no message at all.
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = TimeTableController.class)
public class TimeTableExceptionAdvice {

    @Autowired
    private PilotExceptionHandler exceptionHandler;

    @ExceptionHandler(TimetablePlanException.class)
    public ResponseEntity<String> handle(TimetablePlanException exception) {
        return ResponseEntity.status(exception.getHttpStatus()).body(exceptionHandler.handleError(exception));
    }
}
