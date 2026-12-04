package eu.isygoit.controller;

import eu.isygoit.api.TeacherScheduleServiceApi;
import eu.isygoit.com.rest.controller.constants.CtrlConstants;
import eu.isygoit.com.rest.controller.impl.ControllerUtils;
import eu.isygoit.dto.data.TeacherDayDto;
import eu.isygoit.dto.data.TeacherEventsDto;
import eu.isygoit.service.TeacherScheduleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping(path = "/api/v1/private/teacher-schedule")
public class TeacherScheduleController extends ControllerUtils implements TeacherScheduleServiceApi {

    private final TeacherScheduleService teacherScheduleService;

    @Autowired
    public TeacherScheduleController(TeacherScheduleService teacherScheduleService) {
        this.teacherScheduleService = teacherScheduleService;
    }

    @Override
    public ResponseEntity<TeacherDayDto> getMyDay(LocalDate date) {
        try {
            String tenant = requestContextService().getCurrentContext().getSenderTenant();
            String user = requestContextService().getCurrentContext().getSenderUser();
            if (isBlank(tenant) || isBlank(user)) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            Optional<TeacherDayDto> day = teacherScheduleService.getDay(tenant, user, date == null ? LocalDate.now() : date);
            return day.map(body -> new ResponseEntity<>(body, HttpStatus.OK))
                    .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } catch (Throwable e) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, e);
            return getBackExceptionResponse(e);
        }
    }

    @Override
    public ResponseEntity<TeacherEventsDto> getMyEvents(LocalDate from, Integer days) {
        try {
            String tenant = requestContextService().getCurrentContext().getSenderTenant();
            String user = requestContextService().getCurrentContext().getSenderUser();
            if (isBlank(tenant) || isBlank(user)) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            Optional<TeacherEventsDto> events = teacherScheduleService.getEvents(
                    tenant, user, from == null ? LocalDate.now() : from, days);
            return events.map(body -> new ResponseEntity<>(body, HttpStatus.OK))
                    .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } catch (Throwable e) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, e);
            return getBackExceptionResponse(e);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
