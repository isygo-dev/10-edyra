package eu.isygoit.controller;

import eu.isygoit.com.rest.controller.constants.CtrlConstants;
import eu.isygoit.com.rest.controller.impl.ControllerUtils;
import eu.isygoit.exception.StudioForbiddenException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.NoSuchElementException;

/**
 * Shared behaviour of the teacher-activity controllers (lesson plans, diary, homework): the tenant of the request,
 * and one place that turns a failure into the right HTTP status. Each endpoint still wraps its body in try/catch and
 * ends with {@link #fail(Throwable)}, as every controller of the platform does.
 *
 * <ul>
 *   <li>invalid input or an illegal state change: 400</li>
 *   <li>not the teacher's record, or the account is not a teacher: 403 / 404</li>
 *   <li>stale version or concurrent insert: 409</li>
 *   <li>anything else: the platform's standard error response</li>
 * </ul>
 */
@Slf4j
abstract class TeacherActivityController extends ControllerUtils {

    protected static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /**
     * Tenant of the current request, or null when there is no request context.
     */
    protected String tenant() {
        return requestContextService().getCurrentContext().getSenderTenant();
    }

    protected <T> ResponseEntity<T> unauthorized() {
        return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }

    protected <T> ResponseEntity<T> fail(Throwable exception) {
        if (exception instanceof IllegalArgumentException) {
            log.warn("Rejected teacher-activity request: {}", exception.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        if (exception instanceof StudioForbiddenException) {
            log.warn("Forbidden teacher-activity request: {}", exception.getMessage());
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        if (exception instanceof NoSuchElementException) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        if (exception instanceof OptimisticLockingFailureException
                || exception instanceof DataIntegrityViolationException) {
            log.warn("Conflicting teacher-activity update: {}", exception.getMessage());
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        }
        log.error(CtrlConstants.ERROR_API_EXCEPTION, exception);
        return getBackExceptionResponse(exception);
    }
}
