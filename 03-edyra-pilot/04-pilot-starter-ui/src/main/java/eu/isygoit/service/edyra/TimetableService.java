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
        // Emploi du temps pour la classe 6A (actif)
        Long classId1 = 1L;
        String className1 = "6A";
        TimetableDto tt1 = TimetableDto.builder()
                .id(idGenerator.getAndIncrement())
                .name("Emploi du temps - 6A - 2025-2026")
                .classId(classId1)
                .className(className1)
                .startDate(LocalDate.of(2025, 9, 1))
                .endDate(null)
                .status(TimetableDto.TimetableStatus.ACTIVE)
                .build();

        List<TimetableSlotDto> slots1 = new ArrayList<>();
        slots1.add(createSlot(tt1.getId(), DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 0),
                1L, "Mathématiques", 1L, "Dupont", 1L, "Salle 101"));
        slots1.add(createSlot(tt1.getId(), DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 0),
                2L, "Physique-Chimie", 2L, "Martin", 2L, "Salle 102"));
        slots1.add(createSlot(tt1.getId(), DayOfWeek.TUESDAY, LocalTime.of(10, 0), LocalTime.of(11, 30),
                3L, "Français", 3L, "Lefèvre", 3L, "Salle 103"));
        tt1.setSlots(slots1);
        timetables.add(tt1);

        // Version archivée pour la même classe
        TimetableDto tt1_archived = TimetableDto.builder()
                .id(idGenerator.getAndIncrement())
                .name("Emploi du temps - 6A - 2024-2025")
                .classId(classId1)
                .className(className1)
                .startDate(LocalDate.of(2024, 9, 1))
                .endDate(LocalDate.of(2025, 6, 30))
                .status(TimetableDto.TimetableStatus.ARCHIVED)
                .build();
        List<TimetableSlotDto> slots1_archived = new ArrayList<>();
        slots1_archived.add(createSlot(tt1_archived.getId(), DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 0),
                1L, "Mathématiques", 1L, "Dupont", 1L, "Salle 101"));
        slots1_archived.add(createSlot(tt1_archived.getId(), DayOfWeek.WEDNESDAY, LocalTime.of(14, 0), LocalTime.of(15, 30),
                4L, "Anglais", 4L, "Dubois", 4L, "Salle 104"));
        tt1_archived.setSlots(slots1_archived);
        timetables.add(tt1_archived);

        // Emploi du temps pour la classe 6B (actif)
        Long classId2 = 2L;
        String className2 = "6B";
        TimetableDto tt2 = TimetableDto.builder()
                .id(idGenerator.getAndIncrement())
                .name("Emploi du temps - 6B - 2025-2026")
                .classId(classId2)
                .className(className2)
                .startDate(LocalDate.of(2025, 9, 1))
                .endDate(null)
                .status(TimetableDto.TimetableStatus.ACTIVE)
                .build();
        List<TimetableSlotDto> slots2 = new ArrayList<>();
        slots2.add(createSlot(tt2.getId(), DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 30),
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

    public List<TimetableDto> findByClassId(Long classId) {
        return timetables.stream()
                .filter(t -> t.getClassId().equals(classId))
                .sorted(Comparator.comparing(TimetableDto::getStartDate).reversed())
                .collect(Collectors.toList());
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

    // ─── Gestion des créneaux ─────────────────────────────────────────────

    public TimetableSlotDto addSlot(Long timetableId, TimetableSlotDto slot) {
        Optional<TimetableDto> opt = findById(timetableId);
        if (opt.isPresent()) {
            TimetableDto tt = opt.get();
            if (tt.getEndDate() != null) {
                throw new RuntimeException("Impossible d'ajouter un créneau à un emploi du temps clôturé.");
            }
            slot.setId(slotIdGenerator.getAndIncrement());
            slot.setTimetableId(timetableId);
            tt.getSlots().add(slot);
            return slot;
        }
        throw new RuntimeException("Emploi du temps non trouvé avec l'id : " + timetableId);
    }

    public TimetableSlotDto updateSlot(Long timetableId, TimetableSlotDto slot) {
        Optional<TimetableDto> opt = findById(timetableId);
        if (opt.isPresent()) {
            TimetableDto tt = opt.get();
            if (tt.getEndDate() != null) {
                throw new RuntimeException("Impossible de modifier un créneau d'un emploi du temps clôturé.");
            }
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
            if (tt.getEndDate() != null) {
                throw new RuntimeException("Impossible de supprimer un créneau d'un emploi du temps clôturé.");
            }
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

    // ─── Versionnement ─────────────────────────────────────────────────────

    /**
     * Clôture l'emploi du temps actif et crée une nouvelle version pour la même classe.
     * @param timetableId l'ID de l'emploi du temps à clôturer
     * @param closingDate la date de clôture
     * @return le nouvel emploi du temps créé
     */
    public TimetableDto closeAndCreateNew(Long timetableId, LocalDate closingDate) {
        Optional<TimetableDto> opt = findById(timetableId);
        if (opt.isEmpty()) {
            throw new RuntimeException("Emploi du temps non trouvé avec l'id : " + timetableId);
        }
        TimetableDto oldTt = opt.get();
        if (oldTt.getEndDate() != null) {
            throw new RuntimeException("Cet emploi du temps est déjà clôturé.");
        }

        // Clôturer l'ancien
        oldTt.setEndDate(closingDate);
        oldTt.setStatus(TimetableDto.TimetableStatus.CLOSED);
        save(oldTt);

        // Créer le nouvel emploi du temps
        TimetableDto newTt = TimetableDto.builder()
                .classId(oldTt.getClassId())
                .className(oldTt.getClassName())
                .startDate(closingDate.plusDays(1)) // commence le lendemain
                .endDate(null)
                .status(TimetableDto.TimetableStatus.ACTIVE)
                .name(oldTt.getName() + " (suite)")
                .build();
        newTt = save(newTt); // sauvegarde d'abord pour obtenir son id, utilisé par les créneaux copiés

        // Reprendre tous les créneaux de l'ancienne version dans la nouvelle
        Long newTimetableId = newTt.getId();
        List<TimetableSlotDto> copiedSlots = oldTt.getSlots().stream()
                .map(slot -> copySlotToTimetable(slot, newTimetableId))
                .collect(Collectors.toList());
        newTt.setSlots(copiedSlots);

        return save(newTt);
    }

    /**
     * Duplique un créneau vers une nouvelle version d'emploi du temps : nouvel id
     * (pour ne pas entrer en collision avec le créneau d'origine), rattaché au
     * nouvel emploi du temps, et statut remis à SCHEDULED (on ne reporte pas les
     * annulations/déplacements ponctuels de l'ancienne version).
     */
    private TimetableSlotDto copySlotToTimetable(TimetableSlotDto source, Long newTimetableId) {
        return TimetableSlotDto.builder()
                .id(slotIdGenerator.getAndIncrement())
                .timetableId(newTimetableId)
                .dayOfWeek(source.getDayOfWeek())
                .startTime(source.getStartTime())
                .endTime(source.getEndTime())
                .subjectId(source.getSubjectId())
                .subjectName(source.getSubjectName())
                .teacherId(source.getTeacherId())
                .teacherName(source.getTeacherName())
                .roomId(source.getRoomId())
                .roomName(source.getRoomName())
                .description(source.getDescription())
                .status(TimetableSlotDto.SlotStatus.SCHEDULED)
                .build();
    }
}