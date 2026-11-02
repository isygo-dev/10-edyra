package eu.isygoit.service.mock;

import eu.isygoit.api.CanteenReservationServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.CanteenReservationDto;
import eu.isygoit.dto.data.CanteenReservationMinDto;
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
public class CanteenReservationMockService implements CanteenReservationServiceApi {

    private final MockStore store;

    private CanteenReservationDto saveInternal(CanteenReservationDto dto) {
        if (dto.getId() == null) {
            long id = store.getCanteenReservationIdGen().getAndIncrement();
            dto.setId(id);
            dto.setCode("CRS-MOCK-" + String.format("%06d", id));
            if (dto.getMealDate() == null) dto.setMealDate(LocalDate.now());
            store.getCanteenReservations().add(dto);
        } else {
            CanteenReservationDto existing = store.findCanteenReservation(dto.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Canteen reservation not found: " + dto.getId()));
            store.getCanteenReservations().set(store.getCanteenReservations().indexOf(existing), dto);
        }
        return dto;
    }

    @Override
    public ResponseEntity<List<CanteenReservationMinDto>> findAllList() {
        return MockResponses.listCast(store.getCanteenReservations());
    }

    @Override
    public ResponseEntity<List<CanteenReservationDto>> findAllListFull() {
        return MockResponses.list(store.getCanteenReservations());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<CanteenReservationMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getCanteenReservations(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<CanteenReservationDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getCanteenReservations(), page, size);
    }

    @Override
    public ResponseEntity<CanteenReservationDto> findById(Long id) {
        return store.findCanteenReservation(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getCanteenReservations().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<CanteenReservationDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getCanteenReservations(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    @Override
    public ResponseEntity<CanteenReservationDto> create(CanteenReservationDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<CanteenReservationDto>> createBatch(List<CanteenReservationDto> objects) {
        List<CanteenReservationDto> created = new ArrayList<>();
        for (CanteenReservationDto object : objects) {
            object.setId(null);
            created.add(saveInternal(object));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<CanteenReservationDto> update(Long id, CanteenReservationDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getCanteenReservations().removeIf(item -> Objects.equals(item.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getCanteenReservations().removeIf(item -> ids.contains(item.getId()));
        return MockResponses.noContent();
    }
}
