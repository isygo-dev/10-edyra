package eu.isygoit.service.plan.request;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public final class TimeRanges {

    private TimeRanges() {
    }

    public static List<TimeRange> intersect(List<TimeRange> first, List<TimeRange> second) {
        List<TimeRange> result = new ArrayList<>();
        for (TimeRange a : first) {
            for (TimeRange b : second) {
                LocalTime start = a.start().isAfter(b.start()) ? a.start() : b.start();
                LocalTime end = a.end().isBefore(b.end()) ? a.end() : b.end();
                if (start.isBefore(end)) {
                    result.add(new TimeRange(start, end));
                }
            }
        }
        return result;
    }

    public static List<TimeRange> subtract(List<TimeRange> source, List<TimeRange> blocked) {
        List<TimeRange> available = new ArrayList<>(source);
        for (TimeRange unavailable : blocked) {
            List<TimeRange> next = new ArrayList<>();
            for (TimeRange window : available) {
                if (!unavailable.start().isBefore(window.end()) || !window.start().isBefore(unavailable.end())) {
                    next.add(window);
                    continue;
                }
                if (window.start().isBefore(unavailable.start())) {
                    next.add(new TimeRange(window.start(), unavailable.start()));
                }
                if (unavailable.end().isBefore(window.end())) {
                    next.add(new TimeRange(unavailable.end(), window.end()));
                }
            }
            available = next;
        }
        return available;
    }
}
