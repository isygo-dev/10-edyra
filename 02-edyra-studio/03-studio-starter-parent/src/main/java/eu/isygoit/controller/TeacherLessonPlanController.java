package eu.isygoit.controller;

import eu.isygoit.api.TeacherLessonPlanServiceApi;
import eu.isygoit.dto.data.StudioPageDto;
import eu.isygoit.dto.data.TeacherLessonPlanDto;
import eu.isygoit.service.TeacherLessonPlanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/v1/private/teacher-lesson-plans")
public class TeacherLessonPlanController extends TeacherActivityController implements TeacherLessonPlanServiceApi {

    private final TeacherLessonPlanService service;

    @Override
    public ResponseEntity<StudioPageDto<TeacherLessonPlanDto>> findMyPlans(String search, String status,
                                                                           String subjectCode, int page, int size) {
        try {
            String tenant = tenant();
            if (isBlank(tenant)) {
                return unauthorized();
            }
            return new ResponseEntity<>(service.find(tenant, search, status, subjectCode, page, size), HttpStatus.OK);
        } catch (Throwable e) {
            return fail(e);
        }
    }

    @Override
    public ResponseEntity<TeacherLessonPlanDto> getMyPlan(Long id) {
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
    public ResponseEntity<TeacherLessonPlanDto> createMyPlan(TeacherLessonPlanDto request) {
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
    public ResponseEntity<TeacherLessonPlanDto> updateMyPlan(Long id, TeacherLessonPlanDto request) {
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
    public ResponseEntity<TeacherLessonPlanDto> duplicateMyPlan(Long id) {
        try {
            String tenant = tenant();
            if (isBlank(tenant)) {
                return unauthorized();
            }
            return new ResponseEntity<>(service.duplicate(tenant, id), HttpStatus.CREATED);
        } catch (Throwable e) {
            return fail(e);
        }
    }

    @Override
    public ResponseEntity<TeacherLessonPlanDto> archiveMyPlan(Long id) {
        try {
            String tenant = tenant();
            if (isBlank(tenant)) {
                return unauthorized();
            }
            return new ResponseEntity<>(service.archive(tenant, id), HttpStatus.OK);
        } catch (Throwable e) {
            return fail(e);
        }
    }

    @Override
    public ResponseEntity<TeacherLessonPlanDto> restoreMyPlan(Long id) {
        try {
            String tenant = tenant();
            if (isBlank(tenant)) {
                return unauthorized();
            }
            return new ResponseEntity<>(service.restore(tenant, id), HttpStatus.OK);
        } catch (Throwable e) {
            return fail(e);
        }
    }
}
