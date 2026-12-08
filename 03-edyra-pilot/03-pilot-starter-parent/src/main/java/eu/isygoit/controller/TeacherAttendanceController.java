package eu.isygoit.controller;

import eu.isygoit.api.TeacherAttendanceServiceApi;
import eu.isygoit.com.rest.controller.constants.CtrlConstants;
import eu.isygoit.com.rest.controller.impl.ControllerUtils;
import eu.isygoit.dto.data.TeacherAttendanceCorrectionRequestDto;
import eu.isygoit.dto.data.TeacherAttendanceCorrectionDecisionDto;
import eu.isygoit.dto.data.TeacherAttendanceFollowUpCreateDto;
import eu.isygoit.dto.data.TeacherAttendanceRosterDto;
import eu.isygoit.dto.data.TeacherAttendanceSaveRequestDto;
import eu.isygoit.dto.data.TeacherAttendanceTrendDto;
import eu.isygoit.dto.data.WellbeingFollowUpDto;
import eu.isygoit.service.TeacherAttendanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/v1/private/teacher-attendance")
public class TeacherAttendanceController extends ControllerUtils implements TeacherAttendanceServiceApi {

    private final TeacherAttendanceService service;

    @Override
    public ResponseEntity<TeacherAttendanceRosterDto> getMyLessonAttendance(Long slotId, LocalDate date) {
        try {
            var context = requestContextService().getCurrentContext();
            if (context == null || !StringUtils.hasText(context.getSenderTenant())
                    || !StringUtils.hasText(context.getSenderUser())) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            return ResponseEntity.ok(service.get(context.getSenderTenant(), context.getSenderUser(), slotId, date));
        } catch (Exception exception) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, exception);
            return getBackExceptionResponse(exception);
        }
    }

    @Override
    public ResponseEntity<TeacherAttendanceRosterDto> saveMyLessonAttendance(
            Long slotId, TeacherAttendanceSaveRequestDto request) {
        try {
            var context = requestContextService().getCurrentContext();
            if (context == null || !StringUtils.hasText(context.getSenderTenant())
                    || !StringUtils.hasText(context.getSenderUser())) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            return ResponseEntity.ok(service.save(
                    context.getSenderTenant(), context.getSenderUser(), slotId, request));
        } catch (Exception exception) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, exception);
            return getBackExceptionResponse(exception);
        }
    }

    @Override
    public ResponseEntity<List<TeacherAttendanceCorrectionRequestDto>> getPendingAttendanceCorrections() {
        try {
            var context = requestContextService().getCurrentContext();
            if (context == null || !StringUtils.hasText(context.getSenderTenant())
                    || !StringUtils.hasText(context.getSenderUser())) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            return ResponseEntity.ok(service.getPendingCorrections(context.getSenderTenant()));
        } catch (Exception exception) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, exception);
            return getBackExceptionResponse(exception);
        }
    }

    @Override
    public ResponseEntity<TeacherAttendanceCorrectionRequestDto> reviewAttendanceCorrection(
            Long requestId, TeacherAttendanceCorrectionDecisionDto decision) {
        try {
            var context = requestContextService().getCurrentContext();
            if (context == null || !StringUtils.hasText(context.getSenderTenant())
                    || !StringUtils.hasText(context.getSenderUser())) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            return ResponseEntity.ok(service.reviewCorrection(
                    context.getSenderTenant(), context.getSenderUser(), requestId, decision));
        } catch (Exception exception) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, exception);
            return getBackExceptionResponse(exception);
        }
    }

    @Override
    public ResponseEntity<TeacherAttendanceTrendDto> getMyClassAttendanceTrends(
            String classCode, LocalDate from, LocalDate to) {
        try {
            var context = requestContextService().getCurrentContext();
            if (context == null || !StringUtils.hasText(context.getSenderTenant())
                    || !StringUtils.hasText(context.getSenderUser())) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            return ResponseEntity.ok(service.trends(
                    context.getSenderTenant(), context.getSenderUser(), classCode, from, to));
        } catch (Exception exception) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, exception);
            return getBackExceptionResponse(exception);
        }
    }

    @Override
    public ResponseEntity<TeacherAttendanceTrendDto> getMyStudentAttendanceTrends(
            String classCode, String studentCode, LocalDate from, LocalDate to) {
        try {
            var context = requestContextService().getCurrentContext();
            if (context == null || !StringUtils.hasText(context.getSenderTenant())
                    || !StringUtils.hasText(context.getSenderUser())) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            return ResponseEntity.ok(service.studentTrends(
                    context.getSenderTenant(), context.getSenderUser(), classCode, studentCode, from, to));
        } catch (Exception exception) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, exception);
            return getBackExceptionResponse(exception);
        }
    }

    @Override
    public ResponseEntity<WellbeingFollowUpDto> createMyClassAttendanceFollowUp(
            String classCode, TeacherAttendanceFollowUpCreateDto request) {
        try {
            var context = requestContextService().getCurrentContext();
            if (context == null || !StringUtils.hasText(context.getSenderTenant())
                    || !StringUtils.hasText(context.getSenderUser())) {
                return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
            }
            return ResponseEntity.ok(service.createAttendanceFollowUp(
                    context.getSenderTenant(), context.getSenderUser(), classCode, request));
        } catch (Exception exception) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, exception);
            return getBackExceptionResponse(exception);
        }
    }
}
