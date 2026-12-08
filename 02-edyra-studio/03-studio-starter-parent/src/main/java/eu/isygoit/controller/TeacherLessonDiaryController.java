package eu.isygoit.controller;

import eu.isygoit.api.TeacherLessonDiaryServiceApi;
import eu.isygoit.dto.data.StudioPageDto;
import eu.isygoit.dto.data.TeacherLessonDeliveryDto;
import eu.isygoit.dto.data.TeacherReasonDto;
import eu.isygoit.service.TeacherLessonDiaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/v1/private/teacher-lesson-diary")
public class TeacherLessonDiaryController extends TeacherActivityController implements TeacherLessonDiaryServiceApi {

    private final TeacherLessonDiaryService service;

    @Override
    public ResponseEntity<StudioPageDto<TeacherLessonDeliveryDto>> findMyEntries(LocalDate from, LocalDate to,
                                                                                 String status, String classCode,
                                                                                 int page, int size) {
        try {
            String tenant = tenant();
            if (isBlank(tenant)) {
                return unauthorized();
            }
            return new ResponseEntity<>(service.find(tenant, from, to, status, classCode, page, size), HttpStatus.OK);
        } catch (Throwable e) {
            return fail(e);
        }
    }

    @Override
    public ResponseEntity<TeacherLessonDeliveryDto> getMyEntry(Long slotId, LocalDate date) {
        try {
            String tenant = tenant();
            if (isBlank(tenant)) {
                return unauthorized();
            }
            return new ResponseEntity<>(service.get(tenant, slotId, date), HttpStatus.OK);
        } catch (Throwable e) {
            return fail(e);
        }
    }

    @Override
    public ResponseEntity<TeacherLessonDeliveryDto> saveMyEntry(Long slotId, LocalDate date,
                                                                TeacherLessonDeliveryDto request) {
        try {
            String tenant = tenant();
            if (isBlank(tenant)) {
                return unauthorized();
            }
            return new ResponseEntity<>(service.save(tenant, slotId, date, request), HttpStatus.OK);
        } catch (Throwable e) {
            return fail(e);
        }
    }

    @Override
    public ResponseEntity<TeacherLessonDeliveryDto> publishMyEntry(Long id) {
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
    public ResponseEntity<TeacherLessonDeliveryDto> withdrawMyEntry(Long id, TeacherReasonDto request) {
        try {
            String tenant = tenant();
            if (isBlank(tenant)) {
                return unauthorized();
            }
            return new ResponseEntity<>(
                    service.withdraw(tenant, id, request == null ? null : request.getReason()), HttpStatus.OK);
        } catch (Throwable e) {
            return fail(e);
        }
    }
}
