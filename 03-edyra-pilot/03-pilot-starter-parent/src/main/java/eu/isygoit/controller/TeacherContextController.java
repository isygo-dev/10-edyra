package eu.isygoit.controller;

import eu.isygoit.api.TeacherContextServiceApi;
import eu.isygoit.com.rest.controller.impl.ControllerUtils;
import eu.isygoit.dto.data.TeacherContextDto;
import eu.isygoit.service.TeacherContextService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(path = "/api/v1/private/teacher-context")
public class TeacherContextController extends ControllerUtils implements TeacherContextServiceApi {

    private final TeacherContextService teacherContextService;

    @Autowired
    public TeacherContextController(TeacherContextService teacherContextService) {
        this.teacherContextService = teacherContextService;
    }

    @Override
    public ResponseEntity<TeacherContextDto> getMyContext() {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        String user = requestContextService().getCurrentContext().getSenderUser();
        if (tenant == null || tenant.isBlank() || user == null || user.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Tenant and user context are required");
        }
        return ResponseEntity.ok(teacherContextService.resolve(tenant, user));
    }
}
