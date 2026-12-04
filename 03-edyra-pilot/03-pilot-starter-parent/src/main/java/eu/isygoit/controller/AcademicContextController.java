package eu.isygoit.controller;

import eu.isygoit.api.AcademicContextServiceApi;
import eu.isygoit.com.rest.controller.impl.ControllerUtils;
import eu.isygoit.dto.data.AcademicContextDto;
import eu.isygoit.service.AcademicContextService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping(path = "/api/v1/private/academic-context")
public class AcademicContextController extends ControllerUtils implements AcademicContextServiceApi {

    private final AcademicContextService academicContextService;

    @Autowired
    public AcademicContextController(AcademicContextService academicContextService) {
        this.academicContextService = academicContextService;
    }

    @Override
    public ResponseEntity<AcademicContextDto> getAcademicContext() {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        return ResponseEntity.ok(academicContextService.getAcademicContext(tenant, LocalDate.now()));
    }
}
