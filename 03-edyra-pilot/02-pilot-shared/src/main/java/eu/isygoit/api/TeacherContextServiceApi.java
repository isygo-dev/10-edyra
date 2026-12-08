package eu.isygoit.api;

import eu.isygoit.dto.data.TeacherContextDto;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Teacher context of the signed-in user. The identity comes from the request context (token), never from a
 * parameter.
 */
public interface TeacherContextServiceApi {

    /**
     * Resolves the signed-in user to a teacher. Always 200: read {@link TeacherContextDto#getStatus()}.
     */
    @GetMapping(path = "/me", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherContextDto> getMyContext();
}
