package eu.isygoit.controller;

import eu.isygoit.api.TeacherContextServiceApi;
import eu.isygoit.com.rest.controller.constants.CtrlConstants;
import eu.isygoit.com.rest.controller.impl.ControllerUtils;
import eu.isygoit.dto.data.TeacherContextDto;
import eu.isygoit.service.TeacherContextService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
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
        try {
            String tenant = requestContextService().getCurrentContext().getSenderTenant();
            String user = requestContextService().getCurrentContext().getSenderUser();
            if (tenant == null || tenant.isBlank() || user == null || user.isBlank()) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            return new ResponseEntity<>(teacherContextService.resolve(tenant, user), HttpStatus.OK);
        } catch (Throwable e) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, e);
            return getBackExceptionResponse(e);
        }
    }
}
