package eu.isygoit.controller;

import eu.isygoit.api.TeacherCoverLessonPlanServiceApi;
import eu.isygoit.com.rest.controller.constants.CtrlConstants;
import eu.isygoit.com.rest.controller.impl.ControllerUtils;
import eu.isygoit.dto.data.TeacherCoverLessonPlanDto;
import eu.isygoit.dto.data.TeacherCoverLessonPlanUpdateDto;
import eu.isygoit.service.TeacherCoverLessonPlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@Slf4j
@RestController
@RequestMapping(path = "/api/v1/private/teacher-cover-plans")
public class TeacherCoverLessonPlanController extends ControllerUtils implements TeacherCoverLessonPlanServiceApi {

    private final TeacherCoverLessonPlanService planService;

    public TeacherCoverLessonPlanController(TeacherCoverLessonPlanService planService) {
        this.planService = planService;
    }

    @Override
    public ResponseEntity<TeacherCoverLessonPlanDto> getMyPlan(Long slotId, LocalDate date) {
        try {
            String tenant = tenant();
            if (isBlank(tenant)) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            return planService.getMyPlan(tenant, slotId, date)
                    .map(body -> new ResponseEntity<>(body, HttpStatus.OK))
                    .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } catch (Throwable exception) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, exception);
            return getBackExceptionResponse(exception);
        }
    }

    @Override
    public ResponseEntity<TeacherCoverLessonPlanDto> saveMyPlan(Long slotId, LocalDate date,
                                                                TeacherCoverLessonPlanUpdateDto request) {
        try {
            String tenant = tenant();
            if (isBlank(tenant)) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            return planService.saveMyPlan(tenant, slotId, date, request)
                    .map(body -> new ResponseEntity<>(body, HttpStatus.OK))
                    .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } catch (IllegalArgumentException exception) {
            log.warn("Invalid teacher cover plan", exception);
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Throwable exception) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, exception);
            return getBackExceptionResponse(exception);
        }
    }

    private String tenant() {
        return requestContextService().getCurrentContext().getSenderTenant();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
