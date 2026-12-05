package eu.isygoit.controller;

import eu.isygoit.api.TeacherAbsenceServiceApi;
import eu.isygoit.com.rest.controller.impl.ControllerUtils;
import eu.isygoit.dto.data.TeacherAbsenceDecisionDto;
import eu.isygoit.dto.data.TeacherAbsencePreviewDto;
import eu.isygoit.dto.data.TeacherAbsenceRequestCreateDto;
import eu.isygoit.dto.data.TeacherAbsenceRequestDto;
import eu.isygoit.service.TeacherAbsenceRequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(path = "/api/v1/private/teacher-absences")
public class TeacherAbsenceController extends ControllerUtils implements TeacherAbsenceServiceApi {

    private final TeacherAbsenceRequestService service;

    public TeacherAbsenceController(TeacherAbsenceRequestService service) {
        this.service = service;
    }

    @Override
    public ResponseEntity<TeacherAbsencePreviewDto> preview(LocalDate from, LocalDate until) {
        var identity = identity();
        if (identity == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        return ResponseEntity.ok(service.preview(identity.tenant(), identity.user(), from, until));
    }

    @Override
    public ResponseEntity<TeacherAbsenceRequestDto> create(TeacherAbsenceRequestCreateDto request) {
        var identity = identity();
        if (identity == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        return ResponseEntity.ok(service.create(identity.tenant(), identity.user(), request));
    }

    @Override
    public ResponseEntity<List<TeacherAbsenceRequestDto>> mine() {
        var identity = identity();
        if (identity == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        return ResponseEntity.ok(service.mine(identity.tenant(), identity.user()));
    }

    @Override
    public ResponseEntity<List<TeacherAbsenceRequestDto>> pending() {
        var identity = identity();
        if (identity == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        return ResponseEntity.ok(service.pending(identity.tenant()));
    }

    @Override
    public ResponseEntity<TeacherAbsenceRequestDto> approve(Long requestId) {
        var identity = identity();
        if (identity == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        return ResponseEntity.ok(service.approve(identity.tenant(), requestId, identity.user()));
    }

    @Override
    public ResponseEntity<TeacherAbsenceRequestDto> reject(Long requestId, TeacherAbsenceDecisionDto decision) {
        var identity = identity();
        if (identity == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        return ResponseEntity.ok(service.reject(identity.tenant(), requestId, identity.user(),
                decision == null ? null : decision.getComment()));
    }

    @Override
    public ResponseEntity<TeacherAbsenceRequestDto> cancel(Long requestId) {
        var identity = identity();
        if (identity == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        return ResponseEntity.ok(service.cancel(identity.tenant(), identity.user(), requestId));
    }

    private RequestIdentity identity() {
        var context = requestContextService().getCurrentContext();
        if (context == null || context.getSenderTenant() == null || context.getSenderTenant().isBlank()
                || context.getSenderUser() == null || context.getSenderUser().isBlank()) {
            return null;
        }
        return new RequestIdentity(context.getSenderTenant(), context.getSenderUser());
    }

    private record RequestIdentity(String tenant, String user) {
    }
}
