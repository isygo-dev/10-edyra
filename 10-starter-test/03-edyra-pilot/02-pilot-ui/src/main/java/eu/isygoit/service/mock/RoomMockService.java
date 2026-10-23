package eu.isygoit.service.mock;

import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.dto.data.RoomMinDto;
import eu.isygoit.enums.IEnumRoomStatus;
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
public class RoomMockService implements RoomServiceApi {

    private final MockStore store;

    private RoomDto saveInternal(RoomDto d) {
        if (d.getId() == null) {
            d.setId(store.getRoomIdGen().getAndIncrement());
            if (d.getStatus() == null) d.setStatus(IEnumRoomStatus.Types.AVAILABLE);
            store.getRooms().add(d);
        } else {
            store.findRoom(d.getId()).ifPresent(e ->
                    store.getRooms().set(store.getRooms().indexOf(e), d));
        }
        return d;
    }

    // ===== IMappedCrudFetchApi =====
    @Override
    public ResponseEntity<List<RoomMinDto>> findAllList() {
        return MockResponses.listCast(store.getRooms());
    }

    @Override
    public ResponseEntity<List<RoomDto>> findAllListFull() {
        return MockResponses.list(store.getRooms());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<RoomMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getRooms(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<RoomDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getRooms(), page, size);
    }

    @Override
    public ResponseEntity<RoomDto> findById(Long id) {
        return store.findRoom(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getRooms().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<RoomDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getRooms(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    // ===== IMappedCrudPersistApi =====
    @Override
    public ResponseEntity<RoomDto> create(RoomDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<RoomDto>> createBatch(List<RoomDto> objects) {
        List<RoomDto> created = new ArrayList<>();
        for (RoomDto o : objects) {
            o.setId(null);
            created.add(saveInternal(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<RoomDto> update(Long id, RoomDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====
    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getRooms().removeIf(r -> Objects.equals(r.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getRooms().removeIf(r -> ids.contains(r.getId()));
        return MockResponses.noContent();
    }

    // =====================================================================
    // Domain helpers kept from the original mock
    // =====================================================================

    public RoomDto changeStatus(Long id, IEnumRoomStatus.Types newStatus) {
        RoomDto d = store.findRoom(id)
                .orElseThrow(() -> new NoSuchElementException("Salle non trouvée : " + id));
        d.setStatus(newStatus);
        return saveInternal(d);
    }

    public RoomDto duplicate(Long id) {
        RoomDto src = store.findRoom(id)
                .orElseThrow(() -> new NoSuchElementException("Salle non trouvée : " + id));
        return saveInternal(RoomDto.builder()
                .name(src.getName() + " (copie)")
                .code(src.getCode() + "_copy")
                .type(src.getType())
                .capacity(src.getCapacity())
                .floor(src.getFloor())
                .building(src.getBuilding())
                .description(src.getDescription() + " (copie)")
                .hasProjector(src.getHasProjector())
                .hasWhiteboard(src.getHasWhiteboard())
                .hasWiFi(src.getHasWiFi())
                .status(IEnumRoomStatus.Types.AVAILABLE)
                .build());
    }
}