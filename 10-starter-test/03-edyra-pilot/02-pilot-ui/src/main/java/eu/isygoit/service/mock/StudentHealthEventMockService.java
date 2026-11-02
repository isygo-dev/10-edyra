package eu.isygoit.service.mock;

import eu.isygoit.api.StudentHealthEventServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.StudentHealthEventDto;
import eu.isygoit.dto.data.StudentHealthEventMinDto;
import eu.isygoit.enums.IEnumHealthEventCategory;
import eu.isygoit.enums.IEnumHealthEventStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class StudentHealthEventMockService implements StudentHealthEventServiceApi {

    private final MockStore store;

    private StudentHealthEventDto saveInternal(StudentHealthEventDto dto) {
        if (dto.getId() == null) {
            long id = store.getStudentHealthEventIdGen().getAndIncrement();
            dto.setId(id);
            dto.setCode("HLT-MOCK-" + String.format("%06d", id));
            if (dto.getEventAt() == null) dto.setEventAt(LocalDateTime.now());
            if (dto.getCategory() == null) dto.setCategory(IEnumHealthEventCategory.Types.FIRST_AID);
            if (dto.getStatus() == null) dto.setStatus(IEnumHealthEventStatus.Types.OPEN);
            if (dto.getGuardianNotified() == null) dto.setGuardianNotified(false);
            store.getStudentHealthEvents().add(dto);
        } else {
            StudentHealthEventDto existing = store.findStudentHealthEvent(dto.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Health event not found: " + dto.getId()));
            store.getStudentHealthEvents().set(store.getStudentHealthEvents().indexOf(existing), dto);
        }
        return dto;
    }

    @Override
    public ResponseEntity<List<StudentHealthEventMinDto>> findAllList() {
        return MockResponses.listCast(store.getStudentHealthEvents());
    }

    @Override
    public ResponseEntity<List<StudentHealthEventDto>> findAllListFull() {
        return MockResponses.list(store.getStudentHealthEvents());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StudentHealthEventMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getStudentHealthEvents(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StudentHealthEventDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getStudentHealthEvents(), page, size);
    }

    @Override
    public ResponseEntity<StudentHealthEventDto> findById(Long id) {
        return store.findStudentHealthEvent(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getStudentHealthEvents().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<StudentHealthEventDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getStudentHealthEvents(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    @Override
    public ResponseEntity<StudentHealthEventDto> create(StudentHealthEventDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<StudentHealthEventDto>> createBatch(List<StudentHealthEventDto> objects) {
        List<StudentHealthEventDto> created = new ArrayList<>();
        for (StudentHealthEventDto object : objects) {
            object.setId(null);
            created.add(saveInternal(object));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<StudentHealthEventDto> update(Long id, StudentHealthEventDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getStudentHealthEvents().removeIf(item -> Objects.equals(item.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getStudentHealthEvents().removeIf(item -> ids.contains(item.getId()));
        return MockResponses.noContent();
    }
}
