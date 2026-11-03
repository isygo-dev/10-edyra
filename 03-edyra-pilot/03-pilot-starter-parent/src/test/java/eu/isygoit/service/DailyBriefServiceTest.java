package eu.isygoit.service;

import eu.isygoit.enums.IEnumAttendanceStatus;
import eu.isygoit.enums.IEnumIncidentSeverity;
import eu.isygoit.enums.IEnumIncidentStatus;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.model.CalendarEvent;
import eu.isygoit.model.Incident;
import eu.isygoit.model.Milestone;
import eu.isygoit.model.Project;
import eu.isygoit.model.StudentAttendance;
import eu.isygoit.repository.CalendarEventRepository;
import eu.isygoit.repository.IncidentRepository;
import eu.isygoit.repository.MilestoneRepository;
import eu.isygoit.repository.StudentAttendanceRepository;
import eu.isygoit.repository.StudentHealthEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

class DailyBriefServiceTest {

    @Mock
    private IncidentRepository incidentRepository;
    @Mock
    private StudentAttendanceRepository attendanceRepository;
    @Mock
    private StudentHealthEventRepository healthEventRepository;
    @Mock
    private MilestoneRepository milestoneRepository;
    @Mock
    private CalendarEventRepository calendarEventRepository;

    private DailyBriefService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new DailyBriefService(incidentRepository, attendanceRepository,
                healthEventRepository, milestoneRepository, calendarEventRepository);
    }

    @Test
    void combinesAndPrioritizesDailyExceptionsAndEvents() {
        LocalDate today = LocalDate.of(2026, 11, 3);
        Incident incident = new Incident();
        incident.setId(1L);
        incident.setCode("INC-1");
        incident.setTitle("Incident urgent");
        incident.setStatus(IEnumIncidentStatus.Types.REPORTED);
        incident.setSeverity(IEnumIncidentSeverity.Types.CRITICAL);
        incident.setAssignedTo("Direction");
        incident.setReportedDate(today.atTime(7, 30));

        StudentAttendance attendance = new StudentAttendance();
        attendance.setId(2L);
        attendance.setCode("ATT-1");
        attendance.setClassCode("CM2-A");
        attendance.setStatus(IEnumAttendanceStatus.Types.ABSENT);
        attendance.setAttendanceDate(today);

        Milestone milestone = new Milestone();
        milestone.setId(5L);
        milestone.setName("Valider le planning");
        milestone.setProject("PRJ-1");
        milestone.setDueDate(today.minusDays(1));
        milestone.setProjectRef(Project.builder().responsible("Direction").build());

        CalendarEvent event = new CalendarEvent();
        event.setId(3L);
        event.setCode("EVT-1");
        event.setTitle("Conseil d'établissement");
        event.setStatus(IEnumTimeSlotStatus.Types.SCHEDULED);
        event.setStartTime(today.atTime(9, 0));
        event.setOwner("Direction");

        when(incidentRepository.findOpenForDailyBrief("school"))
                .thenReturn(List.of(incident));
        when(attendanceRepository.findExceptionsForDailyBrief("school", today))
                .thenReturn(List.of(attendance));
        when(healthEventRepository.findOverdueFollowUpsForDailyBrief("school", today))
                .thenReturn(List.of());
        when(milestoneRepository.findOverdueForDailyBrief("school", today))
                .thenReturn(List.of(milestone));
        when(calendarEventRepository.findRelevantForDailyBrief("school",
                today.atStartOfDay(), today.plusDays(1).atStartOfDay()))
                .thenReturn(List.of(event));

        var brief = service.getDailyBrief("school", today);

        assertEquals(today, brief.getBriefDate());
        assertNotNull(brief.getGeneratedAt());
        assertEquals(List.of("INCIDENT", "MILESTONE", "ABSENCE", "CALENDAR_EVENT"),
                brief.getItems().stream().map(item -> item.getSourceType()).toList());
        assertEquals("HIGH", brief.getItems().get(1).getPriority());
        assertEquals("Direction", brief.getItems().get(1).getResponsible());
        assertEquals(today.minusDays(1), brief.getItems().get(1).getTargetDate());
        assertEquals("edyra-pilot/compliance", brief.getItems().get(0).getSourceRoute());
        assertEquals(1L, brief.getItems().get(0).getSourceId());
        assertEquals(5L, brief.getItems().get(1).getSourceId());
    }
}
