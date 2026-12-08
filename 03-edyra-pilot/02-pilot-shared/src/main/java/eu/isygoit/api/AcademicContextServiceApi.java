package eu.isygoit.api;

import eu.isygoit.dto.data.AcademicContextDto;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * School years and periods of the school, with the default one to work in.
 */
public interface AcademicContextServiceApi {

    @GetMapping(path = "", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AcademicContextDto> getAcademicContext();
}
