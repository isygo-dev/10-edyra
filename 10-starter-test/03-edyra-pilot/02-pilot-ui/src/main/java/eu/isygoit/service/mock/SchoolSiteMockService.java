package eu.isygoit.service.mock;

import eu.isygoit.api.SchoolSiteServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.SchoolSiteDto;
import eu.isygoit.dto.data.SchoolSiteMinDto;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Profile("test")
@RequiredArgsConstructor
public class SchoolSiteMockService implements SchoolSiteServiceApi {

    private final MockStore store;

    @Override
    public ResponseEntity<List<SchoolSiteMinDto>> findAllList() {
        return MockResponses.listCast(store.getSchoolSites());
    }

    @Override
    public ResponseEntity<List<SchoolSiteDto>> findAllListFull() {
        return MockResponses.list(store.getSchoolSites());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolSiteMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getSchoolSites(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolSiteDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getSchoolSites(), page, size);
    }

    @Override
    public ResponseEntity<SchoolSiteDto> findById(Long id) {
        return store.getSchoolSites().stream()
                .filter(site -> Objects.equals(site.getId(), id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getSchoolSites().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<SchoolSiteDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getSchoolSites(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    @Override
    public ResponseEntity<SchoolSiteDto> create(SchoolSiteDto object) {
        if (!hasValidTimeZone(object)) {
            return ResponseEntity.badRequest().build();
        }
        object.setId(store.getSchoolSiteIdGen().getAndIncrement());
        object.setCode(String.format("SITE%06d", object.getId()));
        store.getSchoolSites().add(object);
        return MockResponses.created(object);
    }

    @Override
    public ResponseEntity<List<SchoolSiteDto>> createBatch(List<SchoolSiteDto> objects) {
        if (objects.stream().anyMatch(site -> !hasValidTimeZone(site))) {
            return ResponseEntity.badRequest().build();
        }
        List<SchoolSiteDto> created = new ArrayList<>();
        for (SchoolSiteDto object : objects) {
            object.setId(store.getSchoolSiteIdGen().getAndIncrement());
            object.setCode(String.format("SITE%06d", object.getId()));
            store.getSchoolSites().add(object);
            created.add(object);
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<SchoolSiteDto> update(Long id, SchoolSiteDto object) {
        int index = indexOf(id);
        if (index < 0) {
            return ResponseEntity.notFound().build();
        }
        if (!hasValidTimeZone(object)) {
            return ResponseEntity.badRequest().build();
        }
        object.setId(id);
        object.setCode(store.getSchoolSites().get(index).getCode());
        store.getSchoolSites().set(index, object);
        return ResponseEntity.ok(object);
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        SchoolSiteDto site = store.getSchoolSites().stream()
                .filter(candidate -> Objects.equals(candidate.getId(), id))
                .findFirst()
                .orElse(null);
        if (site == null) {
            return ResponseEntity.notFound().build();
        }
        if (isAssigned(site.getCode())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        store.getSchoolSites().remove(site);
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        List<SchoolSiteDto> sites = store.getSchoolSites().stream()
                .filter(site -> ids.contains(site.getId()))
                .toList();
        if (sites.size() != ids.stream().distinct().count()) {
            return ResponseEntity.notFound().build();
        }
        if (sites.stream().anyMatch(site -> isAssigned(site.getCode()))) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        store.getSchoolSites().removeAll(sites);
        return MockResponses.noContent();
    }

    private int indexOf(Long id) {
        for (int i = 0; i < store.getSchoolSites().size(); i++) {
            if (Objects.equals(store.getSchoolSites().get(i).getId(), id)) {
                return i;
            }
        }
        return -1;
    }

    private boolean isAssigned(String siteCode) {
        return store.getRooms().stream().anyMatch(room -> Objects.equals(room.getSite(), siteCode));
    }

    private boolean hasValidTimeZone(SchoolSiteDto site) {
        if (site == null || site.getTimeZone() == null) {
            return false;
        }
        try {
            ZoneId.of(site.getTimeZone());
            return true;
        } catch (DateTimeException exception) {
            return false;
        }
    }
}
