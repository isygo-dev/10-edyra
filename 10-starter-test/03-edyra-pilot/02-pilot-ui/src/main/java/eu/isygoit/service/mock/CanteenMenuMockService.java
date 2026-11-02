package eu.isygoit.service.mock;

import eu.isygoit.api.CanteenMenuServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.CanteenMenuDto;
import eu.isygoit.dto.data.CanteenMenuMinDto;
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
public class CanteenMenuMockService implements CanteenMenuServiceApi {

    private final MockStore store;

    private CanteenMenuDto saveInternal(CanteenMenuDto dto) {
        if (dto.getId() == null) {
            long id = store.getCanteenMenuIdGen().getAndIncrement();
            dto.setId(id);
            dto.setCode("CMN-MOCK-" + String.format("%06d", id));
            if (dto.getMealDate() == null) dto.setMealDate(LocalDate.now());
            store.getCanteenMenus().add(dto);
        } else {
            CanteenMenuDto existing = store.findCanteenMenu(dto.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Canteen menu not found: " + dto.getId()));
            store.getCanteenMenus().set(store.getCanteenMenus().indexOf(existing), dto);
        }
        return dto;
    }

    @Override
    public ResponseEntity<List<CanteenMenuMinDto>> findAllList() {
        return MockResponses.listCast(store.getCanteenMenus());
    }

    @Override
    public ResponseEntity<List<CanteenMenuDto>> findAllListFull() {
        return MockResponses.list(store.getCanteenMenus());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<CanteenMenuMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getCanteenMenus(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<CanteenMenuDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getCanteenMenus(), page, size);
    }

    @Override
    public ResponseEntity<CanteenMenuDto> findById(Long id) {
        return store.findCanteenMenu(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getCanteenMenus().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<CanteenMenuDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getCanteenMenus(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    @Override
    public ResponseEntity<CanteenMenuDto> create(CanteenMenuDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<CanteenMenuDto>> createBatch(List<CanteenMenuDto> objects) {
        List<CanteenMenuDto> created = new ArrayList<>();
        for (CanteenMenuDto object : objects) {
            object.setId(null);
            created.add(saveInternal(object));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<CanteenMenuDto> update(Long id, CanteenMenuDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getCanteenMenus().removeIf(item -> Objects.equals(item.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getCanteenMenus().removeIf(item -> ids.contains(item.getId()));
        return MockResponses.noContent();
    }
}
