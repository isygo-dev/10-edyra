package eu.isygoit.service.mock;

import eu.isygoit.api.CalendarEventServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.dto.data.CalendarEventMinDto;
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
public class CalendarMockService implements CalendarEventServiceApi {

    private final MockStore store;

    private List<CalendarEventDto> raw() {
        return new ArrayList<>(store.getCalendarEvents());
    }

    private CalendarEventDto saveInternal(CalendarEventDto dto) {
        if (dto.getId() == null) {
            dto.setId(store.getCalendarEventIdGen().getAndIncrement());
            store.getCalendarEvents().add(dto);
        } else {
            CalendarEventDto existing = store.findCalendarEvent(dto.getId())
                    .orElseThrow(() -> new NoSuchElementException("Event not found: " + dto.getId()));
            store.getCalendarEvents().set(store.getCalendarEvents().indexOf(existing), dto);
        }
        return dto;
    }

    // ===== domain helper =====
    public List<CalendarEventDto> findByMonth(int year, int month) {
        return store.getCalendarEvents().stream()
                .filter(e -> e.getStartTime().getYear() == year
                        && e.getStartTime().getMonthValue() == month)
                .collect(Collectors.toList());
    }

    // ===== IMappedCrudFetchApi =====
    @Override
    public ResponseEntity<List<CalendarEventMinDto>> findAllList() {
        return MockResponses.listCast(raw());
    }

    @Override
    public ResponseEntity<List<CalendarEventDto>> findAllListFull() {
        return MockResponses.list(raw());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<CalendarEventMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(raw(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<CalendarEventDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(raw(), page, size);
    }

    @Override
    public ResponseEntity<CalendarEventDto> findById(Long id) {
        return store.findCalendarEvent(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getCalendarEvents().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<CalendarEventDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(raw(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    // ===== IMappedCrudPersistApi =====
    @Override
    public ResponseEntity<CalendarEventDto> create(CalendarEventDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<CalendarEventDto>> createBatch(List<CalendarEventDto> objects) {
        List<CalendarEventDto> created = new ArrayList<>();
        for (CalendarEventDto o : objects) {
            o.setId(null);
            created.add(saveInternal(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<CalendarEventDto> update(Long id, CalendarEventDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====
    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getCalendarEvents().removeIf(e -> Objects.equals(e.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getCalendarEvents().removeIf(e -> ids.contains(e.getId()));
        return MockResponses.noContent();
    }
}