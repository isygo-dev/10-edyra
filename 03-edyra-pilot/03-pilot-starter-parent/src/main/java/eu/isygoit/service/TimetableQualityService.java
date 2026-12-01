package eu.isygoit.service;

import eu.isygoit.dto.response.SolveResult;
import eu.isygoit.model.TimeTableSlot;
import eu.isygoit.enums.IEnumTimeSlotStatus;

import java.time.Duration;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Calculates descriptive quality indicators from the persisted timetable draft.
 * These metrics do not replace the Pilot's validation rules or the solver's objective values.
 */
public final class TimetableQualityService {

    private TimetableQualityService() {
    }

    public static Map<String, Object> analyze(List<TimeTableSlot> slots, SolveResult result) {
        List<TimeTableSlot> scheduled = slots == null ? List.of() : slots.stream()
                .filter(slot -> slot != null && slot.getStatus() == IEnumTimeSlotStatus.Types.SCHEDULED)
                .filter(slot -> slot.getDayOfWeek() != null
                        && slot.getStartTime() != null && slot.getEndTime() != null
                        && slot.getEndTime().isAfter(slot.getStartTime()))
                .toList();

        Map<DayOfWeek, List<TimeTableSlot>> byDay = new EnumMap<>(DayOfWeek.class);
        Map<DayOfWeek, Long> dailyLoad = new EnumMap<>(DayOfWeek.class);
        Map<String, Set<DayOfWeek>> subjectDays = new HashMap<>();
        Set<String> teachers = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        Set<String> rooms = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        long teachingMinutes = 0;
        long gapMinutes = 0;

        for (TimeTableSlot slot : scheduled) {
            long duration = Duration.between(slot.getStartTime(), slot.getEndTime()).toMinutes();
            teachingMinutes += duration;
            dailyLoad.merge(slot.getDayOfWeek(), duration, Long::sum);
            byDay.computeIfAbsent(slot.getDayOfWeek(), ignored -> new ArrayList<>()).add(slot);
            if (slot.getSubject() != null) {
                subjectDays.computeIfAbsent(slot.getSubject(), ignored -> new TreeSet<>()).add(slot.getDayOfWeek());
            }
            if (slot.getTeacher() != null) {
                teachers.add(slot.getTeacher());
            }
            if (slot.getRoom() != null) {
                rooms.add(slot.getRoom());
            }
        }

        for (List<TimeTableSlot> daySlots : byDay.values()) {
            daySlots.sort(Comparator.comparing(TimeTableSlot::getStartTime)
                    .thenComparing(TimeTableSlot::getEndTime));
            for (int index = 1; index < daySlots.size(); index++) {
                TimeTableSlot previous = daySlots.get(index - 1);
                TimeTableSlot current = daySlots.get(index);
                if (current.getStartTime().isAfter(previous.getEndTime())) {
                    gapMinutes += Duration.between(previous.getEndTime(), current.getStartTime()).toMinutes();
                }
            }
        }

        long minDailyLoad = dailyLoad.values().stream().mapToLong(Long::longValue).min().orElse(0);
        long maxDailyLoad = dailyLoad.values().stream().mapToLong(Long::longValue).max().orElse(0);
        double averageSubjectDays = subjectDays.values().stream()
                .mapToInt(Set::size).average().orElse(0.0);
        Map<String, Object> quality = new LinkedHashMap<>();
        quality.put("scheduledSlots", scheduled.size());
        quality.put("teachingMinutes", teachingMinutes);
        quality.put("activeDays", dailyLoad.size());
        quality.put("dailyLoadImbalanceMinutes", maxDailyLoad - minDailyLoad);
        quality.put("totalGapMinutes", gapMinutes);
        quality.put("averageSubjectDaysPerWeek", averageSubjectDays);
        quality.put("distinctTeachers", teachers.size());
        quality.put("distinctRooms", rooms.size());
        quality.put("unplannedTasks", result == null || result.solution() == null
                ? 0 : result.solution().unassignedTasks().size());
        quality.put("objectiveTiers", objectiveTiers(result));
        return quality;
    }

    private static List<Map<String, Object>> objectiveTiers(SolveResult result) {
        if (result == null || result.metrics() == null || result.metrics().tiers() == null) {
            return List.of();
        }
        return result.metrics().tiers().stream().map(tier -> {
            Map<String, Object> value = new LinkedHashMap<>();
            value.put("tier", tier.tier());
            value.put("value", tier.value());
            value.put("bound", tier.bound());
            value.put("status", tier.status());
            return Collections.unmodifiableMap(value);
        }).collect(Collectors.toUnmodifiableList());
    }
}
