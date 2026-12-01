package eu.isygoit.service.plan.request;

import java.time.LocalTime;
import java.util.List;

public record DayPlan(LocalTime start, LocalTime end, List<TimeRange> windows) {
    public DayPlan {
        windows = windows == null ? List.of() : List.copyOf(windows);
    }
}
