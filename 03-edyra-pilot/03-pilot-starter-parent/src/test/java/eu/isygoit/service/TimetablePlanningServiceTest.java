package eu.isygoit.service;

import eu.isygoit.dto.data.TimetableValidationDto;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.enums.IEnumTimetableStatus;
import eu.isygoit.model.Room;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.model.Staff;
import eu.isygoit.model.Teacher;
import eu.isygoit.model.TimeTable;
import eu.isygoit.model.TimeTableSlot;
import eu.isygoit.repository.RoomRepository;
import eu.isygoit.repository.SchoolClassRepository;
import eu.isygoit.repository.StudentRepository;
import eu.isygoit.repository.TeacherRepository;
import eu.isygoit.repository.TimeTableRepository;
import eu.isygoit.repository.TimeTableSlotRepository;
import eu.isygoit.repository.TimetableChangeHistoryRepository;
import eu.isygoit.repository.TimetableReplacementRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TimetablePlanningServiceTest {

    private TimeTableSlotRepository slots;
    private TeacherRepository teachers;
    private RoomRepository rooms;
    private SchoolClassRepository schoolClasses;
    private TimetablePlanningService service;

    @BeforeEach
    void setUp() {
        TimeTableRepository timetables = mock(TimeTableRepository.class);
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
    }

    @Test
    void nonOverlappingQualifiedResourcesPassValidation() {
        TimeTable timetable = timetable(slot(1L, "ROOM-1", "TEACHER-1", LocalTime.of(9, 0), LocalTime.of(10, 0)),
                slot(2L, "ROOM-1", "TEACHER-1", LocalTime.of(10, 0), LocalTime.of(11, 0)));

        TimetableValidationDto result = service.validate("school-a", timetable);

        assertTrue(result.isValid());
        assertTrue(result.getConflicts().isEmpty());
        assertTrue(result.getCheckedConstraints().stream().anyMatch(rule -> rule.contains("large enough")));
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
