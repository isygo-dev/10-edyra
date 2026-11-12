package eu.isygoit.service;

import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.dto.data.TimeTablePlanGenerationRequestDto;
import eu.isygoit.dto.request.PrecedenceRef;
import eu.isygoit.dto.request.PlanningRequest;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumRoomType;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.model.Room;
import eu.isygoit.model.RoomAvailabilityPeriod;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.model.Staff;
import eu.isygoit.model.Teacher;
import eu.isygoit.model.TeacherPlanningProfile;
import eu.isygoit.model.TeacherWorkingDay;
import eu.isygoit.model.TeachingRequirement;
import eu.isygoit.repository.ResourceRepository;
import eu.isygoit.repository.RoomRepository;
import eu.isygoit.repository.SchoolClassRepository;
import eu.isygoit.repository.SchoolYearRepository;
import eu.isygoit.repository.StudentRepository;
import eu.isygoit.repository.TeacherPlanningProfileRepository;
import eu.isygoit.repository.TeacherRepository;
import eu.isygoit.repository.TeachingRequirementRepository;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TimetablePlanRequestFactoryTest {

    private TimetablePlanRequestFactory factory() {
        return new TimetablePlanRequestFactory(
                mock(ITimeTableConfigurationService.class),
                mock(SchoolYearRepository.class),
                mock(SchoolClassRepository.class),
                mock(StudentRepository.class),
                mock(TeachingRequirementRepository.class),
                mock(TeacherRepository.class),
                mock(TeacherPlanningProfileRepository.class),
                mock(RoomRepository.class),
                mock(ResourceRepository.class));
    }

    @Test
    void consecutiveSessionsFormOnlyTheConfiguredAdjacentBlock() {
        TeachingRequirement requirement = new TeachingRequirement();
        requirement.setId(42L);
        requirement.setConsecutiveSlots(2);
        TimetablePlanRequestFactory factory = factory();

        assertEquals(List.of(), factory.consecutiveSessionPredecessors(requirement, 1, "7A"));
        assertEquals(List.of(new PrecedenceRef("requirement-42-session-1-class-7A",
                PrecedenceRef.Type.FINISH_START, 0, 0, null)),
                factory.consecutiveSessionPredecessors(requirement, 2, "7A"));
        assertEquals(List.of(), factory.consecutiveSessionPredecessors(requirement, 3, "7A"));
    }

    @Test
    void oneConsecutiveSlotDoesNotAddPrecedenceEdges() {
        TeachingRequirement requirement = new TeachingRequirement();
        requirement.setId(42L);
        requirement.setConsecutiveSlots(1);

        assertEquals(List.of(), factory().consecutiveSessionPredecessors(requirement, 2, "7A"));
    }

    @Test
    void missingRoomAndTeacherAvailabilityDefaultsToSchoolSchedule() {
        ITimeTableConfigurationService configurationService = mock(ITimeTableConfigurationService.class);
        SchoolYearRepository schoolYears = mock(SchoolYearRepository.class);
        SchoolClassRepository schoolClasses = mock(SchoolClassRepository.class);
        StudentRepository students = mock(StudentRepository.class);
        TeachingRequirementRepository requirements = mock(TeachingRequirementRepository.class);
        TeacherRepository teachers = mock(TeacherRepository.class);
        TeacherPlanningProfileRepository profiles = mock(TeacherPlanningProfileRepository.class);
        RoomRepository rooms = mock(RoomRepository.class);
        ResourceRepository resources = mock(ResourceRepository.class);

        SchoolYear schoolYear = new SchoolYear();
        schoolYear.setCode("YEAR-1");
        schoolYear.setStartDate(LocalDate.of(2026, 1, 5));
        schoolYear.setEndDate(LocalDate.of(2026, 1, 5));
        when(schoolYears.findByTenantAndCode("school-a", "YEAR-1")).thenReturn(Optional.of(schoolYear));

        TimeTableConfigurationDto configuration = new TimeTableConfigurationDto();
        configuration.setTimeZone("UTC");
        configuration.setSlotDurationMinutes(60);
        configuration.setDaySchedules(List.of(new TimeTableConfigurationDto.DaySchedule(
                null, "DEFAULT", DayOfWeek.MONDAY, true,
                LocalTime.of(9, 0), LocalTime.of(11, 0), List.of())));
        when(configurationService.findByScope("school-a", "YEAR-1", null)).thenReturn(configuration);

        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setCode("SCLS000001");
        schoolClass.setName("Class 1");
        schoolClass.setSchoolYear("YEAR-1");
        schoolClass.setSchoolLevel("LEVEL-1");
        schoolClass.setMaxStudents(25);
        schoolClass.setStatus(IEnumClassStatus.Types.ACTIVE);
        when(schoolClasses.findByTenantAndSchoolYear("school-a", "YEAR-1")).thenReturn(List.of(schoolClass));

        TeachingRequirement requirement = new TeachingRequirement();
        requirement.setId(1L);
        requirement.setCode("TRQ000008");
        requirement.setName("Mathematics");
        requirement.setSchoolYear("YEAR-1");
        requirement.setSchoolLevel("LEVEL-1");
        requirement.setSubject("MATH");
        requirement.setSessionsPerWeek(1);
        requirement.setSessionDurationMinutes(60);
        requirement.setRequiredRoomType("CLASSROOM");
        requirement.setCandidateTeacherCodes(List.of());
        when(requirements.findAllByTenantAndSchoolYear("school-a", "YEAR-1"))
                .thenReturn(List.of(requirement));

        Teacher teacherWithUnspecifiedDay = teacher("TEACHER-1");
        Teacher teacherWithoutProfile = teacher("TEACHER-2");
        when(teachers.findScheduleCandidatesByTenant("school-a"))
                .thenReturn(List.of(teacherWithUnspecifiedDay, teacherWithoutProfile));
        TeacherPlanningProfile profile = new TeacherPlanningProfile();
        profile.setTeacher("TEACHER-1");
        profile.setWorkingDays(Set.of(new TeacherWorkingDay("DEFAULT", DayOfWeek.MONDAY, null)));
        when(profiles.findAllWithRulesByTenantAndSchoolYear("school-a", "YEAR-1"))
                .thenReturn(List.of(profile));

        Room noConfiguredAvailability = room("ROOM-NONE", List.of());
        Room onlyOtherYearAvailability = room("ROOM-OTHER-YEAR", List.of(new RoomAvailabilityPeriod(
                DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(11, 0),
                null, null, "YEAR-0")));
        when(rooms.findScheduleCandidatesByTenant("school-a"))
                .thenReturn(List.of(noConfiguredAvailability, onlyOtherYearAvailability));
        when(resources.findRoomEquipmentByTenant(eq("school-a"), anyList(), anyList())).thenReturn(List.of());

        TimetablePlanRequestFactory requestFactory = new TimetablePlanRequestFactory(
                configurationService, schoolYears, schoolClasses, students, requirements, teachers, profiles,
                rooms, resources);
        PlanningRequest request = requestFactory.create("school-a",
                new TimeTablePlanGenerationRequestDto("YEAR-1", null, "client-ref"));

        assertTrue(request.resources().stream().anyMatch(resource -> resource.id().equals("teacher:TEACHER-1")));
        assertTrue(request.resources().stream().anyMatch(resource -> resource.id().equals("teacher:TEACHER-2")));
        assertTrue(request.resources().stream().anyMatch(resource -> resource.id().equals("room:ROOM-NONE")));
        assertTrue(request.resources().stream().anyMatch(resource -> resource.id().equals("room:ROOM-OTHER-YEAR")));
    }

    private Room room(String code, List<RoomAvailabilityPeriod> availability) {
        Room room = new Room();
        room.setId((long) code.hashCode());
        room.setCode(code);
        room.setName(code);
        room.setStatus(IEnumRoomStatus.Types.AVAILABLE);
        room.setType(IEnumRoomType.Types.CLASSROOM);
        room.setCapacity(30);
        room.setAvailabilityPeriods(availability);
        return room;
    }

    private Teacher teacher(String code) {
        Staff staff = new Staff();
        staff.setStatus(IEnumStaffStatus.Types.ACTIVE);
        Teacher teacher = new Teacher();
        teacher.setCode(code);
        teacher.setStatus(IEnumTeacherStatus.Types.ACTIVE);
        teacher.setStaffRef(staff);
        teacher.setMainSubject("MATH");
        return teacher;
    }
}
