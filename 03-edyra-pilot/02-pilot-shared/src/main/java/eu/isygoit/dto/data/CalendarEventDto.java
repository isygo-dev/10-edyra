package eu.isygoit.dto.data;

import eu.isygoit.dto.common.DayTimeSlot;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalendarEventDto implements DayTimeSlot<LocalDateTime> {
    private Long id;
    private String title;
    private String description;
    private String owner;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Boolean allDay;
    private String location;
    private String color;
    private List<String> participants;
    private List<String> reminders;
    private List<String> documents;
    private EventCategory category;
    private EventStatus status;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Override
    public DayOfWeek getDayOfWeek() {
        return startTime.getDayOfWeek();
    }

    public enum EventCategory {
        MEETING, EXAM, PROJECT, SCHOOL_EVENT, PARENT_MEETING, OTHER
    }

    public enum EventStatus {
        SCHEDULED, CANCELLED, POSTPONED, COMPLETED
    }
}