package eu.isygoit.service.mock;

import eu.isygoit.api.StudentTransportAssignmentServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.StudentTransportAssignmentDto;
import eu.isygoit.dto.data.StudentTransportAssignmentMinDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class StudentTransportAssignmentMockService implements StudentTransportAssignmentServiceApi {

    private final MockStore store;

    private StudentTransportAssignmentDto saveInternal(StudentTransportAssignmentDto dto) {
        if (dto.getId() == null) {
            long id = store.getStudentTransportAssignmentIdGen().getAndIncrement();
            dto.setId(id);
            dto.setCode("TRA-MOCK-" + String.format("%06d", id));
            store.getStudentTransportAssignments().add(dto);
        } else {
            StudentTransportAssignmentDto existing = store.findStudentTransportAssignment(dto.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Transport assignment not found: " + dto.getId()));
            store.getStudentTransportAssignments().set(store.getStudentTransportAssignments().indexOf(existing), dto);
        }
        return dto;
    }

    @Override
    public ResponseEntity<List<StudentTransportAssignmentMinDto>> findAllList() {
        return MockResponses.listCast(store.getStudentTransportAssignments());
    }

    @Override
    public ResponseEntity<List<StudentTransportAssignmentDto>> findAllListFull() {
        return MockResponses.list(store.getStudentTransportAssignments());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StudentTransportAssignmentMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getStudentTransportAssignments(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StudentTransportAssignmentDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getStudentTransportAssignments(), page, size);
    }

    @Override
    public ResponseEntity<StudentTransportAssignmentDto> findById(Long id) {
        return store.findStudentTransportAssignment(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getStudentTransportAssignments().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StudentTransportAssignmentDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getStudentTransportAssignments(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    @Override
    public ResponseEntity<StudentTransportAssignmentDto> create(StudentTransportAssignmentDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<StudentTransportAssignmentDto>> createBatch(
            List<StudentTransportAssignmentDto> objects) {
        List<StudentTransportAssignmentDto> created = new ArrayList<>();
        for (StudentTransportAssignmentDto object : objects) {
            object.setId(null);
            created.add(saveInternal(object));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<StudentTransportAssignmentDto> update(Long id, StudentTransportAssignmentDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getStudentTransportAssignments().removeIf(item -> Objects.equals(item.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getStudentTransportAssignments().removeIf(item -> ids.contains(item.getId()));
        return MockResponses.noContent();
    }
}
