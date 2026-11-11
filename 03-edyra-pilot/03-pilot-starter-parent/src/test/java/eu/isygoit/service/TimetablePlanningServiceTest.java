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
    private TeachingRequirementRepository requirements;
    private TeachingGroupRepository groups;
    private TeacherPlanningProfileRepository profiles;
    private TimetablePlanningService service;

    @BeforeEach
    void setUp() {
        timetables = mock(TimeTableRepository.class);
        slots = mock(TimeTableSlotRepository.class);
        teachers = mock(TeacherRepository.class);
        rooms = mock(RoomRepository.class);
        schoolClasses = mock(SchoolClassRepository.class);
        StudentRepository students = mock(StudentRepository.class);
        requirements = mock(TeachingRequirementRepository.class);
        groups = mock(TeachingGroupRepository.class);
        profiles = mock(TeacherPlanningProfileRepository.class);
        TimetableReplacementRequestRepository replacements = mock(TimetableReplacementRequestRepository.class);
        TimetableChangeHistoryRepository history = mock(TimetableChangeHistoryRepository.class);
        service = new TimetablePlanningService(timetables, slots, teachers, rooms, schoolClasses,
                students, requirements, groups, profiles, replacements, history);

        when(slots.findAllWithTimetableByTenant("school-a")).thenReturn(List.of());
        when(teachers.findScheduleCandidatesByTenant("school-a")).thenReturn(List.of(activeMathTeacher()));
        when(rooms.findScheduleCandidatesByTenant("school-a")).thenReturn(List.of(availableRoom()));
        when(schoolClasses.findByTenantAndCode("school-a", "CLASS-1"))
                .thenReturn(Optional.of(activeClass()));
        when(schoolClasses.findByTenantAndSchoolYear("school-a", "YEAR-1"))
                .thenReturn(List.of(activeClass()));
        when(profiles.findAllWithRulesByTenantAndSchoolYear("school-a", "YEAR-1"))
                .thenReturn(List.of());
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
    void alternatingWeekSlotsMayShareTheSameTimeAndResources() {
        TimeTableSlot weekA = slot(1L, "ROOM-1", "TEACHER-1",
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        weekA.setWeekPattern("A");
        TimeTableSlot weekB = slot(2L, "ROOM-1", "TEACHER-1",
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        weekB.setWeekPattern("B");

        TimetableValidationDto result = service.validate("school-a", timetable(weekA, weekB));

        assertTrue(result.isValid());
        assertTrue(result.getConflicts().isEmpty());
    }

    @Test
    void teacherNotQualifiedForClassLevelIsReported() {
        Teacher teacher = activeMathTeacher();
        SchoolLevel taughtLevel = new SchoolLevel();
        taughtLevel.setCode("LEVEL-5");
        teacher.setTeachingLevels(Set.of(taughtLevel));
        when(teachers.findScheduleCandidatesByTenant("school-a")).thenReturn(List.of(teacher));
        SchoolClass schoolClass = activeClass();
        schoolClass.setSchoolLevel("LEVEL-6");
        when(schoolClasses.findByTenantAndCode("school-a", "CLASS-1"))
                .thenReturn(Optional.of(schoolClass));
        TimeTable timetable = timetable(slot(1L, "ROOM-1", "TEACHER-1",
                LocalTime.of(9, 0), LocalTime.of(10, 0)));

        TimetableValidationDto result = service.validate("school-a", timetable);

        assertTrue(result.getConflicts().stream()
                .anyMatch(conflict -> "TEACHER_LEVEL".equals(conflict.getType())));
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
    void teacherWorkingDayAndRecurringUnavailabilityAreValidated() {
        TeacherPlanningProfile profile = new TeacherPlanningProfile();
        profile.setTeacher("TEACHER-1");
        profile.setWorkingDays(Set.of(new TeacherWorkingDay("DEFAULT", DayOfWeek.MONDAY, false)));
        profile.setWeeklyRules(Set.of(new TeacherWeeklyTimeRule("DEFAULT", DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0),
                TeacherWeeklyTimeRule.Type.UNAVAILABLE, null)));
        when(profiles.findAllWithRulesByTenantAndSchoolYear("school-a", "YEAR-1"))
                .thenReturn(List.of(profile));
        TimeTable timetable = timetable(slot(1L, "ROOM-1", "TEACHER-1",
                LocalTime.of(9, 0), LocalTime.of(10, 0)));

        TimetableValidationDto result = service.validate("school-a", timetable);

        Set<String> types = result.getConflicts().stream()
                .map(conflict -> conflict.getType()).collect(Collectors.toSet());
        assertTrue(types.contains("TEACHER_WORKING_DAY"));
        assertTrue(types.contains("TEACHER_RECURRING_UNAVAILABLE"));
    }

    @Test
    void datedUnavailabilityAndTeacherWorkloadLimitsAreValidated() {
        TeacherPlanningProfile profile = new TeacherPlanningProfile();
        profile.setTeacher("TEACHER-1");
        profile.setMaxWeeklyMinutes(30);
        profile.setMaxDailyMinutes(30);
        profile.setDatedUnavailabilities(Set.of(new TeacherDatedUnavailability(
                LocalDate.of(2026, 9, 7), LocalDate.of(2026, 9, 7), null, null)));
        when(profiles.findAllWithRulesByTenantAndSchoolYear("school-a", "YEAR-1"))
                .thenReturn(List.of(profile));
        TimeTable timetable = timetable(slot(1L, "ROOM-1", "TEACHER-1",
                LocalTime.of(9, 0), LocalTime.of(10, 0)));
        timetable.setStartDate(LocalDate.of(2026, 9, 7));
        timetable.setEndDate(LocalDate.of(2026, 9, 7));

        TimetableValidationDto result = service.validate("school-a", timetable);

        Set<String> types = result.getConflicts().stream()
                .map(conflict -> conflict.getType()).collect(Collectors.toSet());
        assertTrue(types.contains("TEACHER_DATED_UNAVAILABLE"));
        assertTrue(types.contains("TEACHER_WEEKLY_LIMIT"));
        assertTrue(types.contains("TEACHER_DAILY_LIMIT"));
    }

    @Test
    void linkedRequirementRejectsTeacherOutsideCandidateList() {
        TeachingRequirement requirement = new TeachingRequirement();
        requirement.setCode("REQ-1");
        requirement.setSchoolYear("YEAR-1");
        requirement.setSchoolClass("CLASS-1");
        requirement.setSubject("MATH");
        requirement.setCandidateTeacherCodes(List.of("TEACHER-2"));
        when(requirements.findByTenantAndCode("school-a", "REQ-1"))
                .thenReturn(Optional.of(requirement));
        TimeTableSlot slot = slot(1L, "ROOM-1", "TEACHER-1",
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        slot.setTeachingRequirement("REQ-1");

        TimetableValidationDto result = service.validate("school-a", timetable(slot));

        assertTrue(result.getConflicts().stream()
                .anyMatch(conflict -> "TEACHER_NOT_CANDIDATE".equals(conflict.getType())));
    }

    @Test
    void linkedRequirementValidatesRoomTypeFeaturesAndAccessibility() {
        TeachingRequirement requirement = new TeachingRequirement();
        requirement.setCode("REQ-ROOM");
        requirement.setSchoolYear("YEAR-1");
        requirement.setSchoolClass("CLASS-1");
        requirement.setSubject("MATH");
        requirement.setRequiredRoomType("LABORATORY");
        requirement.setRequiredRoomFeatures(List.of("projector", "whiteboard"));
        requirement.setRequiresAccessibleRoom(true);
        when(requirements.findByTenantAndCode("school-a", "REQ-ROOM"))
                .thenReturn(Optional.of(requirement));
        TimeTableSlot slot = slot(1L, "ROOM-1", "TEACHER-1",
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        slot.setTeachingRequirement("REQ-ROOM");

        TimetableValidationDto result = service.validate("school-a", timetable(slot));

        Set<String> types = result.getConflicts().stream()
                .map(conflict -> conflict.getType()).collect(Collectors.toSet());
        assertTrue(types.contains("ROOM_TYPE"));
        assertTrue(types.contains("ROOM_FEATURES"));
        assertTrue(types.contains("ROOM_ACCESSIBILITY"));
    }

    @Test
    void roomOccurrencesOutsideConfiguredAvailabilityAreRejected() {
        Room room = availableRoom();
        room.setAvailabilityPeriods(List.of(new RoomAvailabilityPeriod(
                DayOfWeek.MONDAY, LocalTime.of(9, 15), LocalTime.of(10, 15), null, null, "YEAR-1")));
        when(rooms.findScheduleCandidatesByTenant("school-a")).thenReturn(List.of(room));
        TimeTable timetable = timetable(slot(1L, "ROOM-1", "TEACHER-1",
                LocalTime.of(9, 0), LocalTime.of(10, 0)));
        timetable.setStartDate(LocalDate.of(2026, 9, 7));
        timetable.setEndDate(LocalDate.of(2026, 9, 7));

        TimetableValidationDto result = service.validate("school-a", timetable);

        assertTrue(result.getConflicts().stream()
                .anyMatch(conflict -> "ROOM_UNAVAILABLE".equals(conflict.getType())));
    }

    @Test
    void closedRoomOccurrencesAreRejected() {
        Room room = availableRoom();
        room.setAvailabilityPeriods(List.of(new RoomAvailabilityPeriod(
                DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(11, 0), null, null, "YEAR-1")));
        room.setSchoolYearClosedDates(List.of(
                new RoomSchoolYearClosedDate("YEAR-1", LocalDate.of(2026, 9, 7))));
        when(rooms.findScheduleCandidatesByTenant("school-a")).thenReturn(List.of(room));
        TimeTable timetable = timetable(slot(1L, "ROOM-1", "TEACHER-1",
                LocalTime.of(9, 0), LocalTime.of(10, 0)));
        timetable.setStartDate(LocalDate.of(2026, 9, 7));
        timetable.setEndDate(LocalDate.of(2026, 9, 7));

        TimetableValidationDto result = service.validate("school-a", timetable);

        assertTrue(result.getConflicts().stream()
                .anyMatch(conflict -> "ROOM_UNAVAILABLE".equals(conflict.getType())));
    }

    @Test
    void groupRoomCapacityUsesMembershipInsteadOfDuplicatingHeadcount() {
        TeachingRequirement requirement = new TeachingRequirement();
        requirement.setCode("REQ-GROUP");
        requirement.setSchoolYear("YEAR-1");
        requirement.setTeachingGroup("GROUP-1");
        requirement.setSubject("MATH");
        when(requirements.findByTenantAndCode("school-a", "REQ-GROUP"))
                .thenReturn(Optional.of(requirement));
        TeachingGroup group = new TeachingGroup();
        group.setCode("GROUP-1");
        group.setSchoolYear("YEAR-1");
        group.setSchoolClasses(Set.of(activeClass()));
        group.setStudents(java.util.stream.IntStream.range(0, 25)
                .mapToObj(index -> {
                    Student student = new Student();
                    student.setCode("STUDENT-" + index);
                    return student;
                }).collect(Collectors.toSet()));
        when(groups.findByTenantAndCodeWithMembers("school-a", "GROUP-1"))
                .thenReturn(Optional.of(group));
        TimeTableSlot slot = slot(1L, "ROOM-1", "TEACHER-1",
                LocalTime.of(9, 0), LocalTime.of(10, 0));
        slot.setTeachingRequirement("REQ-GROUP");

        TimetableValidationDto result = service.validate("school-a", timetable(slot));

        assertTrue(result.getConflicts().stream()
                .anyMatch(conflict -> "ROOM_CAPACITY".equals(conflict.getType())));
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
        Teacher teacher = new Teacher();
        teacher.setCode("TEACHER-1");
        teacher.setStatus(IEnumTeacherStatus.Types.ACTIVE);
        teacher.setMainSubject("MATH");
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
        schoolClass.setSchoolYear("YEAR-1");
        schoolClass.setStatus(IEnumClassStatus.Types.ACTIVE);
        schoolClass.setMaxStudents(20);
        return schoolClass;
    }
}
