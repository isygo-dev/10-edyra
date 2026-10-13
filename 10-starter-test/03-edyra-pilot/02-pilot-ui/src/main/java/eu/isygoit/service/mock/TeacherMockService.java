package eu.isygoit.service.mock;

import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.dto.data.TeacherMinDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class TeacherMockService implements TeacherServiceApi {

    private final MockStore store;

    private static void linkStaff(TeacherDto teacher, StaffDto staff) {
        teacher.setStaffRef(staff);
        teacher.setFirstName(staff.getFirstName());
        teacher.setLastName(staff.getLastName());
        teacher.setEmail(staff.getEmail());
        teacher.setPhone(staff.getPhone());
    }

    private TeacherDto saveInternal(TeacherDto d) {
        if (d.getStaff() != null) {
            store.findStaffByCode(d.getStaff()).ifPresent(staff -> linkStaff(d, staff));
        }
        if (d.getId() == null) {
            d.setId(store.getTeacherIdGen().getAndIncrement());
            store.getTeachers().add(d);
        } else {
            store.findTeacher(d.getId()).ifPresent(e ->
                    store.getTeachers().set(store.getTeachers().indexOf(e), d));
        }
        return d;
    }

    // ===== IMappedCrudFetchApi =====
    @Override
    public ResponseEntity<List<TeacherMinDto>> findAllList() {
        return MockResponses.listCast(store.getTeachers());
    }

    @Override
    public ResponseEntity<List<TeacherDto>> findAllListFull() {
        return MockResponses.list(store.getTeachers());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<TeacherMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getTeachers(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<TeacherDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getTeachers(), page, size);
    }

    @Override
    public ResponseEntity<TeacherDto> findById(Long id) {
        return store.findTeacher(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getTeachers().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<TeacherDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getTeachers(), page, size);
    }

    @Override
    public ResponseEntity<Map<String, String>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    // ===== IMappedCrudPersistApi =====
    @Override
    public ResponseEntity<TeacherDto> create(TeacherDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<TeacherDto>> createBatch(List<TeacherDto> objects) {
        List<TeacherDto> created = new ArrayList<>();
        for (TeacherDto o : objects) {
            o.setId(null);
            created.add(saveInternal(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<TeacherDto> update(Long id, TeacherDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====
    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getTeachers().removeIf(t -> Objects.equals(t.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getTeachers().removeIf(t -> ids.contains(t.getId()));
        return MockResponses.noContent();
    }

    // =====================================================================
    // Domain helpers kept from the original mock
    // =====================================================================

    public List<TeacherDto> findByStatus(String s) {
        return store.getTeachers().stream()
                .filter(t -> Objects.equals(t.getStatus(), s))
                .collect(Collectors.toList());
    }

    public List<TeacherDto> search(String query) {
        String lower = query.toLowerCase();
        return store.getTeachers().stream()
                .filter(t -> t.getFirstName().toLowerCase().contains(lower)
                        || t.getLastName().toLowerCase().contains(lower)
                        || t.getEmail().toLowerCase().contains(lower)
                        || t.getSpecialization().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }
}