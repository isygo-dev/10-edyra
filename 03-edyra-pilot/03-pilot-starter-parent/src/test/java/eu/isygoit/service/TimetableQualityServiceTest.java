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
}
