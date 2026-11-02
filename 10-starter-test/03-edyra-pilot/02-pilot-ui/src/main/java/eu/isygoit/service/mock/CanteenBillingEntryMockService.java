package eu.isygoit.service.mock;

import eu.isygoit.api.CanteenBillingEntryServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.CanteenBillingEntryDto;
import eu.isygoit.dto.data.CanteenBillingEntryMinDto;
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
public class CanteenBillingEntryMockService implements CanteenBillingEntryServiceApi {

    private final MockStore store;

    private CanteenBillingEntryDto saveInternal(CanteenBillingEntryDto dto) {
        if (dto.getId() == null) {
            long id = store.getCanteenBillingEntryIdGen().getAndIncrement();
            dto.setId(id);
            dto.setCode("CBL-MOCK-" + String.format("%06d", id));
            if (dto.getTransactionDate() == null) dto.setTransactionDate(LocalDate.now());
            store.getCanteenBillingEntries().add(dto);
        } else {
            CanteenBillingEntryDto existing = store.findCanteenBillingEntry(dto.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Canteen billing entry not found: " + dto.getId()));
            store.getCanteenBillingEntries()
                    .set(store.getCanteenBillingEntries().indexOf(existing), dto);
        }
        return dto;
    }

    @Override
    public ResponseEntity<List<CanteenBillingEntryMinDto>> findAllList() {
        return MockResponses.listCast(store.getCanteenBillingEntries());
    }

    @Override
    public ResponseEntity<List<CanteenBillingEntryDto>> findAllListFull() {
        return MockResponses.list(store.getCanteenBillingEntries());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<CanteenBillingEntryMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getCanteenBillingEntries(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<CanteenBillingEntryDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getCanteenBillingEntries(), page, size);
    }

    @Override
    public ResponseEntity<CanteenBillingEntryDto> findById(Long id) {
        return store.findCanteenBillingEntry(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getCanteenBillingEntries().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<CanteenBillingEntryDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getCanteenBillingEntries(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    @Override
    public ResponseEntity<CanteenBillingEntryDto> create(CanteenBillingEntryDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<CanteenBillingEntryDto>> createBatch(List<CanteenBillingEntryDto> objects) {
        List<CanteenBillingEntryDto> created = new ArrayList<>();
        for (CanteenBillingEntryDto object : objects) {
            object.setId(null);
            created.add(saveInternal(object));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<CanteenBillingEntryDto> update(Long id, CanteenBillingEntryDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getCanteenBillingEntries().removeIf(item -> Objects.equals(item.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getCanteenBillingEntries().removeIf(item -> ids.contains(item.getId()));
        return MockResponses.noContent();
    }
}
