package eu.isygoit.service.plan.request;

import eu.isygoit.dto.request.Calendar;
import eu.isygoit.dto.request.Constraint;
import eu.isygoit.dto.request.ConstraintScope;
import eu.isygoit.dto.request.RecurringWindow;
import eu.isygoit.dto.request.Resource;
import eu.isygoit.model.Room;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.model.Teacher;
import eu.isygoit.model.TeacherPlanningProfile;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class SchoolResourceBuilder {

    private static final String TEACHER_RESOURCE = "teacher:";
    private static final String ROOM_RESOURCE = "room:";
    private static final String CLASS_RESOURCE = "class:";

    private SchoolResourceBuilder() {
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
                                "metric", "TICKS",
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
