package eu.isygoit.service;

import eu.isygoit.dto.data.DailyBriefDto;
import eu.isygoit.dto.data.DailyBriefItemDto;
import eu.isygoit.enums.IEnumAttendanceStatus;
import eu.isygoit.model.CalendarEvent;
import eu.isygoit.model.Incident;
import eu.isygoit.model.Milestone;
import eu.isygoit.model.StudentAttendance;
import eu.isygoit.model.StudentHealthEvent;
import eu.isygoit.repository.CalendarEventRepository;
import eu.isygoit.repository.IncidentRepository;
import eu.isygoit.repository.MilestoneRepository;
import eu.isygoit.repository.StudentAttendanceRepository;
import eu.isygoit.repository.StudentHealthEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class DailyBriefService {

    private final IncidentRepository incidentRepository;
    private final StudentAttendanceRepository attendanceRepository;
    private final StudentHealthEventRepository healthEventRepository;
    private final MilestoneRepository milestoneRepository;
    private final CalendarEventRepository calendarEventRepository;

    @Transactional(readOnly = true)
    public DailyBriefDto getDailyBrief(String tenant, LocalDate date) {
        List<DailyBriefItemDto> items = new ArrayList<>();

        incidentRepository.findOpenForDailyBrief(tenant).stream()
                .map(this::toItem)
                .forEach(items::add);

        attendanceRepository.findExceptionsForDailyBrief(tenant, date).stream()
                .map(this::toItem)
                .forEach(items::add);

        healthEventRepository.findOverdueFollowUpsForDailyBrief(tenant, date).stream()
                .map(event -> toItem(event, date))
                .forEach(items::add);

        milestoneRepository.findOverdueForDailyBrief(tenant, date).stream()
                .map(milestone -> toItem(milestone, date))
                .forEach(items::add);

        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();
        calendarEventRepository.findRelevantForDailyBrief(tenant, dayStart, dayEnd).stream()
                .map(this::toItem)
                .forEach(items::add);

        items.sort(Comparator.comparingInt((DailyBriefItemDto item) -> priorityRank(item.getPriority()))
                .thenComparing(DailyBriefItemDto::getTargetDate,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(DailyBriefItemDto::getTargetTime,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(DailyBriefItemDto::getTitle,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));

        return DailyBriefDto.builder()
                .briefDate(date)
                .generatedAt(LocalDateTime.now())
                .items(items)
                .build();
    }

    private DailyBriefItemDto toItem(Incident incident) {
        return item("INCIDENT", incident.getCode(), incident.getId(), incident.getTitle(),
                name(incident.getStatus()), name(incident.getSeverity()),
                incident.getAssignedTo(), null, null, "edyra-pilot/compliance");
    }

    private DailyBriefItemDto toItem(StudentAttendance attendance) {
        return item("ABSENCE", attendance.getCode(), attendance.getId(), null,
                name(attendance.getStatus()),
                attendance.getStatus() == IEnumAttendanceStatus.Types.ABSENT ? "HIGH" : "MEDIUM",
                attendance.getRecordedBy(), attendance.getAttendanceDate(), attendance.getArrivalTime(),
                "edyra-pilot/attendance");
    }

    private DailyBriefItemDto toItem(StudentHealthEvent event, LocalDate today) {
        String priority = event.getFollowUpDate().isBefore(today) ? "HIGH" : "MEDIUM";
        return item("HEALTH_FOLLOW_UP", event.getCode(), event.getId(), null,
                name(event.getStatus()), priority, event.getHandledBy(),
                event.getFollowUpDate(), null, "edyra-pilot/health");
    }

    private DailyBriefItemDto toItem(Milestone milestone, LocalDate today) {
        String responsible = milestone.getProjectRef() == null
                ? null : milestone.getProjectRef().getResponsible();
        String status = milestone.getDueDate().isBefore(today) ? "OVERDUE" : "DUE_TODAY";
        String priority = milestone.getDueDate().isBefore(today) ? "HIGH" : "MEDIUM";
        String title = milestone.getName();
        if (milestone.getProject() != null && !milestone.getProject().isBlank()) {
            title += " — " + milestone.getProject();
        }
        String sourceCode = milestone.getProject() == null || milestone.getProject().isBlank()
                ? String.valueOf(milestone.getId()) : milestone.getProject();
        return item("MILESTONE", sourceCode, milestone.getId(), title,
                status, priority, responsible, milestone.getDueDate(), null,
                "edyra-pilot/projects");
    }

    private DailyBriefItemDto toItem(CalendarEvent event) {
        return item("CALENDAR_EVENT", event.getCode(), event.getId(), event.getTitle(),
                name(event.getStatus()), name(event.getPriority()), event.getOwner(),
                event.getStartTime() == null ? null : event.getStartTime().toLocalDate(),
                event.getStartTime() == null ? null : event.getStartTime().toLocalTime(),
                "edyra-pilot/calendar");
    }

    private DailyBriefItemDto item(String type, String code, Long sourceId, String title, String status,
                                   String priority, String responsible, LocalDate targetDate,
                                   LocalTime targetTime, String sourceRoute) {
        return DailyBriefItemDto.builder()
                .sourceType(type)
                .sourceCode(code)
                .sourceId(sourceId)
                .title(title)
                .status(status)
                .priority(priority)
                .responsible(responsible)
                .targetDate(targetDate)
                .targetTime(targetTime)
                .sourceRoute(sourceRoute)
                .build();
    }

    private String name(Enum<?> value) {
        return value == null ? null : value.name();
    }

    private int priorityRank(String priority) {
        if (Objects.equals(priority, "CRITICAL") || Objects.equals(priority, "URGENT")) return 0;
        if (Objects.equals(priority, "HIGH")) return 1;
        if (Objects.equals(priority, "MEDIUM") || Objects.equals(priority, "NORMAL")) return 2;
        if (Objects.equals(priority, "LOW")) return 3;
        return 4;
    }
}
