package eu.isygoit.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Returns the reason of a {@link ResponseStatusException} raised while building or submitting a timetable Plan
 * request (e.g. "No available room matches teaching requirement X").
 *
 * <p>Spring Boot's default error body omits the message ({@code server.error.include-message=never}), so the UI
 * could only show a generic failure. The reasons are written for the user and contain no internal detail, so only
 * this controller exposes them. Status code and body shape ({@code timestamp, status, error, message, path}) stay
 * those of the default error response.
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = TimeTableController.class)
public class TimeTableExceptionAdvice {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handle(ResponseStatusException exception, HttpServletRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", exception.getStatusCode().value());
        body.put("error", exception.getStatusCode().toString());
        body.put("message", exception.getReason() == null ? "" : exception.getReason());
        body.put("path", request.getRequestURI());
        return ResponseEntity.status(exception.getStatusCode()).body(body);
    }
}
