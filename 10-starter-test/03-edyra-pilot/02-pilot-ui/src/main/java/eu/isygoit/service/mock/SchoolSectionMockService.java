package eu.isygoit.service.mock;

import eu.isygoit.api.SchoolSectionServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.SchoolSectionDto;
import eu.isygoit.dto.data.SchoolSectionMinDto;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.enums.IEnumSectionStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class SchoolSectionMockService implements SchoolSectionServiceApi {

    private final MockStore store;

    private SchoolSectionDto saveInternal(SchoolSectionDto d) {
        if (d.getId() == null) {
            d.setId(store.getSchoolSectionIdGen().getAndIncrement());
            if (d.getStatus() == null) d.setStatus(IEnumSectionStatus.Types.ACTIVE);
            store.getSchoolSections().add(d);
        } else {
            store.findSchoolSection(d.getId()).ifPresent(e ->
                    store.getSchoolSections().set(store.getSchoolSections().indexOf(e), d));
        }
        return d;
    }

    // ===== IMappedCrudFetchApi =====
    @Override
    public ResponseEntity<List<SchoolSectionMinDto>> findAllList() {
        return MockResponses.listCast(store.getSchoolSections());
    }

    @Override
    public ResponseEntity<List<SchoolSectionDto>> findAllListFull() {
        return MockResponses.list(store.getSchoolSections());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolSectionMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getSchoolSections(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolSectionDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getSchoolSections(), page, size);
    }

    @Override
    public ResponseEntity<SchoolSectionDto> findById(Long id) {
        return store.findSchoolSection(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getSchoolSections().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolSectionDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getSchoolSections(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    // ===== IMappedCrudPersistApi =====
    @Override
    public ResponseEntity<SchoolSectionDto> create(SchoolSectionDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<SchoolSectionDto>> createBatch(List<SchoolSectionDto> objects) {
        List<SchoolSectionDto> created = new ArrayList<>();
        for (SchoolSectionDto o : objects) {
            o.setId(null);
            created.add(saveInternal(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<SchoolSectionDto> update(Long id, SchoolSectionDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====
    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getSchoolSections().removeIf(s -> Objects.equals(s.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getSchoolSections().removeIf(s -> ids.contains(s.getId()));
        return MockResponses.noContent();
    }

    // =====================================================================
    // Domain helpers
    // =====================================================================

    /**
     * Resolves a section by its business code — the value stored in
     * {@code SchoolClass.section}. Used by the class mock (and any real
     * service) to populate {@code sectionRef} on read.
     */
    public Optional<SchoolSectionDto> findByCode(String code) {
        if (code == null) {
            return Optional.empty();
        }
        return store.getSchoolSections().stream()
                .filter(s -> Objects.equals(s.getCode(), code))
                .findFirst();
    }

    public List<SchoolSectionDto> findByStatus(IEnumSectionStatus.Types status) {
        return store.getSchoolSections().stream()
                .filter(s -> s.getStatus() == status)
                .collect(Collectors.toList());
    }

    /**
     * Active sections ordered by {@code sortOrder} (nulls last), then by
     * {@code code}. This is the list a picker should consume.
     */
    public List<SchoolSectionDto> findActiveOrdered() {
        return store.getSchoolSections().stream()
                .filter(s -> s.getStatus() == null
                        || s.getStatus() == IEnumSectionStatus.Types.ACTIVE)
                .sorted(Comparator
                        .comparing(SchoolSectionDto::getCode,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    public SchoolSectionDto archive(Long id) {
        SchoolSectionDto s = store.findSchoolSection(id).orElseThrow();
        s.setStatus(IEnumSectionStatus.Types.ARCHIVED);
        return saveInternal(s);
    }

    public SchoolSectionDto activate(Long id) {
        SchoolSectionDto s = store.findSchoolSection(id).orElseThrow();
        s.setStatus(IEnumSectionStatus.Types.ACTIVE);
        return saveInternal(s);
    }

    public SchoolSectionDto duplicate(Long id) {
        SchoolSectionDto s = store.findSchoolSection(id)
                .orElseThrow(() -> new NoSuchElementException("Section non trouvée : " + id));
        return saveInternal(SchoolSectionDto.builder()
                .code(s.getCode() + "-COPIE")
                .name(s.getName() + " (copie)")
                .description(s.getDescription())
                .status(IEnumSectionStatus.Types.ACTIVE)
                .build());
    }
}