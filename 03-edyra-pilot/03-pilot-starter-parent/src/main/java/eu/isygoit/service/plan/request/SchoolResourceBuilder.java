package eu.isygoit.service.plan.request;

import eu.isygoit.dto.request.*;
import eu.isygoit.dto.request.Calendar;
import eu.isygoit.dto.request.Resource;
import eu.isygoit.model.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

public final class SchoolResourceBuilder {

    private static final String TEACHER_RESOURCE = "teacher:";
    private static final String ROOM_RESOURCE = "room:";
    private static final String CLASS_RESOURCE = "class:";

    /**
     * Load metrics a teacher daily limit may use; lessons carry no breaks, so net and gross loads are equal.
     */
    private static final java.util.Set<String> LOAD_METRICS = java.util.Set.of("TICKS", "NET_TICKS", "NET_TICKS_SPLIT");

    private SchoolResourceBuilder() {
    }

    /**
     * True when the value (any case, surrounding spaces ignored) names a supported load metric.
     */
    static boolean isSupportedLoadMetric(String value) {
        return value != null && LOAD_METRICS.contains(value.trim().toUpperCase(java.util.Locale.ROOT));
    }

    /**
     * The configured metric when supported, TICKS (the historic behaviour) otherwise.
     */
    static String normalizeLoadMetric(String configured) {
        String value = configured == null ? "" : configured.trim().toUpperCase(java.util.Locale.ROOT);
        return LOAD_METRICS.contains(value) ? value : "TICKS";
    }

    public static BuiltResources build(List<SchoolClass> classes,
                                       Map<String, Teacher> teachersByCode,
                                       Map<String, TeacherPlanningProfile> profilesByTeacher,
                                       List<Room> rooms,
                                       Map<DayOfWeek, DayPlan> dayPlans,
                                       LocalDate weekStartDate,
                                       ZoneId zone,
                                       int tickSeconds,
                                       SchoolYear year,
                                       LabelCatalog labels,
                                       boolean simplified) {
        return build(classes, teachersByCode, profilesByTeacher, rooms, dayPlans, weekStartDate, zone, tickSeconds,
                year, labels, simplified, "TICKS");
    }

    /**
     * @param teacherLoadMetric plan core load metric of the teacher daily limit (TICKS, NET_TICKS or
     *                          NET_TICKS_SPLIT); anything else means TICKS
     */
    public static BuiltResources build(List<SchoolClass> classes,
                                       Map<String, Teacher> teachersByCode,
                                       Map<String, TeacherPlanningProfile> profilesByTeacher,
                                       List<Room> rooms,
                                       Map<DayOfWeek, DayPlan> dayPlans,
                                       LocalDate weekStartDate,
                                       ZoneId zone,
                                       int tickSeconds,
                                       SchoolYear year,
                                       LabelCatalog labels,
                                       boolean simplified,
                                       String teacherLoadMetric) {
        List<Calendar> calendars = new ArrayList<>();
        List<Resource> resources = new ArrayList<>();
        List<Constraint> constraints = new ArrayList<>();
        for (SchoolClass schoolClass : classes) {
            String resourceId = CLASS_RESOURCE + schoolClass.getCode();
            String calendarId = "calendar-class-" + safeId(schoolClass.getCode());
            calendars.add(CalendarBuilder.calendar(calendarId, "Class " + schoolClass.getCode(), zone,
                    CalendarBuilder.schoolWindows(dayPlans, Set.of())));
            resources.add(ResourceBuilder.build(resourceId, "class",
                    labels.label(schoolClass.getName(), schoolClass.getCode()), calendarId,
                    null, null, Set.of("class")));
        }

        Map<String, String> teacherCalendarIds = new HashMap<>();
        for (Teacher teacher : teachersByCode.values()) {
            if (!EligibilityBuilder.teacherEligibleForPlanning(teacher)) {
                continue;
            }
            TeacherPlanningProfile profile = profilesByTeacher.get(normalize(teacher.getCode()));
            List<RecurringWindow> windows = CalendarBuilder.teacherWindows(profile, dayPlans);
            if (windows.isEmpty()) {
                continue;
            }
            String resourceId = TEACHER_RESOURCE + teacher.getCode();
            String calendarId = "calendar-teacher-" + safeId(teacher.getCode());
            calendars.add(CalendarBuilder.calendar(calendarId, "Teacher " + teacher.getCode(), zone, windows));
            teacherCalendarIds.put(normalize(teacher.getCode()), calendarId);
            Integer maxWeeklyTicks = profile == null ? null
                    : minutesToTicks(profile.getMaxWeeklyMinutes(), tickSeconds);
            resources.add(ResourceBuilder.build(resourceId, "teacher", labels.teacherLabel(teacher), calendarId,
                    maxWeeklyTicks, null, Set.of("teacher")));
        }

        Map<String, String> roomCalendarIds = new HashMap<>();
        for (Room room : rooms) {
            List<RecurringWindow> windows = CalendarBuilder.roomWindows(room, dayPlans, year);
            if (windows.isEmpty()) {
                continue;
            }
            String resourceId = ROOM_RESOURCE + room.getCode();
            String calendarId = "calendar-room-" + safeId(room.getCode());
            calendars.add(CalendarBuilder.calendar(calendarId, "Room " + room.getCode(), zone, windows));
            roomCalendarIds.put(normalize(room.getCode()), calendarId);
            resources.add(ResourceBuilder.build(resourceId, "room",
                    labels.label(room.getName(), room.getCode()), calendarId,
                    null, null, Set.of("room")));
        }

        for (TeacherPlanningProfile profile : profilesByTeacher.values()) {
            String teacherId = TEACHER_RESOURCE + profile.getTeacher();
            if (!teacherCalendarIds.containsKey(normalize(profile.getTeacher()))) {
                continue;
            }
            if (profile.getMaxDailyMinutes() != null) {
                constraints.add(new Constraint(
                        "daily-load-" + safeId(profile.getTeacher()),
                        "max_load_per_period",
                        null,
                        new ConstraintScope("resource", teacherId),
                        Map.of("period", Map.of("unit", "DAY"),
                                "metric", normalizeLoadMetric(teacherLoadMetric),
                                "max", minutesToTicks(profile.getMaxDailyMinutes(), tickSeconds)),
                        null,
                        0,
                        null));
            }
            if (profile.getMaxDaysPerWeek() != null) {
                constraints.add(new Constraint(
                        "max-days-" + safeId(profile.getTeacher()),
                        "max_worked_periods",
                        null,
                        new ConstraintScope("resource", teacherId),
                        Map.of("period", Map.of("unit", "DAY"), "max", profile.getMaxDaysPerWeek()),
                        null,
                        0,
                        null));
            }
            if (profile.getMaxConsecutiveSessions() != null) {
                constraints.add(new Constraint(
                        "max-adjacent-sessions-" + safeId(profile.getTeacher()),
                        "max_adjacent_tasks",
                        null,
                        new ConstraintScope("resource", teacherId),
                        Map.of("max", profile.getMaxConsecutiveSessions()),
                        null,
                        0,
                        null));
            }
            if (!simplified) {
                ConstraintBuilder.addTeacherPreferredWindowConstraints(
                        profile, teacherId, dayPlans, weekStartDate, zone, constraints);
            }
        }
        return new BuiltResources(calendars, resources, teacherCalendarIds, roomCalendarIds, constraints);
    }

    private static String safeId(String value) {
        return value.replaceAll("[^A-Za-z0-9_-]", "_");
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private static Integer minutesToTicks(Integer minutes, int tickSeconds) {
        return minutes == null ? null : Math.toIntExact(minutes * 60L / tickSeconds);
    }

    public record BuiltResources(List<Calendar> calendars, List<Resource> resources,
                                 Map<String, String> teacherCalendarIds,
                                 Map<String, String> roomCalendarIds,
                                 List<Constraint> constraints) {
        public BuiltResources {
            calendars = List.copyOf(calendars);
            resources = List.copyOf(resources);
            teacherCalendarIds = Map.copyOf(teacherCalendarIds);
            roomCalendarIds = Map.copyOf(roomCalendarIds);
            constraints = List.copyOf(constraints);
        }
    }
}
