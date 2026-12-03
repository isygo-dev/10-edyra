package eu.isygoit.service.plan.request;

import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.dto.request.Constraint;
import eu.isygoit.dto.request.Horizon;
import eu.isygoit.dto.request.Slot;
import eu.isygoit.dto.request.Task;
import eu.isygoit.enums.IEnumEnforcement;
import eu.isygoit.exception.TimetablePlanException;
import eu.isygoit.model.*;
import eu.isygoit.service.TimetableCapacityDiagnostics;
import org.springframework.http.HttpStatus;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;

public final class RequirementPlanBuilder {

    /**
     * Share of the weekly capacity that pre-assignment may fill (the rest is slack for the time grid).
     */
    private static final double CAPACITY_HEADROOM = 0.9d;

    private RequirementPlanBuilder() {
    }

    public static BuiltRequirements build(List<TeachingRequirement> requirements, List<SchoolClass> classes,
                                          Map<String, Teacher> teachersByCode,
                                          List<Room> rooms,
                                          Map<String, String> teacherCalendarIds,
                                          Map<String, String> roomCalendarIds,
                                          Map<String, Integer> classSizes,
                                          Map<Long, Set<String>> equipmentCodesByRoom,
                                          Map<DayOfWeek, DayPlan> dayPlans,
                                          Map<DayOfWeek, List<Slot>> slotsByDay,
                                          TimeTableConfigurationDto configuration,
                                          Horizon horizon,
                                          SchoolYear year,
                                          LocalDate weekStartDate,
                                          ZoneId zone,
                                          SchoolPlanningData.Snapshot planningData,
                                          LabelCatalog labels,
                                          boolean simplified,
                                          boolean strict,
                                          boolean narrowRooms,
                                          boolean symmetryBreaking,
                                          boolean assignTeachers,
                                          Map<String, Long> teacherCapacityMinutes) {
        Map<String, Long> teacherMinutes = new java.util.HashMap<>();
        Map<String, Integer> homeRoomUse = new java.util.HashMap<>();
        for (SchoolClass schoolClass : classes) {
            if (schoolClass.getHomeRoom() != null && !schoolClass.getHomeRoom().isBlank()) {
                homeRoomUse.merge(normalize(schoolClass.getHomeRoom()), 1, Integer::sum);
            }
        }
        List<Task> tasks = new ArrayList<>();
        List<Constraint> constraints = new ArrayList<>();
        List<TimetablePlanException> problems = new ArrayList<>();
        Set<String> scheduledClassCodes = new HashSet<>();

        for (TeachingRequirement requirement : requirements) {
            if (requirement.getSessionsPerWeek() == null || requirement.getSessionsPerWeek() < 1
                    || requirement.getSessionDurationMinutes() == null
                    || requirement.getSessionDurationMinutes() < 1
                    || requirement.getConsecutiveSlots() != null
                    && requirement.getConsecutiveSlots() > requirement.getSessionsPerWeek()
                    || requirement.getMaxSessionsPerDay() != null
                    && requirement.getMaxSessionsPerDay() > requirement.getSessionsPerWeek()) {
                problems.add(badRequest("requirement.invalid",
                        new Object[]{labels.label(requirement.getName(), requirement.getCode())},
                        "Teaching requirement " + requirement.getCode()
                                + " has invalid weekly session counts or duration."));
                continue;
            }
            String requirementTag = "requirement-" + safeId(requirement.getCode());
            if (!simplified && requirement.getPreferredPeriod() != null) {
                List<eu.isygoit.dto.request.params.PreferredWindowsParams.Window> windows =
                        ConstraintBuilder.preferredPeriodWindows(requirement.getPreferredPeriod(),
                                configuration, dayPlans, weekStartDate, zone);
                if (!windows.isEmpty()) {
                    constraints.add(new Constraint(
                            "preferred-period-" + safeId(requirement.getCode()),
                            "preferred_windows",
                            IEnumEnforcement.Types.SOFT,
                            new eu.isygoit.dto.request.ConstraintScope("tag", requirementTag),
                            Map.of("windows", ConstraintBuilder.windowParams(windows)),
                            null,
                            1,
                            0));
                }
            }
            List<SchoolClass> targetClasses = classes.stream()
                    .filter(schoolClass -> same(schoolClass.getSchoolLevel(), requirement.getSchoolLevel()))
                    .toList();
            if (targetClasses.isEmpty()) {
                problems.add(badRequest("requirement.noClass",
                        new Object[]{labels.label(requirement.getName(), requirement.getCode()),
                                RequestDiagnostics.levelLabel(planningData, requirement.getSchoolLevel()),
                                labels.label(year.getName(), year.getCode())},
                        "Teaching requirement " + requirement.getCode()
                                + " does not target an active class at school level "
                                + requirement.getSchoolLevel() + " in the selected year."));
                continue;
            }
            targetClasses.forEach(schoolClass -> scheduledClassCodes.add(normalize(schoolClass.getCode())));
            for (SchoolClass targetClass : targetClasses) {
                Integer expectedHeadcount = classSizes.get(normalize(targetClass.getCode()));
                List<String> teacherIds = EligibilityBuilder.eligibleTeachers(
                        requirement, List.of(targetClass), teachersByCode, teacherCalendarIds);
                if (teacherIds.isEmpty()) {
                    problems.add(badRequest("requirement.noTeacher",
                            RequestDiagnostics.teacherEligibilityArgs(planningData, requirement, targetClass,
                                    teachersByCode, teacherCalendarIds, labels),
                            "No available qualified teacher matches teaching requirement "
                                    + requirement.getCode() + " for class " + targetClass.getCode() + "."));
                    continue;
                }
                if (assignTeachers && teacherIds.size() > 1
                        && (requirement.getCandidateTeacherCodes() == null
                        || requirement.getCandidateTeacherCodes().isEmpty())) {
                    // One teacher per (requirement, class) chosen up front, instead of an interchangeable pool per
                    // lesson. A teacher may teach MANY classes, as long as the weekly availability allows it: only
                    // qualified teachers whose remaining weekly capacity (90 % of it, to leave room for the grid)
                    // covers this requirement are candidates, and the one with the lowest utilisation wins. When no
                    // teacher has the capacity left the full pool is kept and the solver decides. Fast / balanced
                    // levels only, never in the simplified retry.
                    long weekly = (long) requirement.getSessionsPerWeek() * requirement.getSessionDurationMinutes();
                    List<String> withCapacity = teacherIds.stream()
                            .filter(id -> hasCapacity(id, weekly, teacherMinutes, teacherCapacityMinutes))
                            .toList();
                    if (!withCapacity.isEmpty()) {
                        String chosenTeacher = withCapacity.stream()
                                .min(java.util.Comparator.<String>comparingDouble(
                                                id -> utilisation(id, teacherMinutes, teacherCapacityMinutes))
                                        .thenComparing(String.CASE_INSENSITIVE_ORDER))
                                .orElse(withCapacity.get(0));
                        teacherMinutes.merge(chosenTeacher, weekly, Long::sum);
                        teacherIds = List.of(chosenTeacher);
                    }
                }
                List<String> roomIds = EligibilityBuilder.eligibleRooms(
                        requirement, expectedHeadcount, rooms, roomCalendarIds, equipmentCodesByRoom);
                if (roomIds.isEmpty()) {
                    problems.add(badRequest("requirement.noRoom",
                            RequestDiagnostics.roomEligibilityArgs(planningData, requirement, targetClass,
                                    expectedHeadcount, rooms, roomCalendarIds, equipmentCodesByRoom, labels),
                            "No available room matches teaching requirement " + requirement.getCode()
                                    + " for class " + targetClass.getCode() + "."));
                    continue;
                }
                if (narrowRooms) {
                    roomIds = EligibilityBuilder.narrowRooms(requirement, targetClass, roomIds, rooms, homeRoomUse);
                }
                int duration = requirement.getSessionDurationMinutes();
                List<String> eligibleSlots = slotsByDay.values().stream().flatMap(Collection::stream)
                        .filter(slot -> ChronoUnit.SECONDS.between(slot.start(), slot.end()) >= duration * 60L)
                        .map(Slot::id)
                        .toList();
                if (eligibleSlots.isEmpty()) {
                    long longestSlotMinutes = slotsByDay.values().stream().flatMap(Collection::stream)
                            .mapToLong(slot -> ChronoUnit.SECONDS.between(slot.start(), slot.end()) / 60)
                            .max().orElse(0);
                    problems.add(badRequest("requirement.noSlot",
                            new Object[]{labels.label(requirement.getName(), requirement.getCode()),
                                    labels.label(targetClass.getName(), targetClass.getCode()), duration,
                                    longestSlotMinutes},
                            "No school-day slot can fit the duration of teaching requirement "
                                    + requirement.getCode() + "."));
                    continue;
                }
                String pairTag = requirementTag + "-class-" + safeId(targetClass.getCode());
                ConstraintBuilder.addPairConstraints(
                        requirement, targetClass, pairTag, constraints, simplified, strict);
                for (int session = 1; session <= requirement.getSessionsPerWeek(); session++) {
                    tasks.add(TaskBuilder.build(requirement, targetClass, session, teacherIds, roomIds, eligibleSlots,
                            expectedHeadcount, requirementTag, pairTag, horizon.tickSeconds(), symmetryBreaking));
                }
            }
        }

        List<String> missingClasses = classes.stream()
                .filter(schoolClass -> !scheduledClassCodes.contains(normalize(schoolClass.getCode())))
                .map(schoolClass -> labels.label(schoolClass.getName(), schoolClass.getCode()) + " — "
                        + RequestDiagnostics.levelLabel(planningData, schoolClass.getSchoolLevel()))
                .toList();
        if (!missingClasses.isEmpty()) {
            problems.add(badRequest("classes.uncovered", new Object[]{String.join("\n- ", missingClasses)},
                    "Every active class needs at least one teaching requirement before generation. "
                            + "Missing class codes and levels: " + String.join(", ", missingClasses)));
        }
        return new BuiltRequirements(tasks, constraints, scheduledClassCodes, problems);
    }

    public static void throwIfInvalid(BuiltRequirements built, SchoolPlanningData.Snapshot planningData,
                                      Horizon horizon, List<Slot> slots, List<eu.isygoit.dto.request.Calendar> calendars,
                                      List<eu.isygoit.dto.request.Resource> resources,
                                      List<Constraint> constraints, LabelCatalog labels) {
        List<TimetablePlanException> problems = new ArrayList<>(built.problems());
        if (problems.isEmpty()) {
            problems.addAll(TimetableCapacityDiagnostics.capacityProblems(planningData, horizon, slots, calendars,
                    resources, built.tasks(), constraints, labels));
        }
        if (problems.size() == 1) {
            throw problems.get(0);
        }
        if (!problems.isEmpty()) {
            throw TimetablePlanException.problems(problems);
        }
    }

    private static TimetablePlanException badRequest(String code, Object[] args, String message) {
        return new TimetablePlanException(HttpStatus.BAD_REQUEST, code, message, args);
    }

    /**
     * A teacher with an unknown capacity (dated or period-limited calendar) is treated as having room.
     */
    private static boolean hasCapacity(String teacherId, long weeklyMinutes, Map<String, Long> assigned,
                                       Map<String, Long> capacityMinutes) {
        Long capacity = capacityMinutes == null ? null : capacityMinutes.get(teacherId);
        if (capacity == null) {
            return true;
        }
        return assigned.getOrDefault(teacherId, 0L) + weeklyMinutes <= capacity * CAPACITY_HEADROOM;
    }

    private static double utilisation(String teacherId, Map<String, Long> assigned, Map<String, Long> capacityMinutes) {
        long used = assigned.getOrDefault(teacherId, 0L);
        Long capacity = capacityMinutes == null ? null : capacityMinutes.get(teacherId);
        return capacity == null || capacity <= 0 ? used : (double) used / capacity;
    }

    private static boolean same(String first, String second) {
        return first != null && second != null && first.equalsIgnoreCase(second);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private static String safeId(String value) {
        return value.replaceAll("[^A-Za-z0-9_-]", "_");
    }

    public record BuiltRequirements(List<Task> tasks, List<Constraint> constraints,
                                    Set<String> scheduledClassCodes,
                                    List<TimetablePlanException> problems) {
        public BuiltRequirements {
            tasks = List.copyOf(tasks);
            constraints = List.copyOf(constraints);
            scheduledClassCodes = Set.copyOf(scheduledClassCodes);
            problems = List.copyOf(problems);
        }
    }
}
