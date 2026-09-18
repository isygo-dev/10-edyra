package eu.isygoit.edyra.mock;

import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.enums.IEnumTimetableStatus;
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
public class TimeTableMockService {

    private final List<TimetableDto> timetables = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);
    private final AtomicLong slotIdGenerator = new AtomicLong(1L);

    public TimeTableMockService() {
        initMockData();
    }

    private void initMockData() {
        // ─── Helper to create a slot ────────────────────────────────────────────
        // We'll use the generator for slot IDs; we set the generator to start at 1L.
        // We'll define a method inside initMockData for clarity (or use the existing createSlot method).

        // ─── Timetable 1: 6A (classId=1) – ACTIVE, full week ──────────────────
        TimetableDto tt1 = TimetableDto.builder()
                .id(1L)
                .name("Emploi du temps - 6A - 2025-2026")
                .classId(1L)
                .className("6A")
                .startDate(LocalDate.of(2025, 9, 1))
                .endDate(null)
                .status(IEnumTimetableStatus.Types.ACTIVE)
                .build();

        List<TimetableSlotDto> slots1 = new ArrayList<>();
        // Monday
        slots1.add(createSlot(1L, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 0),
                1L, "Mathématiques", 1L, "Jean Dupont", 1L, "Salle 101"));
        slots1.add(createSlot(1L, DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 0),
                2L, "Physique-Chimie", 4L, "Sophie Dubois", 2L, "Salle 102"));
        slots1.add(createSlot(1L, DayOfWeek.MONDAY, LocalTime.of(10, 15), LocalTime.of(11, 15),
                6L, "Histoire-Géographie", 5L, "Nicolas Lefèvre", 7L, "Salle 201"));
        slots1.add(createSlot(1L, DayOfWeek.MONDAY, LocalTime.of(11, 15), LocalTime.of(12, 15),
                3L, "Français", 2L, "Marie Martin", 3L, "Amphithéâtre A"));
        slots1.add(createSlot(1L, DayOfWeek.MONDAY, LocalTime.of(14, 0), LocalTime.of(15, 0),
                5L, "EPS", 7L, "Thomas Moreau", 5L, "Salle info 1"));
        slots1.add(createSlot(1L, DayOfWeek.MONDAY, LocalTime.of(15, 0), LocalTime.of(16, 0),
                7L, "Espagnol", 8L, "Julie Petit", 10L, "Salle 203"));

        // Tuesday
        slots1.add(createSlot(1L, DayOfWeek.TUESDAY, LocalTime.of(8, 0), LocalTime.of(9, 0),
                3L, "Français", 2L, "Marie Martin", 3L, "Amphithéâtre A"));
        slots1.add(createSlot(1L, DayOfWeek.TUESDAY, LocalTime.of(9, 0), LocalTime.of(10, 0),
                1L, "Mathématiques", 1L, "Jean Dupont", 1L, "Salle 101"));
        slots1.add(createSlot(1L, DayOfWeek.TUESDAY, LocalTime.of(10, 15), LocalTime.of(11, 15),
                4L, "Anglais", 6L, "Isabelle Rousseau", 7L, "Salle 201"));
        slots1.add(createSlot(1L, DayOfWeek.TUESDAY, LocalTime.of(11, 15), LocalTime.of(12, 15),
                8L, "SVT", 3L, "Pierre Bernard", 4L, "Labo Chimie"));
        slots1.add(createSlot(1L, DayOfWeek.TUESDAY, LocalTime.of(14, 0), LocalTime.of(15, 0),
                2L, "Physique-Chimie", 4L, "Sophie Dubois", 2L, "Salle 102"));

        // Wednesday (morning only in France for collège?)
        slots1.add(createSlot(1L, DayOfWeek.WEDNESDAY, LocalTime.of(8, 0), LocalTime.of(9, 0),
                5L, "EPS", 7L, "Thomas Moreau", 5L, "Salle info 1"));
        slots1.add(createSlot(1L, DayOfWeek.WEDNESDAY, LocalTime.of(9, 0), LocalTime.of(10, 0),
                1L, "Mathématiques", 1L, "Jean Dupont", 1L, "Salle 101"));
        slots1.add(createSlot(1L, DayOfWeek.WEDNESDAY, LocalTime.of(10, 15), LocalTime.of(11, 15),
                6L, "Histoire-Géographie", 5L, "Nicolas Lefèvre", 7L, "Salle 201"));

        // Thursday
        slots1.add(createSlot(1L, DayOfWeek.THURSDAY, LocalTime.of(8, 0), LocalTime.of(9, 0),
                4L, "Anglais", 6L, "Isabelle Rousseau", 7L, "Salle 201"));
        slots1.add(createSlot(1L, DayOfWeek.THURSDAY, LocalTime.of(9, 0), LocalTime.of(10, 0),
                2L, "Physique-Chimie", 4L, "Sophie Dubois", 2L, "Salle 102"));
        slots1.add(createSlot(1L, DayOfWeek.THURSDAY, LocalTime.of(10, 15), LocalTime.of(11, 15),
                3L, "Français", 2L, "Marie Martin", 3L, "Amphithéâtre A"));
        slots1.add(createSlot(1L, DayOfWeek.THURSDAY, LocalTime.of(11, 15), LocalTime.of(12, 15),
                8L, "SVT", 3L, "Pierre Bernard", 4L, "Labo Chimie"));
        slots1.add(createSlot(1L, DayOfWeek.THURSDAY, LocalTime.of(14, 0), LocalTime.of(15, 0),
                7L, "Espagnol", 8L, "Julie Petit", 10L, "Salle 203"));

        // Friday
        slots1.add(createSlot(1L, DayOfWeek.FRIDAY, LocalTime.of(8, 0), LocalTime.of(9, 0),
                1L, "Mathématiques", 1L, "Jean Dupont", 1L, "Salle 101"));
        slots1.add(createSlot(1L, DayOfWeek.FRIDAY, LocalTime.of(9, 0), LocalTime.of(10, 0),
                6L, "Histoire-Géographie", 5L, "Nicolas Lefèvre", 7L, "Salle 201"));
        slots1.add(createSlot(1L, DayOfWeek.FRIDAY, LocalTime.of(10, 15), LocalTime.of(11, 15),
                5L, "EPS", 7L, "Thomas Moreau", 5L, "Salle info 1"));
        slots1.add(createSlot(1L, DayOfWeek.FRIDAY, LocalTime.of(11, 15), LocalTime.of(12, 15),
                4L, "Anglais", 6L, "Isabelle Rousseau", 7L, "Salle 201"));

        tt1.setSlots(slots1);
        timetables.add(tt1);

        // ─── Timetable 2: 6A – ARCHIVED (2024-2025) with fewer slots ──────────
        TimetableDto tt2 = TimetableDto.builder()
                .id(2L)
                .name("Emploi du temps - 6A - 2024-2025")
                .classId(1L)
                .className("6A")
                .startDate(LocalDate.of(2024, 9, 1))
                .endDate(LocalDate.of(2025, 6, 30))
                .status(IEnumTimetableStatus.Types.ARCHIVED)
                .build();

        List<TimetableSlotDto> slots2 = new ArrayList<>();
        slots2.add(createSlot(2L, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 0),
                1L, "Mathématiques", 1L, "Jean Dupont", 1L, "Salle 101"));
        slots2.add(createSlot(2L, DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(10, 0),
                2L, "Physique-Chimie", 4L, "Sophie Dubois", 2L, "Salle 102"));
        slots2.add(createSlot(2L, DayOfWeek.WEDNESDAY, LocalTime.of(14, 0), LocalTime.of(15, 30),
                4L, "Anglais", 6L, "Isabelle Rousseau", 4L, "Salle 103"));
        slots2.add(createSlot(2L, DayOfWeek.THURSDAY, LocalTime.of(10, 0), LocalTime.of(11, 0),
                2L, "Physique-Chimie", 4L, "Sophie Dubois", 2L, "Salle 102"));
        // Add a few more to make it realistic but shorter
        slots2.add(createSlot(2L, DayOfWeek.TUESDAY, LocalTime.of(8, 0), LocalTime.of(9, 0),
                3L, "Français", 2L, "Marie Martin", 3L, "Amphithéâtre A"));
        slots2.add(createSlot(2L, DayOfWeek.FRIDAY, LocalTime.of(10, 0), LocalTime.of(11, 0),
                5L, "EPS", 7L, "Thomas Moreau", 5L, "Salle info 1"));
        tt2.setSlots(slots2);
        timetables.add(tt2);

        // ─── Timetable 3: 3A (classId=7) – ACTIVE, full week ──────────────────
        TimetableDto tt3 = TimetableDto.builder()
                .id(3L)
                .name("Emploi du temps - 3A - 2025-2026")
                .classId(7L)
                .className("3A")
                .startDate(LocalDate.of(2025, 9, 1))
                .endDate(null)
                .status(IEnumTimetableStatus.Types.ACTIVE)
                .build();

        List<TimetableSlotDto> slots3 = new ArrayList<>();
        // Monday
        slots3.add(createSlot(3L, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 30),
                1L, "Mathématiques", 1L, "Jean Dupont", 1L, "Salle 101"));
        slots3.add(createSlot(3L, DayOfWeek.MONDAY, LocalTime.of(9, 45), LocalTime.of(10, 45),
                3L, "Français", 2L, "Marie Martin", 3L, "Amphithéâtre A"));
        slots3.add(createSlot(3L, DayOfWeek.MONDAY, LocalTime.of(11, 0), LocalTime.of(12, 0),
                6L, "Histoire-Géographie", 5L, "Nicolas Lefèvre", 7L, "Salle 201"));
        slots3.add(createSlot(3L, DayOfWeek.MONDAY, LocalTime.of(14, 0), LocalTime.of(15, 0),
                8L, "SVT", 3L, "Pierre Bernard", 4L, "Labo Chimie"));
        slots3.add(createSlot(3L, DayOfWeek.MONDAY, LocalTime.of(15, 0), LocalTime.of(16, 0),
                4L, "Anglais", 6L, "Isabelle Rousseau", 7L, "Salle 201"));

        // Tuesday
        slots3.add(createSlot(3L, DayOfWeek.TUESDAY, LocalTime.of(8, 0), LocalTime.of(9, 0),
                2L, "Physique-Chimie", 4L, "Sophie Dubois", 2L, "Salle 102"));
        slots3.add(createSlot(3L, DayOfWeek.TUESDAY, LocalTime.of(9, 0), LocalTime.of(10, 0),
                5L, "EPS", 7L, "Thomas Moreau", 5L, "Salle info 1"));
        slots3.add(createSlot(3L, DayOfWeek.TUESDAY, LocalTime.of(10, 15), LocalTime.of(11, 15),
                1L, "Mathématiques", 1L, "Jean Dupont", 1L, "Salle 101"));
        slots3.add(createSlot(3L, DayOfWeek.TUESDAY, LocalTime.of(11, 15), LocalTime.of(12, 15),
                3L, "Français", 2L, "Marie Martin", 3L, "Amphithéâtre A"));
        slots3.add(createSlot(3L, DayOfWeek.TUESDAY, LocalTime.of(14, 0), LocalTime.of(15, 0),
                7L, "Espagnol", 8L, "Julie Petit", 10L, "Salle 203"));

        // Wednesday
        slots3.add(createSlot(3L, DayOfWeek.WEDNESDAY, LocalTime.of(8, 0), LocalTime.of(9, 0),
                6L, "Histoire-Géographie", 5L, "Nicolas Lefèvre", 7L, "Salle 201"));
        slots3.add(createSlot(3L, DayOfWeek.WEDNESDAY, LocalTime.of(9, 0), LocalTime.of(10, 0),
                4L, "Anglais", 6L, "Isabelle Rousseau", 7L, "Salle 201"));
        slots3.add(createSlot(3L, DayOfWeek.WEDNESDAY, LocalTime.of(10, 15), LocalTime.of(11, 15),
                8L, "SVT", 3L, "Pierre Bernard", 4L, "Labo Chimie"));

        // Thursday
        slots3.add(createSlot(3L, DayOfWeek.THURSDAY, LocalTime.of(8, 0), LocalTime.of(9, 0),
                1L, "Mathématiques", 1L, "Jean Dupont", 1L, "Salle 101"));
        slots3.add(createSlot(3L, DayOfWeek.THURSDAY, LocalTime.of(9, 0), LocalTime.of(10, 0),
                3L, "Français", 2L, "Marie Martin", 3L, "Amphithéâtre A"));
        slots3.add(createSlot(3L, DayOfWeek.THURSDAY, LocalTime.of(10, 15), LocalTime.of(11, 15),
                2L, "Physique-Chimie", 4L, "Sophie Dubois", 2L, "Salle 102"));
        slots3.add(createSlot(3L, DayOfWeek.THURSDAY, LocalTime.of(11, 15), LocalTime.of(12, 15),
                5L, "EPS", 7L, "Thomas Moreau", 5L, "Salle info 1"));
        slots3.add(createSlot(3L, DayOfWeek.THURSDAY, LocalTime.of(14, 0), LocalTime.of(15, 0),
                7L, "Espagnol", 8L, "Julie Petit", 10L, "Salle 203"));

        // Friday
        slots3.add(createSlot(3L, DayOfWeek.FRIDAY, LocalTime.of(8, 0), LocalTime.of(9, 0),
                6L, "Histoire-Géographie", 5L, "Nicolas Lefèvre", 7L, "Salle 201"));
        slots3.add(createSlot(3L, DayOfWeek.FRIDAY, LocalTime.of(9, 0), LocalTime.of(10, 0),
                4L, "Anglais", 6L, "Isabelle Rousseau", 7L, "Salle 201"));
        slots3.add(createSlot(3L, DayOfWeek.FRIDAY, LocalTime.of(10, 15), LocalTime.of(11, 15),
                1L, "Mathématiques", 1L, "Jean Dupont", 1L, "Salle 101"));
        slots3.add(createSlot(3L, DayOfWeek.FRIDAY, LocalTime.of(11, 15), LocalTime.of(12, 15),
                8L, "SVT", 3L, "Pierre Bernard", 4L, "Labo Chimie"));

        tt3.setSlots(slots3);
        timetables.add(tt3);

        // ─── Timetable 4: Seconde 1 (classId=4) – ACTIVE, with some double periods ──
        TimetableDto tt4 = TimetableDto.builder()
                .id(4L)
                .name("Emploi du temps - Seconde 1 - 2025-2026")
                .classId(4L)
                .className("Seconde 1")
                .startDate(LocalDate.of(2025, 9, 1))
                .endDate(null)
                .status(IEnumTimetableStatus.Types.ACTIVE)
                .build();

        List<TimetableSlotDto> slots4 = new ArrayList<>();
        // Monday
        slots4.add(createSlot(4L, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 30),
                1L, "Mathématiques", 1L, "Jean Dupont", 1L, "Salle 101"));
        slots4.add(createSlot(4L, DayOfWeek.MONDAY, LocalTime.of(9, 45), LocalTime.of(11, 15),
                2L, "Physique-Chimie", 4L, "Sophie Dubois", 2L, "Salle 102"));
        slots4.add(createSlot(4L, DayOfWeek.MONDAY, LocalTime.of(11, 30), LocalTime.of(12, 30),
                3L, "Français", 2L, "Marie Martin", 3L, "Amphithéâtre A"));
        slots4.add(createSlot(4L, DayOfWeek.MONDAY, LocalTime.of(14, 0), LocalTime.of(15, 0),
                6L, "Histoire-Géographie", 5L, "Nicolas Lefèvre", 7L, "Salle 201"));

        // Tuesday
        slots4.add(createSlot(4L, DayOfWeek.TUESDAY, LocalTime.of(8, 0), LocalTime.of(9, 0),
                4L, "Anglais", 6L, "Isabelle Rousseau", 7L, "Salle 201"));
        slots4.add(createSlot(4L, DayOfWeek.TUESDAY, LocalTime.of(9, 0), LocalTime.of(10, 0),
                5L, "EPS", 7L, "Thomas Moreau", 5L, "Salle info 1"));
        slots4.add(createSlot(4L, DayOfWeek.TUESDAY, LocalTime.of(10, 15), LocalTime.of(11, 15),
                8L, "SVT", 3L, "Pierre Bernard", 4L, "Labo Chimie"));
        slots4.add(createSlot(4L, DayOfWeek.TUESDAY, LocalTime.of(11, 15), LocalTime.of(12, 15),
                1L, "Mathématiques", 1L, "Jean Dupont", 1L, "Salle 101"));

        // Wednesday
        slots4.add(createSlot(4L, DayOfWeek.WEDNESDAY, LocalTime.of(8, 0), LocalTime.of(9, 0),
                3L, "Français", 2L, "Marie Martin", 3L, "Amphithéâtre A"));
        slots4.add(createSlot(4L, DayOfWeek.WEDNESDAY, LocalTime.of(9, 0), LocalTime.of(10, 0),
                6L, "Histoire-Géographie", 5L, "Nicolas Lefèvre", 7L, "Salle 201"));
        slots4.add(createSlot(4L, DayOfWeek.WEDNESDAY, LocalTime.of(10, 15), LocalTime.of(11, 15),
                7L, "Espagnol", 8L, "Julie Petit", 10L, "Salle 203"));

        // Thursday
        slots4.add(createSlot(4L, DayOfWeek.THURSDAY, LocalTime.of(8, 0), LocalTime.of(9, 30),
                2L, "Physique-Chimie", 4L, "Sophie Dubois", 2L, "Salle 102"));
        slots4.add(createSlot(4L, DayOfWeek.THURSDAY, LocalTime.of(9, 45), LocalTime.of(10, 45),
                4L, "Anglais", 6L, "Isabelle Rousseau", 7L, "Salle 201"));
        slots4.add(createSlot(4L, DayOfWeek.THURSDAY, LocalTime.of(11, 0), LocalTime.of(12, 0),
                1L, "Mathématiques", 1L, "Jean Dupont", 1L, "Salle 101"));
        slots4.add(createSlot(4L, DayOfWeek.THURSDAY, LocalTime.of(14, 0), LocalTime.of(15, 0),
                5L, "EPS", 7L, "Thomas Moreau", 5L, "Salle info 1"));

        // Friday
        slots4.add(createSlot(4L, DayOfWeek.FRIDAY, LocalTime.of(8, 0), LocalTime.of(9, 0),
                3L, "Français", 2L, "Marie Martin", 3L, "Amphithéâtre A"));
        slots4.add(createSlot(4L, DayOfWeek.FRIDAY, LocalTime.of(9, 0), LocalTime.of(10, 0),
                8L, "SVT", 3L, "Pierre Bernard", 4L, "Labo Chimie"));
        slots4.add(createSlot(4L, DayOfWeek.FRIDAY, LocalTime.of(10, 15), LocalTime.of(11, 15),
                6L, "Histoire-Géographie", 5L, "Nicolas Lefèvre", 7L, "Salle 201"));
        slots4.add(createSlot(4L, DayOfWeek.FRIDAY, LocalTime.of(11, 15), LocalTime.of(12, 15),
                7L, "Espagnol", 8L, "Julie Petit", 10L, "Salle 203"));

        tt4.setSlots(slots4);
        timetables.add(tt4);

        // ─── Timetable 5: CM2 A (classId=12) – ACTIVE, primary school schedule ──
        TimetableDto tt5 = TimetableDto.builder()
                .id(5L)
                .name("Emploi du temps - CM2 A - 2025-2026")
                .classId(12L)
                .className("CM2 A")
                .startDate(LocalDate.of(2025, 9, 1))
                .endDate(null)
                .status(IEnumTimetableStatus.Types.ACTIVE)
                .build();

        List<TimetableSlotDto> slots5 = new ArrayList<>();
        // Monday
        slots5.add(createSlot(5L, DayOfWeek.MONDAY, LocalTime.of(8, 30), LocalTime.of(9, 30),
                3L, "Français", 2L, "Marie Martin", 3L, "Amphithéâtre A"));
        slots5.add(createSlot(5L, DayOfWeek.MONDAY, LocalTime.of(9, 45), LocalTime.of(10, 45),
                1L, "Mathématiques", 1L, "Jean Dupont", 1L, "Salle 101"));
        slots5.add(createSlot(5L, DayOfWeek.MONDAY, LocalTime.of(11, 0), LocalTime.of(12, 0),
                10L, "Arts plastiques", 10L, "Antoine Simon", 11L, "Salle 204"));
        slots5.add(createSlot(5L, DayOfWeek.MONDAY, LocalTime.of(14, 0), LocalTime.of(15, 0),
                5L, "EPS", 7L, "Thomas Moreau", 5L, "Salle info 1"));

        // Tuesday
        slots5.add(createSlot(5L, DayOfWeek.TUESDAY, LocalTime.of(8, 30), LocalTime.of(9, 30),
                1L, "Mathématiques", 1L, "Jean Dupont", 1L, "Salle 101"));
        slots5.add(createSlot(5L, DayOfWeek.TUESDAY, LocalTime.of(9, 45), LocalTime.of(10, 45),
                6L, "Histoire-Géographie", 5L, "Nicolas Lefèvre", 7L, "Salle 201"));
        slots5.add(createSlot(5L, DayOfWeek.TUESDAY, LocalTime.of(11, 0), LocalTime.of(12, 0),
                4L, "Anglais", 6L, "Isabelle Rousseau", 7L, "Salle 201"));

        // Wednesday
        slots5.add(createSlot(5L, DayOfWeek.WEDNESDAY, LocalTime.of(8, 30), LocalTime.of(9, 30),
                3L, "Français", 2L, "Marie Martin", 3L, "Amphithéâtre A"));
        slots5.add(createSlot(5L, DayOfWeek.WEDNESDAY, LocalTime.of(9, 45), LocalTime.of(10, 45),
                5L, "EPS", 7L, "Thomas Moreau", 5L, "Salle info 1"));

        // Thursday
        slots5.add(createSlot(5L, DayOfWeek.THURSDAY, LocalTime.of(8, 30), LocalTime.of(9, 30),
                1L, "Mathématiques", 1L, "Jean Dupont", 1L, "Salle 101"));
        slots5.add(createSlot(5L, DayOfWeek.THURSDAY, LocalTime.of(9, 45), LocalTime.of(10, 45),
                8L, "SVT", 3L, "Pierre Bernard", 4L, "Labo Chimie"));
        slots5.add(createSlot(5L, DayOfWeek.THURSDAY, LocalTime.of(11, 0), LocalTime.of(12, 0),
                10L, "Arts plastiques", 10L, "Antoine Simon", 11L, "Salle 204"));

        // Friday
        slots5.add(createSlot(5L, DayOfWeek.FRIDAY, LocalTime.of(8, 30), LocalTime.of(9, 30),
                4L, "Anglais", 6L, "Isabelle Rousseau", 7L, "Salle 201"));
        slots5.add(createSlot(5L, DayOfWeek.FRIDAY, LocalTime.of(9, 45), LocalTime.of(10, 45),
                6L, "Histoire-Géographie", 5L, "Nicolas Lefèvre", 7L, "Salle 201"));
        slots5.add(createSlot(5L, DayOfWeek.FRIDAY, LocalTime.of(11, 0), LocalTime.of(12, 0),
                3L, "Français", 2L, "Marie Martin", 3L, "Amphithéâtre A"));

        tt5.setSlots(slots5);
        timetables.add(tt5);

        // ─── Set generators ──────────────────────────────────────────────────────
        // We manually set slot IDs using the generator; we need to know the next value.
        // Since we used createSlot which uses slotIdGenerator, we need to ensure it starts from a high number.
        // We'll set it after init.
        idGenerator.set(6L);
        slotIdGenerator.set(100L); // start after all manually created slots (we created ~50 slots, so 100 is safe)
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
                .description(subjectName)
                .teacherId(teacherId)
                .owner(teacherName)
                .roomId(roomId)
                .location(roomName)
                .status(IEnumTimeSlotStatus.Types.SCHEDULED)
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
     *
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
        oldTt.setStatus(IEnumTimetableStatus.Types.CLOSED);
        save(oldTt);

        // Créer le nouvel emploi du temps
        TimetableDto newTt = TimetableDto.builder()
                .classId(oldTt.getClassId())
                .className(oldTt.getClassName())
                .startDate(closingDate.plusDays(1)) // commence le lendemain
                .endDate(null)
                .status(IEnumTimetableStatus.Types.ACTIVE)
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
                .description(source.getDescription())
                .teacherId(source.getTeacherId())
                .owner(source.getOwner())
                .roomId(source.getRoomId())
                .location(source.getLocation())
                .description(source.getDescription())
                .status(IEnumTimeSlotStatus.Types.SCHEDULED)
                .build();
    }
}