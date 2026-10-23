package eu.isygoit.service.mock;

import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.dto.data.SubjectMinDto;
import eu.isygoit.enums.IEnumSubjectStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class SubjectMockService implements SubjectServiceApi {

    private final MockStore store;

    private SubjectDto saveInternal(SubjectDto d) {
        if (d.getId() == null) {
            d.setId(store.getSubjectIdGen().getAndIncrement());
            if (d.getStatus() == null) d.setStatus(IEnumSubjectStatus.Types.ACTIVE);
            store.getSubjects().add(d);
        } else {
            store.findSubject(d.getId()).ifPresent(e ->
                    store.getSubjects().set(store.getSubjects().indexOf(e), d));
        }
        return d;
    }

    // ===== IMappedCrudFetchApi =====
    @Override
    public ResponseEntity<List<SubjectMinDto>> findAllList() {
        return MockResponses.listCast(store.getSubjects());
    }

    @Override
    public ResponseEntity<List<SubjectDto>> findAllListFull() {
        return MockResponses.list(store.getSubjects());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SubjectMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getSubjects(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SubjectDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getSubjects(), page, size);
    }

    @Override
    public ResponseEntity<SubjectDto> findById(Long id) {
        return store.findSubject(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getSubjects().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SubjectDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getSubjects(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    // ===== IMappedCrudPersistApi =====
    @Override
    public ResponseEntity<SubjectDto> create(SubjectDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<SubjectDto>> createBatch(List<SubjectDto> objects) {
        List<SubjectDto> created = new ArrayList<>();
        for (SubjectDto o : objects) {
            o.setId(null);
            created.add(saveInternal(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<SubjectDto> update(Long id, SubjectDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====
    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getSubjects().removeIf(s -> Objects.equals(s.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getSubjects().removeIf(s -> ids.contains(s.getId()));
        return MockResponses.noContent();
    }

    // =====================================================================
    // Domain helpers kept from the original mock
    // =====================================================================

    public SubjectDto archive(Long id) {
        SubjectDto d = store.findSubject(id)
                .orElseThrow(() -> new NoSuchElementException("Matière non trouvée : " + id));
        d.setStatus(IEnumSubjectStatus.Types.ARCHIVED);
        return saveInternal(d);
    }

    public SubjectDto duplicate(Long id) {
        SubjectDto s = store.findSubject(id)
                .orElseThrow(() -> new NoSuchElementException("Matière non trouvée : " + id));
        return saveInternal(SubjectDto.builder()
                .code(s.getCode() + "_copy")
                .name(s.getName() + " (copie)")
                .description(s.getDescription() + " (copie)")
                .coefficient(s.getCoefficient())
                .category(s.getCategory())
                .status(IEnumSubjectStatus.Types.ACTIVE)
                .build());
    }
}