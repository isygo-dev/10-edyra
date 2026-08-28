package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.dto.data.TimetableSlotDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TimetableService {

    private final List<TimetableDto> timetables = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);
    private final AtomicLong slotIdGenerator = new AtomicLong(1L);

    public TimetableService() {
        initMockData();
    }

    private void initMockData() {
        // Création d'un emploi du temps pour la classe 6A (id=1)
        Long classId = 1L;
        String className = "6A";
        LocalDate weekStart = LocalDate.of(2026, 9, 2); // lundi
        TimetableDto tt = TimetableDto.builder()
                .id(idGenerator.getAndIncrement())
                .name("Emploi du temps - 6A - Semaine du " + weekStart)
                .classId(classId)
                .className(className)
                .weekStartDate(weekStart)
                .weekEndDate(weekStart.plusDays(6))
                .status(TimetableDto.TimetableStatus.PUBLISHED)
                .build();

        // Créneaux
        List<TimetableSlotDto> slots = new ArrayList<>();

        // Lundi 08:00-09:00 Maths - Prof Dupont - Salle 101
        slots.add(createSlot(tt.getId(), DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 0),
                1L, "Mathématiques", 1L, "Dupont", 1L, "Salle 101"));

        // Lundi 09:00-10:00 Physique - Prof Martin - Salle 102
        slots.add(createSlot(tt.getId(), DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 0),
                2L, "Physique-Chimie", 2L, "Martin", 2L, "Salle 102"));

        // Mardi 10:00-11:00 Français - Prof Lefèvre - Salle 103
        slots.add(createSlot(tt.getId(), DayOfWeek.TUESDAY, LocalTime.of(10, 0), LocalTime.of(11, 0),
                3L, "Français", 3L, "Lefèvre", 3L, "Salle 103"));

        // Mercredi 14:00-15:00 Anglais - Prof Dubois - Salle 104
        slots.add(createSlot(tt.getId(), DayOfWeek.WEDNESDAY, LocalTime.of(14, 0), LocalTime.of(15, 0),
                4L, "Anglais", 4L, "Dubois", 4L, "Salle 104"));

        tt.setSlots(slots);
        timetables.add(tt);

        // Ajouter un deuxième emploi du temps pour la classe 6B (id=2)
        Long classId2 = 2L;
        String className2 = "6B";
        TimetableDto tt2 = TimetableDto.builder()
                .id(idGenerator.getAndIncrement())
                .name("Emploi du temps - 6B - Semaine du " + weekStart)
                .classId(classId2)
                .className(className2)
                .weekStartDate(weekStart)
                .weekEndDate(weekStart.plusDays(6))
                .status(TimetableDto.TimetableStatus.DRAFT)
                .build();

        List<TimetableSlotDto> slots2 = new ArrayList<>();
        slots2.add(createSlot(tt2.getId(), DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 0),
                3L, "Français", 3L, "Lefèvre", 3L, "Salle 103"));
        slots2.add(createSlot(tt2.getId(), DayOfWeek.TUESDAY, LocalTime.of(9, 0), LocalTime.of(10, 0),
                1L, "Mathématiques", 1L, "Dupont", 1L, "Salle 101"));
        tt2.setSlots(slots2);
        timetables.add(tt2);
    }

    private TimetableSlotDto createSlot(Long timetableId, DayOfWeek day, LocalTime start, LocalTime end,
                                        Long subjectId, String subjectName,
                                        Long teacherId, String teacherName,
                                        Long roomId, String roomName) {
        return TimetableSlotDto.builder()
                .id(slotIdGenerator.getAndIncrement())
                .timetableId(timetableId)
                .dayOfWeek(day)
                .startTime(start)
                .endTime(end)
                .subjectId(subjectId)
                .subjectName(subjectName)
                .teacherId(teacherId)
                .teacherName(teacherName)
                .roomId(roomId)
                .roomName(roomName)
                .status(TimetableSlotDto.SlotStatus.SCHEDULED)
                .build();
    }

    public List<TimetableDto> findAll() {
        return new ArrayList<>(timetables);
    }

    public Optional<TimetableDto> findById(Long id) {
        return timetables.stream().filter(t -> t.getId().equals(id)).findFirst();
    }

    public Optional<TimetableDto> findByClassId(Long classId) {
        return timetables.stream().filter(t -> t.getClassId().equals(classId)).findFirst();
    }

    public TimetableDto save(TimetableDto dto) {
        if (dto.getId() == null) {
            dto.setId(idGenerator.getAndIncrement());
            timetables.add(dto);
        } else {
            Optional<TimetableDto> existing = findById(dto.getId());
            if (existing.isPresent()) {
                int index = timetables.indexOf(existing.get());
                timetables.set(index, dto);
            } else {
                throw new RuntimeException("Emploi du temps non trouvé avec l'id : " + dto.getId());
            }
        }
        return dto;
    }

    public void deleteById(Long id) {
        timetables.removeIf(t -> t.getId().equals(id));
    }

    // Gestion des créneaux
    public TimetableSlotDto addSlot(Long timetableId, TimetableSlotDto slot) {
        Optional<TimetableDto> opt = findById(timetableId);
        if (opt.isPresent()) {
            TimetableDto tt = opt.get();
            slot.setId(slotIdGenerator.getAndIncrement());
            slot.setTimetableId(timetableId);
            tt.getSlots().add(slot);
            // Mise à jour en base (mock)
            return slot;
        }
        throw new RuntimeException("Emploi du temps non trouvé avec l'id : " + timetableId);
    }

    public TimetableSlotDto updateSlot(Long timetableId, TimetableSlotDto slot) {
        Optional<TimetableDto> opt = findById(timetableId);
        if (opt.isPresent()) {
            TimetableDto tt = opt.get();
            List<TimetableSlotDto> slots = tt.getSlots();
            for (int i = 0; i < slots.size(); i++) {
                if (slots.get(i).getId().equals(slot.getId())) {
                    slots.set(i, slot);
                    return slot;
                }
            }
            throw new RuntimeException("Créneau non trouvé avec l'id : " + slot.getId());
        }
        throw new RuntimeException("Emploi du temps non trouvé avec l'id : " + timetableId);
    }

    public void deleteSlot(Long timetableId, Long slotId) {
        Optional<TimetableDto> opt = findById(timetableId);
        if (opt.isPresent()) {
            TimetableDto tt = opt.get();
            tt.getSlots().removeIf(s -> s.getId().equals(slotId));
        } else {
            throw new RuntimeException("Emploi du temps non trouvé avec l'id : " + timetableId);
        }
    }

    public List<TimetableSlotDto> getSlotsForDay(Long timetableId, DayOfWeek day) {
        Optional<TimetableDto> opt = findById(timetableId);
        if (opt.isPresent()) {
            return opt.get().getSlots().stream()
                    .filter(s -> s.getDayOfWeek() == day)
                    .sorted(Comparator.comparing(TimetableSlotDto::getStartTime))
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}