package eu.isygoit.service.mock;

import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.dto.data.TimetableMinDto;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.enums.IEnumTimetableStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Thin mock service exposing the store's timetables.
 * <p>
 * Seeding is entirely handled by {@link MockStore#initTimetables()} —
 * this class only routes CRUD calls to that shared state so every
 * mock service sees the same objects.
 */
@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class TimeTableMockService implements TimeTableServiceApi {

    private final MockStore store;

    private TimetableDto saveInternal(TimetableDto d) {
        if (d == null) return null;
        if (d.getId() == null) {
            d.setId(store.timetableIdGen.getAndIncrement());
            if (d.getSlots() == null) d.setSlots(new ArrayList<>());
            store.getTimetables().add(d);
        } else {
            store.findTimetable(d.getId()).ifPresent(existing -> {
                int idx = store.getTimetables().indexOf(existing);
                if (idx >= 0) store.getTimetables().set(idx, d);
            });
        }
        return d;
    }

    // ===== IMappedCrudFetchApi =====
    @Override
    public ResponseEntity<List<TimetableMinDto>> findAllList() {
        return MockResponses.listCast(store.getTimetables());
    }

    @Override
    public ResponseEntity<List<TimetableDto>> findAllListFull() {
        return MockResponses.list(store.getTimetables());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<TimetableMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getTimetables(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<TimetableDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getTimetables(), page, size);
    }

    @Override
    public ResponseEntity<TimetableDto> findById(Long id) {
        return store.findTimetable(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getTimetables().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<TimetableDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getTimetables(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    // ===== IMappedCrudPersistApi =====
    @Override
    public ResponseEntity<TimetableDto> create(TimetableDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<TimetableDto>> createBatch(List<TimetableDto> objects) {
        List<TimetableDto> created = new ArrayList<>();
        for (TimetableDto o : objects) {
            o.setId(null);
            created.add(saveInternal(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<TimetableDto> update(Long id, TimetableDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====
    @Override
    public ResponseEntity<?> delete(Long id) {
        // Delegate to existing cascade logic (removes orphan slots)
        store.getTimetables().removeIf(t -> Objects.equals(t.getId(), id));
        store.getTimetableSlots().removeIf(s -> s.getTimetable() != null
                && store.findTimetable(id).map(tt -> s.getTimetable().equals(tt.getCode())).orElse(false));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        for (Long id : ids) delete(id);
        return MockResponses.noContent();
    }

    // =====================================================================
    // Domain helpers kept from the original mock
    // =====================================================================

    public List<TimetableDto> findByClassCode(String classCode) {
        if (classCode == null) return Collections.emptyList();
        return store.getTimetables().stream()
                .filter(t -> classCode.equals(t.getSchoolClass()))
                .collect(Collectors.toList());
    }

    public TimetableSlotDto addSlot(Long timetableId, TimetableSlotDto s) {
        TimetableDto tt = store.findTimetable(timetableId)
                .orElseThrow(() -> new NoSuchElementException("Emploi du temps non trouvé : " + timetableId));
        s.setId(store.timetableSlotIdGen.getAndIncrement());
        s.setTimetable(tt.getCode());
        if (tt.getSlots() == null) tt.setSlots(new ArrayList<>());
        tt.getSlots().add(s);
        store.getTimetableSlots().add(s);
        return s;
    }

    public TimetableSlotDto updateSlot(Long timetableId, TimetableSlotDto s) {
        TimetableDto tt = store.findTimetable(timetableId)
                .orElseThrow(() -> new NoSuchElementException("Emploi du temps non trouvé : " + timetableId));
        if (tt.getSlots() != null) {
            for (int i = 0; i < tt.getSlots().size(); i++) {
                if (Objects.equals(tt.getSlots().get(i).getId(), s.getId())) {
                    tt.getSlots().set(i, s);
                    store.getTimetableSlots().removeIf(slot -> Objects.equals(slot.getId(), s.getId()));
                    store.getTimetableSlots().add(s);
                    return s;
                }
            }
        }
        throw new NoSuchElementException("Créneau non trouvé : " + s.getId());
    }

    public void deleteSlot(Long timetableId, Long slotId) {
        TimetableDto tt = store.findTimetable(timetableId)
                .orElseThrow(() -> new NoSuchElementException("Emploi du temps non trouvé : " + timetableId));
        if (tt.getSlots() != null) {
            tt.getSlots().removeIf(s -> Objects.equals(s.getId(), slotId));
        }
        store.getTimetableSlots().removeIf(s -> Objects.equals(s.getId(), slotId));
    }

    public List<TimetableSlotDto> getSlotsForDay(Long timetableId, DayOfWeek day) {
        return store.findTimetable(timetableId)
                .map(tt -> tt.getSlots() == null
                        ? Collections.<TimetableSlotDto>emptyList()
                        : tt.getSlots().stream()
                        .filter(s -> s.getDayOfWeek() == day)
                        .sorted(Comparator.comparing(TimetableSlotDto::getStartTime))
                        .collect(Collectors.toList()))
                .orElse(Collections.emptyList());
    }

    public TimetableDto closeAndCreateNew(Long timetableId, LocalDate closingDate) {
        TimetableDto old = store.findTimetable(timetableId)
                .orElseThrow(() -> new NoSuchElementException("Emploi du temps non trouvé : " + timetableId));

        old.setEndDate(closingDate);
        old.setStatus(IEnumTimetableStatus.Types.CLOSED);

        TimetableDto next = TimetableDto.builder()
                .id(store.timetableIdGen.getAndIncrement())
                .code(old.getCode() + "-next")
                .name(old.getName() + " (suite)")
                .schoolClass(old.getSchoolClass())
                .schoolClassName(old.getSchoolClassName())
                .startDate(closingDate.plusDays(1))
                .status(IEnumTimetableStatus.Types.ACTIVE)
                .slots(new ArrayList<>())
                .build();

        if (old.getSlots() != null) {
            for (TimetableSlotDto s : old.getSlots()) {
                TimetableSlotDto copy = TimetableSlotDto.builder()
                        .id(store.timetableSlotIdGen.getAndIncrement())
                        .timetable(next.getCode())
                        .title(s.getTitle())
                        .description(s.getDescription())
                        .owner(s.getOwner())
                        .location(s.getLocation())
                        .subject(s.getSubject())
                        .teacher(s.getTeacher())
                        .room(s.getRoom())
                        .dayOfWeek(s.getDayOfWeek())
                        .startTime(s.getStartTime())
                        .endTime(s.getEndTime())
                        .status(IEnumTimeSlotStatus.Types.SCHEDULED)
                        .build();
                next.getSlots().add(copy);
                store.getTimetableSlots().add(copy);
            }
        }
        store.getTimetables().add(next);
        return next;
    }
}