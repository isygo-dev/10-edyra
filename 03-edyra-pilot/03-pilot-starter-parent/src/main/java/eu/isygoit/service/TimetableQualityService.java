package eu.isygoit.service;

import eu.isygoit.dto.response.SolveResult;
import eu.isygoit.dto.request.PlanningRequest;
import eu.isygoit.dto.request.Preference;
import eu.isygoit.dto.request.RecurringWindow;
import eu.isygoit.dto.request.Resource;
import eu.isygoit.dto.request.Task;
import eu.isygoit.dto.request.TimeWindow;
import eu.isygoit.dto.response.Assignment;
import eu.isygoit.dto.response.ResourceAssignment;
import eu.isygoit.dto.request.Calendar;
import eu.isygoit.model.TimeTableSlot;
import eu.isygoit.enums.IEnumTimeSlotStatus;

import java.time.Duration;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Calculates descriptive quality indicators from the persisted timetable draft.
 * Room utilization is scoped to the rooms used by this timetable and their request calendars, not tenant-wide usage.
 * These metrics do not replace the Pilot's validation rules or the solver's objective values.
 */
public final class TimetableQualityService {

    private TimetableQualityService() {
    }

    public static Map<String, Object> analyze(List<TimeTableSlot> slots, SolveResult result) {
        return analyze(slots, result, null, null);
    }

    public static Map<String, Object> analyze(List<TimeTableSlot> slots, SolveResult result,
                                              PlanningRequest request, String schoolClass) {
        return analyze(slots, result, request, schoolClass, null);
    }

    /**
     * @param runSlots every slot of the planning run (all classes): room utilisation is computed on them, because a room is
     *                 shared by the classes; {@code null} falls back to this timetable only
     */
    public static Map<String, Object> analyze(List<TimeTableSlot> slots, SolveResult result,
                                              PlanningRequest request, String schoolClass,
                                              List<TimeTableSlot> runSlots) {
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

        // configured breaks (lunch, recess) are structural, not idle time: they are subtracted from the gaps
        List<RecurringWindow> classBreaks = classBreaks(request, schoolClass);
        for (Map.Entry<DayOfWeek, List<TimeTableSlot>> dayEntry : byDay.entrySet()) {
            List<TimeTableSlot> daySlots = dayEntry.getValue();
            daySlots.sort(Comparator.comparing(TimeTableSlot::getStartTime)
                    .thenComparing(TimeTableSlot::getEndTime));
            for (int index = 1; index < daySlots.size(); index++) {
                TimeTableSlot previous = daySlots.get(index - 1);
                TimeTableSlot current = daySlots.get(index);
                if (current.getStartTime().isAfter(previous.getEndTime())) {
                    long gap = Duration.between(previous.getEndTime(), current.getStartTime()).toMinutes();
                    gapMinutes += Math.max(0, gap - breakMinutesWithin(classBreaks, dayEntry.getKey(),
                            previous.getEndTime(), current.getStartTime()));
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
        Set<String> classTaskIds = taskIdsForClass(request, schoolClass);
        quality.put("unplannedTasks", result == null || result.solution() == null
                ? 0 : result.solution().unassignedTasks().stream()
                .filter(task -> schoolClass == null || classTaskIds.contains(task.taskId()))
                .count());
        quality.put("softViolationCount", result == null || result.solution() == null
                ? 0 : result.solution().softViolations().stream()
                .filter(violation -> schoolClass == null || classTaskIds.contains(violation.taskId())
                        || violation.taskId() == null && usesResource(violation.resourceId(), schoolClass, teachers,
                        rooms))
                .count());
        Map<String, Object> preferenceQuality = preferenceQuality(result, request, schoolClass);
        quality.put("preferenceSatisfactionRate", preferenceQuality.get("rate"));
        quality.put("preferenceEvaluatedCount", preferenceQuality.get("evaluated"));
        // a room is shared by the classes: its utilisation is measured on every slot of the run, then reported for the
        // rooms this timetable uses
        List<TimeTableSlot> occupancySlots = runSlots == null ? scheduled : runSlots.stream()
                .filter(slot -> slot != null && slot.getStatus() == IEnumTimeSlotStatus.Types.SCHEDULED)
                .filter(slot -> slot.getDayOfWeek() != null
                        && slot.getStartTime() != null && slot.getEndTime() != null
                        && slot.getEndTime().isAfter(slot.getStartTime()))
                .toList();
        Map<String, Object> roomQuality = roomUtilization(occupancySlots, rooms, request);
        quality.put("roomUtilizationScope", runSlots == null ? "TIMETABLE" : "RUN");
        quality.put("objectiveTiersScope", "RUN");
        quality.put("roomOccupiedMinutes", roomQuality.get("occupiedMinutes"));
        quality.put("roomAvailableMinutes", roomQuality.get("availableMinutes"));
        quality.put("roomUtilizationRate", roomQuality.get("rate"));
        quality.put("roomUtilizationByRoom", roomQuality.get("byRoom"));
        quality.put("objectiveTiers", objectiveTiers(result));
        return quality;
    }

    private static boolean usesResource(String resourceId, String schoolClass, Set<String> teachers, Set<String> rooms) {
        if (resourceId == null) {
            return false;
        }
        String id = resourceId.trim();
        int colon = id.indexOf(':');
        String code = colon < 0 ? id : id.substring(colon + 1);
        String kind = colon < 0 ? "" : id.substring(0, colon).toLowerCase(Locale.ROOT);
        return switch (kind) {
            case "teacher" -> teachers.contains(code);
            case "room" -> rooms.contains(code);
            case "class" -> schoolClass != null && schoolClass.equalsIgnoreCase(code);
            default -> false;
        };
    }

    /** Break windows of the class calendar (lunch, recess), empty when the request or the calendar is unknown. */
    private static List<RecurringWindow> classBreaks(PlanningRequest request, String schoolClass) {
        if (request == null || schoolClass == null || request.resources() == null || request.calendars() == null) {
            return List.of();
        }
        String calendarId = request.resources().stream()
                .filter(resource -> resource.id() != null && resource.id().equalsIgnoreCase("class:" + schoolClass))
                .map(Resource::calendarId).filter(java.util.Objects::nonNull).findFirst().orElse(null);
        if (calendarId == null) {
            return List.of();
        }
        return request.calendars().stream().filter(calendar -> calendarId.equals(calendar.id()))
                .findFirst().map(Calendar::breaks).orElse(List.of());
    }

    private static long breakMinutesWithin(List<RecurringWindow> breaks, DayOfWeek day,
                                           java.time.LocalTime from, java.time.LocalTime to) {
        long total = 0;
        for (RecurringWindow window : breaks) {
            if (window == null || window.from() == null || window.to() == null
                    || !window.days().isEmpty() && !window.days().contains(day)
                    || !window.to().isAfter(window.from())) {
                continue;
            }
            java.time.LocalTime start = window.from().isAfter(from) ? window.from() : from;
            java.time.LocalTime end = window.to().isBefore(to) ? window.to() : to;
            if (end.isAfter(start)) {
                total += Duration.between(start, end).toMinutes();
            }
        }
        return total;
    }

    private static Map<String, Object> roomUtilization(List<TimeTableSlot> scheduled, Set<String> classRooms,
                                                       PlanningRequest request) {
        Map<String, Resource> roomsByCode = new HashMap<>();
        Map<String, Long> occupiedByRoom = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (TimeTableSlot slot : scheduled) {
            if (slot.getRoom() != null && !slot.getRoom().isBlank() && classRooms.contains(slot.getRoom())) {
                occupiedByRoom.merge(slot.getRoom(), Duration.between(slot.getStartTime(), slot.getEndTime()).toMinutes(),
                        Long::sum);
            }
        }
        if (request != null && request.resources() != null) {
            request.resources().stream()
                    .filter(resource -> resource.id() != null && resource.id().regionMatches(
                            true, 0, "room:", 0, "room:".length()))
                    .forEach(resource -> roomsByCode.put(normalize(resource.id().substring("room:".length())), resource));
        }

        Map<String, eu.isygoit.dto.request.Calendar> calendarsById = new HashMap<>();
        if (request != null && request.calendars() != null) {
            request.calendars().stream().filter(calendar -> calendar.id() != null)
                    .forEach(calendar -> calendarsById.put(calendar.id(), calendar));
        }

        Map<String, Object> byRoom = new LinkedHashMap<>();
        long occupiedMinutes = 0;
        long availableMinutes = 0;
        for (Map.Entry<String, Long> entry : occupiedByRoom.entrySet()) {
            Resource resource = roomsByCode.get(normalize(entry.getKey()));
            Long roomAvailableMinutes = resource == null || request == null
                    ? null
                    : availableMinutes(request, calendarsById.get(resource.calendarId()));
            Double rate = roomAvailableMinutes == null || roomAvailableMinutes <= 0
                    ? null : (double) entry.getValue() / roomAvailableMinutes;
            Map<String, Object> room = new LinkedHashMap<>();
            room.put("occupiedMinutes", entry.getValue());
            room.put("availableMinutes", roomAvailableMinutes);
            room.put("rate", rate);
            byRoom.put(entry.getKey(), Collections.unmodifiableMap(room));
            if (roomAvailableMinutes != null && roomAvailableMinutes > 0) {
                occupiedMinutes += entry.getValue();
                availableMinutes += roomAvailableMinutes;
            }
        }

        Map<String, Object> quality = new LinkedHashMap<>();
        quality.put("occupiedMinutes", occupiedMinutes);
        quality.put("availableMinutes", availableMinutes == 0 ? null : availableMinutes);
        quality.put("rate", availableMinutes == 0 ? null : (double) occupiedMinutes / availableMinutes);
        quality.put("byRoom", Collections.unmodifiableMap(byRoom));
        return Collections.unmodifiableMap(quality);
    }

    private static long availableMinutes(PlanningRequest request, Calendar calendar) {
        if (request.horizon() == null) {
            return 0L;
        }
        Instant horizonStart = request.horizon().start();
        Instant horizonEnd = request.horizon().end();
        if (calendar == null) {
            return Duration.between(horizonStart, horizonEnd).toMinutes();
        }
        ZoneId zone = ZoneId.of(calendar.timezone() == null
                ? request.meta() == null ? "UTC" : request.meta().timezone()
                : calendar.timezone());
        List<TimeRange> available = new ArrayList<>();
        if (calendar.windows().isEmpty() && calendar.recurring().isEmpty()) {
            available.add(new TimeRange(horizonStart, horizonEnd));
        } else {
            calendar.windows().forEach(window -> addClipped(available, window, horizonStart, horizonEnd));
            calendar.recurring().forEach(window ->
                    addRecurring(available, window, zone, horizonStart, horizonEnd));
        }
        List<TimeRange> unavailable = new ArrayList<>();
        calendar.exceptions().forEach(window -> addClipped(unavailable, window, horizonStart, horizonEnd));
        calendar.breaks().forEach(window -> addRecurring(unavailable, window, zone, horizonStart, horizonEnd));
        List<TimeRange> remaining = subtract(merge(available), merge(unavailable));
        return remaining.stream().mapToLong(range -> Duration.between(range.start(), range.end()).toMinutes()).sum();
    }

    private static void addClipped(List<TimeRange> target, TimeWindow window, Instant horizonStart, Instant horizonEnd) {
        if (window != null && window.start() != null && window.end() != null) {
            addClipped(target, window.start(), window.end(), horizonStart, horizonEnd);
        }
    }

    private static void addRecurring(List<TimeRange> target, RecurringWindow window, ZoneId zone,
                                     Instant horizonStart, Instant horizonEnd) {
        if (window == null || window.from() == null || window.to() == null) {
            return;
        }
        LocalDate firstDate = horizonStart.atZone(zone).toLocalDate().minusDays(1);
        LocalDate lastDate = horizonEnd.atZone(zone).toLocalDate().plusDays(1);
        for (LocalDate date = firstDate; !date.isAfter(lastDate); date = date.plusDays(1)) {
            if ((!window.days().isEmpty() && !window.days().contains(date.getDayOfWeek()))
                    || (window.validFrom() != null && date.isBefore(window.validFrom()))
                    || (window.validTo() != null && date.isAfter(window.validTo()))) {
                continue;
            }
            LocalDate endDate = window.to().isAfter(window.from()) ? date : date.plusDays(1);
            Instant start = LocalDateTime.of(date, window.from()).atZone(zone).toInstant();
            Instant end = LocalDateTime.of(endDate, window.to()).atZone(zone).toInstant();
            addClipped(target, start, end, horizonStart, horizonEnd);
        }
    }

    private static void addClipped(List<TimeRange> target, Instant start, Instant end,
                                   Instant horizonStart, Instant horizonEnd) {
        Instant clippedStart = start.isAfter(horizonStart) ? start : horizonStart;
        Instant clippedEnd = end.isBefore(horizonEnd) ? end : horizonEnd;
        if (clippedStart.isBefore(clippedEnd)) {
            target.add(new TimeRange(clippedStart, clippedEnd));
        }
    }

    private static List<TimeRange> merge(List<TimeRange> ranges) {
        List<TimeRange> sorted = ranges.stream().sorted(Comparator.comparing(TimeRange::start)).toList();
        List<TimeRange> merged = new ArrayList<>();
        for (TimeRange range : sorted) {
            if (merged.isEmpty() || range.start().isAfter(merged.get(merged.size() - 1).end())) {
                merged.add(range);
                continue;
            }
            TimeRange previous = merged.remove(merged.size() - 1);
            Instant end = range.end().isAfter(previous.end()) ? range.end() : previous.end();
            merged.add(new TimeRange(previous.start(), end));
        }
        return merged;
    }

    private static List<TimeRange> subtract(List<TimeRange> available, List<TimeRange> unavailable) {
        List<TimeRange> remaining = new ArrayList<>();
        for (TimeRange window : available) {
            Instant cursor = window.start();
            for (TimeRange blocked : unavailable) {
                if (!blocked.end().isAfter(cursor)) {
                    continue;
                }
                if (!blocked.start().isBefore(window.end())) {
                    break;
                }
                if (blocked.start().isAfter(cursor)) {
                    remaining.add(new TimeRange(cursor,
                            blocked.start().isBefore(window.end()) ? blocked.start() : window.end()));
                }
                if (blocked.end().isAfter(cursor)) {
                    cursor = blocked.end();
                }
                if (!cursor.isBefore(window.end())) {
                    break;
                }
            }
            if (cursor.isBefore(window.end())) {
                remaining.add(new TimeRange(cursor, window.end()));
            }
        }
        return remaining;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private record TimeRange(Instant start, Instant end) {
    }

    private static Map<String, Object> preferenceQuality(SolveResult result, PlanningRequest request,
                                                          String schoolClass) {
        if (result == null || result.solution() == null || request == null
                || request.tasks() == null || request.tasks().isEmpty()) {
            Map<String, Object> unavailable = new LinkedHashMap<>();
            unavailable.put("rate", null);
            unavailable.put("evaluated", 0);
            return Collections.unmodifiableMap(unavailable);
        }
        Map<String, Assignment> assignments = new HashMap<>();
        result.solution().assignments().forEach(assignment -> assignments.put(assignment.taskId(), assignment));
        int evaluated = 0;
        int satisfied = 0;
        for (Task task : request.tasks()) {
            if (!belongsToClass(task, schoolClass)) {
                continue;
            }
            Assignment assignment = assignments.get(task.id());
            if (assignment == null) {
                continue;
            }
            for (Preference preference : task.preferences()) {
                evaluated++;
                if (preferenceSatisfied(preference, assignment)) {
                    satisfied++;
                }
            }
        }
        // The Pilot expresses preferences as SOFT preferred_windows constraints scoped by task tag (not as task
        // preferences): a covered task is satisfied unless the solver reported a violation of that constraint on it.
        java.util.Set<String> violated = new java.util.HashSet<>();
        result.solution().softViolations().forEach(violation ->
                violated.add(violation.constraintId() + "\u0000" + violation.taskId()));
        if (request.constraints() != null) {
            for (eu.isygoit.dto.request.Constraint constraint : request.constraints()) {
                if (constraint.enforcement() != eu.isygoit.enums.IEnumEnforcement.Types.SOFT
                        || !"preferred_windows".equals(constraint.type())
                        || constraint.scope() == null || !"tag".equals(constraint.scope().kind())) {
                    continue;
                }
                for (Task task : request.tasks()) {
                    if (!belongsToClass(task, schoolClass) || !assignments.containsKey(task.id())
                            || task.tags() == null || !task.tags().contains(constraint.scope().value())) {
                        continue;
                    }
                    evaluated++;
                    if (!violated.contains(constraint.id() + "\u0000" + task.id())) {
                        satisfied++;
                    }
                }
            }
        }
        Map<String, Object> quality = new LinkedHashMap<>();
        quality.put("rate", evaluated == 0 ? null : (double) satisfied / evaluated);
        quality.put("evaluated", evaluated);
        return Collections.unmodifiableMap(quality);
    }

    private static boolean belongsToClass(Task task, String schoolClass) {
        if (schoolClass == null) {
            return true;
        }
        Object classes = task.attributes().get("classes");
        return classes instanceof List<?> values
                && values.stream().anyMatch(value -> schoolClass.equalsIgnoreCase(String.valueOf(value)));
    }

    private static Set<String> taskIdsForClass(PlanningRequest request, String schoolClass) {
        if (request == null || request.tasks() == null) {
            return Set.of();
        }
        return request.tasks().stream()
                .filter(task -> belongsToClass(task, schoolClass))
                .map(Task::id)
                .collect(Collectors.toUnmodifiableSet());
    }

    private static boolean preferenceSatisfied(Preference preference, Assignment assignment) {
        if (preference == null || preference.kind() == null) {
            return false;
        }
        return switch (preference.kind()) {
            case RESOURCE -> preference.resourceId() != null && assignment.resources().stream()
                    .map(ResourceAssignment::resourceId)
                    .anyMatch(preference.resourceId()::equals);
            case START -> preference.start() != null && preference.start().equals(assignment.start());
        };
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
