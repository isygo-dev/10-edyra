package eu.isygoit.controller;

import eu.isygoit.api.TeacherAssignmentServiceApi;
import eu.isygoit.dto.data.StudioPageDto;
import eu.isygoit.dto.data.TeacherAssignmentDto;
import eu.isygoit.dto.data.TeacherReasonDto;
import eu.isygoit.service.TeacherAssignmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/v1/private/teacher-assignments")
public class TeacherAssignmentController extends TeacherActivityController implements TeacherAssignmentServiceApi {

    private final TeacherAssignmentService service;

    @Override
    public ResponseEntity<StudioPageDto<TeacherAssignmentDto>> findMyAssignments(String search, String status,
                                                                                 String classCode, int page,
                                                                                 int size) {
        try {
            String tenant = tenant();
            if (isBlank(tenant)) {
                return unauthorized();
            }
            return new ResponseEntity<>(service.find(tenant, search, status, classCode, page, size), HttpStatus.OK);
        } catch (Throwable e) {
            return fail(e);
        }
    }

    @Override
    public ResponseEntity<TeacherAssignmentDto> getMyAssignment(Long id) {
        try {
            String tenant = tenant();
            if (isBlank(tenant)) {
                return unauthorized();
            }
            return new ResponseEntity<>(service.get(tenant, id), HttpStatus.OK);
        } catch (Throwable e) {
            return fail(e);
        }
    }

    @Override
    public ResponseEntity<TeacherAssignmentDto> createMyAssignment(TeacherAssignmentDto request) {
        try {
            String tenant = tenant();
            if (isBlank(tenant)) {
                return unauthorized();
            }
            return new ResponseEntity<>(service.create(tenant, request), HttpStatus.CREATED);
        } catch (Throwable e) {
            return fail(e);
        }
    }

    @Override
    public ResponseEntity<TeacherAssignmentDto> updateMyAssignment(Long id, TeacherAssignmentDto request) {
        try {
            String tenant = tenant();
            if (isBlank(tenant)) {
                return unauthorized();
            }
            return new ResponseEntity<>(service.update(tenant, id, request), HttpStatus.OK);
        } catch (Throwable e) {
            return fail(e);
        }
    }

    @Override
    public ResponseEntity<TeacherAssignmentDto> publishMyAssignment(Long id) {
        try {
            String tenant = tenant();
            if (isBlank(tenant)) {
                return unauthorized();
            }
            return new ResponseEntity<>(service.publish(tenant, id), HttpStatus.OK);
        } catch (Throwable e) {
            return fail(e);
        }
    }

    @Override
    public ResponseEntity<TeacherAssignmentDto> closeMyAssignment(Long id) {
        try {
            String tenant = tenant();
            if (isBlank(tenant)) {
                return unauthorized();
            }
            return new ResponseEntity<>(service.close(tenant, id), HttpStatus.OK);
        } catch (Throwable e) {
            return fail(e);
        }
    }

    @Override
    public ResponseEntity<TeacherAssignmentDto> cancelMyAssignment(Long id, TeacherReasonDto request) {
        try {
            String tenant = tenant();
            if (isBlank(tenant)) {
                return unauthorized();
            }
            return new ResponseEntity<>(
                    service.cancel(tenant, id, request == null ? null : request.getReason()), HttpStatus.OK);
        } catch (Throwable e) {
            return fail(e);
        }
    }

    @Override
    public ResponseEntity<Void> deleteMyAssignment(Long id) {
        try {
            String tenant = tenant();
            if (isBlank(tenant)) {
                return unauthorized();
            }
            service.delete(tenant, id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Throwable e) {
            return fail(e);
        }
    }
}
