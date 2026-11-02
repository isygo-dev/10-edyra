package eu.isygoit.service.mock;

import eu.isygoit.api.StudentAttendanceServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.StudentAttendanceDto;
import eu.isygoit.dto.data.StudentAttendanceMinDto;
import eu.isygoit.enums.IEnumAttendanceStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class StudentAttendanceMockService implements StudentAttendanceServiceApi {

    private final MockStore store;

    private StudentAttendanceDto saveInternal(StudentAttendanceDto dto) {
        if (dto.getId() == null) {
            long id = store.getStudentAttendanceIdGen().getAndIncrement();
            dto.setId(id);
            dto.setCode("ATT-MOCK-" + String.format("%06d", id));
            if (dto.getAttendanceDate() == null) dto.setAttendanceDate(LocalDate.now());
            if (dto.getStatus() == null) dto.setStatus(IEnumAttendanceStatus.Types.PRESENT);
            store.getStudentAttendances().add(dto);
        } else {
            StudentAttendanceDto existing = store.findStudentAttendance(dto.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Attendance record not found: " + dto.getId()));
            store.getStudentAttendances().set(store.getStudentAttendances().indexOf(existing), dto);
        }
        return dto;
    }

    @Override
    public ResponseEntity<List<StudentAttendanceMinDto>> findAllList() {
        return MockResponses.listCast(store.getStudentAttendances());
    }

    @Override
    public ResponseEntity<List<StudentAttendanceDto>> findAllListFull() {
        return MockResponses.list(store.getStudentAttendances());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StudentAttendanceMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getStudentAttendances(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StudentAttendanceDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getStudentAttendances(), page, size);
    }

    @Override
    public ResponseEntity<StudentAttendanceDto> findById(Long id) {
        return store.findStudentAttendance(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getStudentAttendances().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StudentAttendanceDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getStudentAttendances(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    @Override
    public ResponseEntity<StudentAttendanceDto> create(StudentAttendanceDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<StudentAttendanceDto>> createBatch(List<StudentAttendanceDto> objects) {
        List<StudentAttendanceDto> created = new ArrayList<>();
        for (StudentAttendanceDto object : objects) {
            object.setId(null);
            created.add(saveInternal(object));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<StudentAttendanceDto> update(Long id, StudentAttendanceDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getStudentAttendances().removeIf(item -> Objects.equals(item.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getStudentAttendances().removeIf(item -> ids.contains(item.getId()));
        return MockResponses.noContent();
    }
}
