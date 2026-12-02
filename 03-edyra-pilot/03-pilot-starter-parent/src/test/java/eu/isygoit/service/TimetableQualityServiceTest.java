package eu.isygoit.service;

import eu.isygoit.dto.request.Calendar;
import eu.isygoit.dto.request.Horizon;
import eu.isygoit.dto.request.PlanningRequest;
import eu.isygoit.dto.request.RecurringWindow;
import eu.isygoit.dto.request.Resource;
import eu.isygoit.dto.request.SolverOptions;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.model.TimeTableSlot;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class TimetableQualityServiceTest {

    @Test
    void reportsRoomUtilizationAgainstTheRoomCalendarInThePlanningRequest() {
        Horizon horizon = new Horizon(
                Instant.parse("2026-03-02T08:00:00Z"),
                Instant.parse("2026-03-02T10:00:00Z"),
                60);
        Calendar roomCalendar = new Calendar("room-calendar", "Room", "UTC", List.of(),
                List.of(new RecurringWindow(Set.of(DayOfWeek.MONDAY),
                        LocalTime.of(8, 0), LocalTime.of(10, 0), null, null)),
                List.of(), List.of());
        Resource room = new Resource("room:ROOM-A", "room", "Room A", 1, Set.of(), Set.of(),
                "room-calendar", List.of(), 0.0, 0.0, null, null, Map.of());
        PlanningRequest request = new PlanningRequest(null, null, horizon, List.of(),
                List.of(roomCalendar), List.of(), List.of(room), List.of(), List.of(), List.of(),
                SolverOptions.defaults(), null);
        TimeTableSlot scheduled = TimeTableSlot.builder()
                .dayOfWeek(DayOfWeek.MONDAY)
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(9, 0))
                .status(IEnumTimeSlotStatus.Types.SCHEDULED)
                .room("ROOM-A")
                .build();

        Map<String, Object> quality = TimetableQualityService.analyze(List.of(scheduled), null, request, null);

        assertThat(quality).containsEntry("roomOccupiedMinutes", 60L)
                .containsEntry("roomAvailableMinutes", 120L)
                .containsEntry("roomUtilizationRate", 0.5);
        assertThat(((Map<?, ?>) quality.get("roomUtilizationByRoom")).containsKey("ROOM-A")).isTrue();
    }

    private static TimeTableSlot slot(String room, int fromHour, int toHour, String subject) {
        return TimeTableSlot.builder()
                .dayOfWeek(DayOfWeek.MONDAY)
                .startTime(LocalTime.of(fromHour, 0))
                .endTime(LocalTime.of(toHour, 0))
                .status(IEnumTimeSlotStatus.Types.SCHEDULED)
                .room(room)
                .subject(subject)
                .build();
    }

    private static PlanningRequest requestWithClassBreakAndRoom() {
        Horizon horizon = new Horizon(Instant.parse("2026-03-02T08:00:00Z"),
                Instant.parse("2026-03-02T16:00:00Z"), 60);
        Calendar classCalendar = new Calendar("class-calendar", "Class", "UTC", List.of(),
                List.of(new RecurringWindow(Set.of(DayOfWeek.MONDAY),
                        LocalTime.of(8, 0), LocalTime.of(16, 0), null, null)),
                List.of(), List.of(new RecurringWindow(Set.of(DayOfWeek.MONDAY),
                LocalTime.of(12, 0), LocalTime.of(13, 0), null, null)));
        Calendar roomCalendar = new Calendar("room-calendar", "Room", "UTC", List.of(),
                List.of(new RecurringWindow(Set.of(DayOfWeek.MONDAY),
                        LocalTime.of(8, 0), LocalTime.of(16, 0), null, null)),
                List.of(), List.of());
        Resource schoolClass = new Resource("class:7A", "class", "7A", 1, Set.of(), Set.of(),
                "class-calendar", List.of(), 0.0, 0.0, null, null, Map.of());
        Resource room = new Resource("room:ROOM-A", "room", "Room A", 1, Set.of(), Set.of(),
                "room-calendar", List.of(), 0.0, 0.0, null, null, Map.of());
        return new PlanningRequest(null, null, horizon, List.of(), List.of(classCalendar, roomCalendar), List.of(),
                List.of(schoolClass, room), List.of(), List.of(), List.of(), SolverOptions.defaults(), null);
    }

    @Test
    void lunchBreakIsNotCountedAsAGap() {
        // 8-12 lesson, 12-13 lunch (configured break), 13-14 lesson: no idle time at all
        Map<String, Object> quality = TimetableQualityService.analyze(
                List.of(slot("ROOM-A", 8, 12, "MATH"), slot("ROOM-A", 13, 14, "MATH")), null,
                requestWithClassBreakAndRoom(), "7A");

        assertThat(quality).containsEntry("totalGapMinutes", 0L);
    }

    @Test
    void aRealGapOutsideTheBreakIsStillCounted() {
        // 8-10 lesson, 10-13 free (1 h is lunch), 13-14 lesson: two idle hours remain
        Map<String, Object> quality = TimetableQualityService.analyze(
                List.of(slot("ROOM-A", 8, 10, "MATH"), slot("ROOM-A", 13, 14, "MATH")), null,
                requestWithClassBreakAndRoom(), "7A");

        assertThat(quality).containsEntry("totalGapMinutes", 120L);
    }

    @Test
    void roomUtilizationCountsTheOtherClassesUsingTheSameRoom() {
        TimeTableSlot mine = slot("ROOM-A", 8, 9, "MATH");
        TimeTableSlot other = slot("ROOM-A", 9, 11, "PHYSICS"); // another class in the same room

        Map<String, Object> quality = TimetableQualityService.analyze(
                List.of(mine), null, requestWithClassBreakAndRoom(), "7A", List.of(mine, other));

        // 3 occupied hours of the 8 available, not the 1 hour of this class alone
        assertThat(quality).containsEntry("roomOccupiedMinutes", 180L)
                .containsEntry("roomAvailableMinutes", 480L)
                .containsEntry("roomUtilizationScope", "RUN");
    }
}
