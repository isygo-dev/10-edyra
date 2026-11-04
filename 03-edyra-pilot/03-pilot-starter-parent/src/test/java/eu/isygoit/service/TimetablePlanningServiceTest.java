package eu.isygoit.service;

import eu.isygoit.dto.data.TimetableValidationDto;
import eu.isygoit.enums.*;
import eu.isygoit.model.*;
import eu.isygoit.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TimetablePlanningServiceTest {

    private TimeTableRepository timetables;
    private TimeTableSlotRepository slots;
    private TeacherRepository teachers;
    private RoomRepository rooms;
    private SchoolClassRepository schoolClasses;
    private TimetablePlanningService service;

    @BeforeEach
    void setUp() {
        timetables = mock(TimeTableRepository.class);
        slots = mock(TimeTableSlotRepository.class);
        teachers = mock(TeacherRepository.class);
        rooms = mock(RoomRepository.class);
        schoolClasses = mock(SchoolClassRepository.class);
        StudentRepository students = mock(StudentRepository.class);
        TimetableReplacementRequestRepository replacements = mock(TimetableReplacementRequestRepository.class);
        TimetableChangeHistoryRepository history = mock(TimetableChangeHistoryRepository.class);
        service = new TimetablePlanningService(timetables, slots, teachers, rooms, schoolClasses,
                students, replacements, history);

        when(slots.findAllWithTimetableByTenant("school-a")).thenReturn(List.of());
        when(teachers.findScheduleCandidatesByTenant("school-a")).thenReturn(List.of(activeMathTeacher()));
        when(rooms.findScheduleCandidatesByTenant("school-a")).thenReturn(List.of(availableRoom()));
        when(schoolClasses.findByTenantAndCode("school-a", "CLASS-1"))
                .thenReturn(Optional.of(activeClass()));
    }

    @Test
    void overlappingSlotsReportClassTeacherAndRoomConflicts() {
        TimeTable timetable = timetable(slot(1L, "ROOM-1", "TEACHER-1", LocalTime.of(9, 0), LocalTime.of(10, 0)),
                slot(2L, "ROOM-1", "TEACHER-1", LocalTime.of(9, 30), LocalTime.of(10, 30)));

        TimetableValidationDto result = service.validate("school-a", timetable);

        Set<String> conflictTypes = result.getConflicts().stream()
                .map(conflict -> conflict.getType())
                .collect(Collectors.toSet());
        assertFalse(result.isValid());
        assertEquals(Set.of("CLASS", "TEACHER", "ROOM"), conflictTypes);
        assertTrue(result.getConflicts().stream()
                .allMatch(conflict -> conflict.getSlotId() != null
                        && conflict.getConflictingSlotId() != null));
        assertTrue(result.getConflicts().stream()
                .allMatch(conflict -> conflict.getDescription().contains("MONDAY")
                        && conflict.getDescription().contains("09:00")
                        && conflict.getDescription().contains("09:30")
                        && conflict.getDescription().contains(conflict.getResourceCode())));
    }

    @Test
    void nonOverlappingQualifiedResourcesPassValidation() {
        TimeTable timetable = timetable(slot(1L, "ROOM-1", "TEACHER-1", LocalTime.of(9, 0), LocalTime.of(10, 0)),
                slot(2L, "ROOM-1", "TEACHER-1", LocalTime.of(10, 0), LocalTime.of(11, 0)));

        TimetableValidationDto result = service.validate("school-a", timetable);

        assertTrue(result.isValid());
        assertTrue(result.getConflicts().isEmpty());
        assertTrue(result.getCheckedConstraints().stream().anyMatch(rule -> rule.contains("capacity")));
    }

    @Test
    void staffOnLeaveMakesAssignedTeacherUnavailable() {
        Teacher teacher = activeMathTeacher();
        teacher.getStaffRef().setStatus(IEnumStaffStatus.Types.ON_LEAVE);
        when(teachers.findScheduleCandidatesByTenant("school-a")).thenReturn(List.of(teacher));
        TimeTable timetable = timetable(slot(1L, "ROOM-1", "TEACHER-1",
                LocalTime.of(9, 0), LocalTime.of(10, 0)));

        TimetableValidationDto result = service.validate("school-a", timetable);

        assertFalse(result.isValid());
        assertTrue(result.getConflicts().stream()
                .anyMatch(conflict -> "TEACHER_UNAVAILABLE".equals(conflict.getType())));
    }

    @Test
    void replacementCandidatesExcludeStaffOnLeave() {
        Teacher teacher = activeMathTeacher();
        teacher.getStaffRef().setStatus(IEnumStaffStatus.Types.ON_LEAVE);
        when(teachers.findScheduleCandidatesByTenant("school-a")).thenReturn(List.of(teacher));
        TimeTable timetable = timetable(slot(1L, "ROOM-OLD", "TEACHER-OLD",
                LocalTime.of(9, 0), LocalTime.of(10, 0)));
        timetable.setStatus(IEnumTimetableStatus.Types.ACTIVE);
        when(timetables.findByTenantAndIdWithSlots("school-a", timetable.getId()))
                .thenReturn(Optional.of(timetable));

        assertTrue(service.replacementCandidates("school-a", timetable.getId(), 1L).isEmpty());
    }

    @Test
    void recurringSlotsDoNotConflictWhenTheirDateWindowContainsNoMatchingWeekday() {
        TimeTable timetable = timetable(slot(1L, "ROOM-1", "TEACHER-1",
                LocalTime.of(9, 0), LocalTime.of(10, 0)));
        timetable.setStartDate(LocalDate.of(2026, 9, 1));
        timetable.setEndDate(LocalDate.of(2026, 9, 1));

        TimeTable otherTimetable = new TimeTable();
        otherTimetable.setId(9L);
        otherTimetable.setCode("TT-2");
        otherTimetable.setSchoolClass("CLASS-1");
        otherTimetable.setStartDate(LocalDate.of(2026, 9, 1));
        otherTimetable.setEndDate(LocalDate.of(2026, 9, 1));
        otherTimetable.setStatus(IEnumTimetableStatus.Types.ACTIVE);
        TimeTableSlot otherSlot = slot(2L, "ROOM-1", "TEACHER-1",
                LocalTime.of(9, 30), LocalTime.of(10, 30));
        otherSlot.setTimeTableRef(otherTimetable);
        when(slots.findAllWithTimetableByTenant("school-a")).thenReturn(List.of(otherSlot));

        TimetableValidationDto result = service.validate("school-a", timetable);

        assertTrue(result.isValid());
    }

    @Test
    void recurringSlotsConflictWhenTheirDateWindowContainsTheirWeekday() {
        TimeTable timetable = timetable(slot(1L, "ROOM-1", "TEACHER-1",
                LocalTime.of(9, 0), LocalTime.of(10, 0)));
        timetable.setStartDate(LocalDate.of(2026, 9, 7));
        timetable.setEndDate(LocalDate.of(2026, 9, 7));

        TimeTable otherTimetable = new TimeTable();
        otherTimetable.setId(9L);
        otherTimetable.setCode("TT-2");
        otherTimetable.setSchoolClass("CLASS-1");
        otherTimetable.setStartDate(LocalDate.of(2026, 9, 7));
        otherTimetable.setEndDate(LocalDate.of(2026, 9, 7));
        otherTimetable.setStatus(IEnumTimetableStatus.Types.ACTIVE);
        TimeTableSlot otherSlot = slot(2L, "ROOM-1", "TEACHER-1",
                LocalTime.of(9, 30), LocalTime.of(10, 30));
        otherSlot.setTimeTableRef(otherTimetable);
        when(slots.findAllWithTimetableByTenant("school-a")).thenReturn(List.of(otherSlot));

        TimetableValidationDto result = service.validate("school-a", timetable);

        assertFalse(result.isValid());
        assertTrue(result.getConflicts().stream()
                .anyMatch(conflict -> "CLASS".equals(conflict.getType())));
    }

    private TimeTable timetable(TimeTableSlot... timetableSlots) {
        TimeTable timetable = new TimeTable();
        timetable.setId(8L);
        timetable.setCode("TT-1");
        timetable.setSchoolClass("CLASS-1");
        timetable.setStartDate(LocalDate.of(2026, 9, 1));
        timetable.setStatus(IEnumTimetableStatus.Types.DRAFT);
        timetable.setSlots(List.of(timetableSlots));
        return timetable;
    }

    private TimeTableSlot slot(Long id, String roomCode, String teacherCode,
                               LocalTime start, LocalTime end) {
        TimeTableSlot slot = new TimeTableSlot();
        slot.setId(id);
        slot.setDayOfWeek(DayOfWeek.MONDAY);
        slot.setStartTime(start);
        slot.setEndTime(end);
        slot.setStatus(IEnumTimeSlotStatus.Types.SCHEDULED);
        slot.setSubject("MATH");
        slot.setTeacher(teacherCode);
        slot.setRoom(roomCode);
        return slot;
    }

    private Teacher activeMathTeacher() {
        Staff staff = new Staff();
        staff.setStatus(IEnumStaffStatus.Types.ACTIVE);
        staff.setMainSubject("MATH");
        Teacher teacher = new Teacher();
        teacher.setCode("TEACHER-1");
        teacher.setStatus(IEnumTeacherStatus.Types.ACTIVE);
        teacher.setStaffRef(staff);
        return teacher;
    }

    private Room availableRoom() {
        Room room = new Room();
        room.setCode("ROOM-1");
        room.setStatus(IEnumRoomStatus.Types.AVAILABLE);
        room.setCapacity(24);
        return room;
    }

    private SchoolClass activeClass() {
        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setCode("CLASS-1");
        schoolClass.setStatus(IEnumClassStatus.Types.ACTIVE);
        schoolClass.setMaxStudents(20);
        return schoolClass;
    }
}
