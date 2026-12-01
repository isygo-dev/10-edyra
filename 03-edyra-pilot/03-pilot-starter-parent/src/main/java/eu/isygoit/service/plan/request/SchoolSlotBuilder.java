package eu.isygoit.service.plan.request;

import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.dto.request.Slot;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;

public final class SchoolSlotBuilder {

    private static final double SLOT_RANK_COST = 0.1;

    private SchoolSlotBuilder() {
    }

    public static List<TimeRange> splitAroundBreaks(
            DayOfWeek day,
            LocalTime start,
            LocalTime end,
            List<TimeTableConfigurationDto.BreakPeriod> breaks,
            BiFunction<String, String, RuntimeException> refusal) {
        List<TimeRange> result = new ArrayList<>();
        LocalTime cursor = start;
        List<TimeTableConfigurationDto.BreakPeriod> ordered = breaks == null ? List.of()
                : breaks.stream().sorted(Comparator.comparing(
                TimeTableConfigurationDto.BreakPeriod::getStartTime,
                Comparator.nullsFirst(Comparator.naturalOrder()))).toList();
        for (int index = 0; index < ordered.size(); index++) {
            TimeTableConfigurationDto.BreakPeriod period = ordered.get(index);
            if (period == null || period.getType() == null
                    || period.getStartTime() == null || period.getEndTime() == null
                    || !period.getStartTime().isBefore(period.getEndTime())
                    || period.getStartTime().isBefore(start) || period.getEndTime().isAfter(end)
                    || period.getStartTime().isBefore(cursor)) {
                throw refusal.apply("week.invalidDay", "Break " + (index + 1) + " on DEFAULT day " + day
                        + " is invalid or overlaps another interval: "
                        + (period == null ? "missing break data"
                        : Objects.toString(period.getStartTime(), "missing start") + "–"
                        + Objects.toString(period.getEndTime(), "missing end"))
                        + " within " + start + "–" + end + ".");
            }
            if (cursor.isBefore(period.getStartTime())) {
                result.add(new TimeRange(cursor, period.getStartTime()));
            }
            cursor = period.getEndTime();
        }
        if (cursor.isBefore(end)) {
            result.add(new TimeRange(cursor, end));
        }
        return result;
    }

    public static BuiltSlots build(Map<DayOfWeek, DayPlan> dayPlans, LocalDate weekStartDate,
                                   ZoneId zone, int slotMinutes) {
        Map<DayOfWeek, List<Slot>> slotsByDay = new LinkedHashMap<>();
        List<Slot> allSlots = new ArrayList<>();
        for (Map.Entry<DayOfWeek, DayPlan> entry : dayPlans.entrySet()) {
            LocalDate date = weekStartDate.plusDays(Math.floorMod(entry.getKey().getValue()
                    - DayOfWeek.SUNDAY.getValue(), 7));
            List<Slot> daySlots = new ArrayList<>();
            int rank = 0;
            for (TimeRange range : entry.getValue().windows()) {
                for (LocalTime start = range.start(); !start.isAfter(range.end().minusMinutes(slotMinutes));
                     start = start.plusMinutes(slotMinutes)) {
                    Instant instantStart = date.atTime(start).atZone(zone).toInstant();
                    Instant instantEnd = date.atTime(range.end()).atZone(zone).toInstant();
                    String id = entry.getKey().name().toLowerCase(Locale.ROOT) + "-"
                            + start.toString().replace(":", "");
                    Slot slot = new Slot(id, "lesson-start", start + " " + entry.getKey(),
                            instantStart, instantEnd, rank++ * SLOT_RANK_COST, Map.of());
                    daySlots.add(slot);
                    allSlots.add(slot);
                }
            }
            slotsByDay.put(entry.getKey(), List.copyOf(daySlots));
        }
        return new BuiltSlots(slotsByDay, allSlots);
    }

    public record BuiltSlots(Map<DayOfWeek, List<Slot>> byDay, List<Slot> all) {
        public BuiltSlots {
            Map<DayOfWeek, List<Slot>> copied = new LinkedHashMap<>();
            byDay.forEach((day, slots) -> copied.put(day, List.copyOf(slots)));
            byDay = java.util.Collections.unmodifiableMap(copied);
            all = List.copyOf(all);
        }
    }
}
