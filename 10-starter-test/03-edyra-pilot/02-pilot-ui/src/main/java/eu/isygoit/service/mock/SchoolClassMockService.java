package eu.isygoit.service.mock;

import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.SchoolClassMinDto;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.enums.IEnumSchoolCycle;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class SchoolClassMockService implements SchoolClassServiceApi {

    private final MockStore store;

    private SchoolClassDto saveInternal(SchoolClassDto d) {
        if (d.getId() == null) {
            d.setId(store.getSchoolClassIdGen().getAndIncrement());
            if (d.getStatus() == null) d.setStatus(IEnumClassStatus.Types.ACTIVE);
            if (d.getStudentCount() == null) d.setStudentCount(0);
            store.getSchoolClasses().add(d);
        } else {
            store.findSchoolClass(d.getId()).ifPresent(e ->
                    store.getSchoolClasses().set(store.getSchoolClasses().indexOf(e), d));
        }
        return d;
    }

    // ===== IMappedCrudFetchApi =====
    @Override
    public ResponseEntity<List<SchoolClassMinDto>> findAllList() {
        return MockResponses.listCast(store.getSchoolClasses());
    }

    @Override
    public ResponseEntity<List<SchoolClassDto>> findAllListFull() {
        return MockResponses.list(store.getSchoolClasses());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolClassMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getSchoolClasses(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolClassDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getSchoolClasses(), page, size);
    }

    @Override
    public ResponseEntity<SchoolClassDto> findById(Long id) {
        return store.findSchoolClass(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getSchoolClasses().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolClassDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getSchoolClasses(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    // ===== IMappedCrudPersistApi =====
    @Override
    public ResponseEntity<SchoolClassDto> create(SchoolClassDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<SchoolClassDto>> createBatch(List<SchoolClassDto> objects) {
        List<SchoolClassDto> created = new ArrayList<>();
        for (SchoolClassDto o : objects) {
            o.setId(null);
            created.add(saveInternal(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<SchoolClassDto> update(Long id, SchoolClassDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====
    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getSchoolClasses().removeIf(c -> Objects.equals(c.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getSchoolClasses().removeIf(c -> ids.contains(c.getId()));
        return MockResponses.noContent();
    }

    // =====================================================================
    // Domain helpers kept from the original mock
    // =====================================================================

    public List<SchoolClassDto> findBySchoolYearCode(String code) {
        return store.getSchoolClasses().stream()
                .filter(c -> c.getSchoolYear() != null && c.getSchoolYear().equals(code))
                .collect(Collectors.toList());
    }

    public List<SchoolClassDto> findByLevelCode(String code) {
        return store.getSchoolClasses().stream()
                .filter(c -> c.getSchoolLevel() != null && c.getSchoolLevel().equals(code))
                .collect(Collectors.toList());
    }

    public List<SchoolClassDto> findByCycle(IEnumSchoolCycle.Types cycle) {
        return store.getSchoolClasses().stream()
                .filter(c -> c.getSchoolLevelRef() != null
                        && c.getSchoolLevelRef().getCycle() == cycle)
                .collect(Collectors.toList());
    }

    public List<SchoolClassDto> findByCycleGroup(IEnumSchoolCycle.Group group) {
        return store.getSchoolClasses().stream()
                .filter(c -> c.getSchoolLevelRef() != null
                        && c.getSchoolLevelRef().getCycle() != null
                        && c.getSchoolLevelRef().getCycle().group() == group)
                .collect(Collectors.toList());
    }

    public List<SchoolClassDto> findByStatus(IEnumClassStatus.Types s) {
        return store.getSchoolClasses().stream()
                .filter(c -> c.getStatus() == s)
                .collect(Collectors.toList());
    }

    public List<SchoolClassDto> findBySection(String s) {
        return store.getSchoolClasses().stream()
                .filter(c -> Objects.equals(c.getSection(), s))
                .collect(Collectors.toList());
    }

    public List<SchoolLevelDto> findAllLevels() {
        return new ArrayList<>(store.getSchoolLevels());
    }

    public List<SchoolYearDto> findAllYears() {
        return new ArrayList<>(store.getSchoolYears());
    }

    public SchoolClassDto duplicate(Long id) {
        SchoolClassDto s = store.findSchoolClass(id)
                .orElseThrow(() -> new NoSuchElementException("Classe non trouvée : " + id));
        return saveInternal(SchoolClassDto.builder()
                .name(s.getName() + " (copie)")
                .section(s.getSection())
                .maxStudents(s.getMaxStudents())
                .schoolLevel(s.getSchoolLevel())
                .schoolYear(s.getSchoolYear())
                .status(IEnumClassStatus.Types.ACTIVE)
                .studentCount(0)
                .build());
    }

    public SchoolClassDto moveToSchoolYear(Long id, String yearCode) {
        SchoolClassDto c = store.findSchoolClass(id)
                .orElseThrow(() -> new NoSuchElementException("Classe non trouvée : " + id));
        c.setSchoolYear(yearCode);
        store.getSchoolYears().stream()
                .filter(y -> y.getCode().equals(yearCode))
                .findFirst()
                .ifPresent(c::setSchoolYearRef);
        return saveInternal(c);
    }

    public SchoolClassDto changeLevel(Long id, String levelCode) {
        SchoolClassDto c = store.findSchoolClass(id)
                .orElseThrow(() -> new NoSuchElementException("Classe non trouvée : " + id));
        c.setSchoolLevel(levelCode);
        store.getSchoolLevels().stream()
                .filter(l -> l.getCode().equals(levelCode))
                .findFirst()
                .ifPresent(c::setSchoolLevelRef);
        return saveInternal(c);
    }

    public SchoolClassDto archive(Long id) {
        SchoolClassDto c = store.findSchoolClass(id).orElseThrow();
        c.setStatus(IEnumClassStatus.Types.ARCHIVED);
        return saveInternal(c);
    }

    public SchoolClassDto graduate(Long id) {
        SchoolClassDto c = store.findSchoolClass(id).orElseThrow();
        c.setStatus(IEnumClassStatus.Types.GRADUATED);
        return saveInternal(c);
    }

    public SchoolClassDto activate(Long id) {
        SchoolClassDto c = store.findSchoolClass(id).orElseThrow();
        c.setStatus(IEnumClassStatus.Types.ACTIVE);
        return saveInternal(c);
    }
}