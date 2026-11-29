package eu.isygoit.controller;

import eu.isygoit.exception.CodedManagedException;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Answers a {@link CodedManagedException} (timetable Plan refusal, status workflow refusal) raised by the
 * timetable, enrollment or student controllers like the rest of the API answers a
 * managed exception: the status carried by the exception and, as body, its text translated into the caller's
 * language by the studio exception handler.
 *
 * <p>The controller methods of the Plan generation are plain (no {@code try/catch} around the service), so without
 * this advice Spring Boot would turn the exception into its default error body, which has no message at all.
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = {TimeTableController.class, EnrollmentController.class, StudentController.class})
public class TimeTableExceptionAdvice {

    @Autowired
    private StudioExceptionHandler exceptionHandler;

    @ExceptionHandler(CodedManagedException.class)
    public ResponseEntity<String> handle(CodedManagedException exception) {
        return ResponseEntity.status(exception.getHttpStatus()).body(exceptionHandler.handleError(exception));
    }
}
