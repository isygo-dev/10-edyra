package eu.isygoit.controller;

import eu.isygoit.api.TeacherScheduleServiceApi;
import eu.isygoit.com.rest.controller.constants.CtrlConstants;
import eu.isygoit.com.rest.controller.impl.ControllerUtils;
import eu.isygoit.dto.data.TeacherDayDto;
import eu.isygoit.dto.data.TeacherCoverRosterDto;
import eu.isygoit.dto.data.TeacherEventsDto;
import eu.isygoit.dto.data.TeacherLessonDto;
import eu.isygoit.dto.data.TeacherScheduleConflictOptionsDto;
import eu.isygoit.dto.data.TeacherScheduleConflictRequestDto;
import eu.isygoit.dto.data.TeacherScheduleConflictResultDto;
import eu.isygoit.dto.data.TeacherWeekDto;
import eu.isygoit.dto.data.TeacherClassPageDto;
import eu.isygoit.dto.data.TeacherClassDetailsDto;
import eu.isygoit.dto.data.TeacherStudentFileDto;
import eu.isygoit.service.TeacherScheduleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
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
    public ResponseEntity<TeacherWeekDto> getMyWeek(LocalDate date) {
        try {
            String tenant = requestContextService().getCurrentContext().getSenderTenant();
            String user = requestContextService().getCurrentContext().getSenderUser();
            if (isBlank(tenant) || isBlank(user)) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }

            Optional<TeacherWeekDto> week = teacherScheduleService.getWeek(
                    tenant, user, date == null ? LocalDate.now() : date);
            return week.map(body -> new ResponseEntity<>(body, HttpStatus.OK))
                    .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } catch (Throwable e) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, e);
            return getBackExceptionResponse(e);
        }
    }

    @Override
    public ResponseEntity<TeacherClassPageDto> getMyClasses(
            String search, String level, String subject, int page, int size) {
        try {
            String tenant = requestContextService().getCurrentContext().getSenderTenant();
            String user = requestContextService().getCurrentContext().getSenderUser();
            if (isBlank(tenant) || isBlank(user)) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            return teacherScheduleService.getClasses(tenant, user, search, level, subject, page, size)
                    .map(body -> new ResponseEntity<>(body, HttpStatus.OK))
                    .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).build();
        } catch (Throwable e) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, e);
            return getBackExceptionResponse(e);
        }
    }

    @Override
    public ResponseEntity<TeacherClassDetailsDto> getMyClass(String classCode) {
        try {
            String tenant = requestContextService().getCurrentContext().getSenderTenant();
            String user = requestContextService().getCurrentContext().getSenderUser();
            if (isBlank(tenant) || isBlank(user)) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            return teacherScheduleService.getClassDetails(tenant, user, classCode)
                    .map(body -> new ResponseEntity<>(body, HttpStatus.OK))
                    .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } catch (Throwable e) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, e);
            return getBackExceptionResponse(e);
        }
    }

    @Override
    public ResponseEntity<TeacherStudentFileDto> getMyStudentFile(String classCode, String studentCode) {
        try {
            String tenant = requestContextService().getCurrentContext().getSenderTenant();
            String user = requestContextService().getCurrentContext().getSenderUser();
            if (isBlank(tenant) || isBlank(user)) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            return teacherScheduleService.getStudentFile(tenant, user, classCode, studentCode)
                    .map(body -> new ResponseEntity<>(body, HttpStatus.OK))
                    .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } catch (Throwable e) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, e);
            return getBackExceptionResponse(e);
        }
    }

    @Override
    public ResponseEntity<TeacherCoverRosterDto> getMyCoverRoster(Long slotId, LocalDate date) {
        try {
            String tenant = requestContextService().getCurrentContext().getSenderTenant();
            String user = requestContextService().getCurrentContext().getSenderUser();
            if (isBlank(tenant) || isBlank(user)) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            Optional<TeacherCoverRosterDto> roster =
                    teacherScheduleService.getCoverRoster(tenant, user, slotId, date);
            return roster.map(body -> new ResponseEntity<>(body, HttpStatus.OK))
                    .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } catch (Throwable e) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, e);
            return getBackExceptionResponse(e);
        }
    }

    @Override
    public ResponseEntity<TeacherLessonDto> getMyCoverPlanLesson(Long slotId, LocalDate date) {
        try {
            String tenant = requestContextService().getCurrentContext().getSenderTenant();
            String user = requestContextService().getCurrentContext().getSenderUser();
            if (isBlank(tenant) || isBlank(user)) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            Optional<TeacherLessonDto> lesson =
                    teacherScheduleService.getCoverPlanLesson(tenant, user, slotId, date);
            return lesson.map(body -> new ResponseEntity<>(body, HttpStatus.OK))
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

    @Override
    public ResponseEntity<TeacherScheduleConflictOptionsDto> getMyConflictOptions() {
        try {
            String tenant = requestContextService().getCurrentContext().getSenderTenant();
            String user = requestContextService().getCurrentContext().getSenderUser();
            if (isBlank(tenant) || isBlank(user)) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            Optional<TeacherScheduleConflictOptionsDto> options =
                    teacherScheduleService.getConflictOptions(tenant, user);
            return options.map(body -> new ResponseEntity<>(body, HttpStatus.OK))
                    .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } catch (Throwable e) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, e);
            return getBackExceptionResponse(e);
        }
    }

    @Override
    public ResponseEntity<TeacherScheduleConflictResultDto> checkMyConflicts(
            TeacherScheduleConflictRequestDto request) {
        try {
            String tenant = requestContextService().getCurrentContext().getSenderTenant();
            String user = requestContextService().getCurrentContext().getSenderUser();
            if (isBlank(tenant) || isBlank(user)) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            Optional<TeacherScheduleConflictResultDto> result =
                    teacherScheduleService.checkConflicts(tenant, user, request);
            return result.map(body -> new ResponseEntity<>(body, HttpStatus.OK))
                    .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } catch (IllegalArgumentException e) {
            log.warn("Invalid teacher schedule conflict check", e);
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Throwable e) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, e);
            return getBackExceptionResponse(e);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
