package eu.isygoit.service.plan.request;

import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.dto.request.Constraint;
import eu.isygoit.dto.request.ConstraintScope;
import eu.isygoit.dto.request.PrecedenceRef;
import eu.isygoit.dto.request.RelaxationPolicy;
import eu.isygoit.dto.request.params.PreferredWindowsParams;
import eu.isygoit.enums.IEnumEnforcement;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.model.TeacherPlanningProfile;
import eu.isygoit.model.TeacherWeeklyTimeRule;
import eu.isygoit.model.TeachingRequirement;

import java.time.Duration;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class ConstraintBuilder {

    public static final String SAME_TEACHER_PREFIX = "same-teacher-";

    private ConstraintBuilder() {
    }

    public static void addPairConstraints(TeachingRequirement requirement, SchoolClass schoolClass, String pairTag,
                                         List<Constraint> constraints, boolean simplified, boolean strict) {
        String suffix = safeId(requirement.getCode()) + "-" + safeId(schoolClass.getCode());
        if (requirement.getMaxSessionsPerDay() != null) {
            constraints.add(new Constraint(
                    "max-sessions-per-day-" + suffix,
                    "max_tasks_per_period",
                    null,
                    new ConstraintScope("tag", pairTag),
                    Map.of("period", Map.of("unit", "DAY"), "max", requirement.getMaxSessionsPerDay()),
                    null,
                    0,
                    null));
        }
        if (!simplified && requirement.getSessionsPerWeek() != null && requirement.getSessionsPerWeek() > 1) {
            constraints.add(new Constraint(
                    SAME_TEACHER_PREFIX + suffix,
                    "same_resource",
                    strict ? IEnumEnforcement.Types.STRICTLY_REQUIRED
                            : IEnumEnforcement.Types.RELAXABLE_WITH_AUTHORIZATION,
                    new ConstraintScope("tag", pairTag),
                    Map.of("role", "teacher"),
                    strict ? null : new RelaxationPolicy(true, 0, 1.0),
                    0,
                    null));
        }
    }

    public static void addTeacherPreferredWindowConstraints(TeacherPlanningProfile profile, String teacherId,
                                                            Map<DayOfWeek, DayPlan> dayPlans,
                                                            LocalDate weekStartDate, ZoneId zone,
                                                            List<Constraint> constraints) {
        if (profile.getWeeklyRules() == null) {
            return;
        }

        int ruleIndex = 0;
        for (TeacherWeeklyTimeRule rule : profile.getWeeklyRules()) {
            if (rule == null || rule.getType() != TeacherWeeklyTimeRule.Type.PREFERRED
                    || !"DEFAULT".equalsIgnoreCase(defaultPattern(rule.getWeekPattern()))
                    || rule.getDayOfWeek() == null || rule.getStartTime() == null || rule.getEndTime() == null
                    || !CalendarBuilder.workingDay(profile, rule.getDayOfWeek())
                    || !dayPlans.containsKey(rule.getDayOfWeek())) {
                ruleIndex++;
                continue;
            }
            DayPlan dayPlan = dayPlans.get(rule.getDayOfWeek());
            List<TimeRange> preference = TimeRanges.intersect(dayPlan.windows(),
                    List.of(new TimeRange(rule.getStartTime(), rule.getEndTime())));
            List<PreferredWindowsParams.Window> windows = CalendarBuilder.absoluteWindows(
                    rule.getDayOfWeek(), preference, weekStartDate, zone);
            if (!windows.isEmpty()) {
                constraints.add(new Constraint(
                        "teacher-preferred-" + safeId(profile.getTeacher()) + "-" + ruleIndex,
                        "preferred_windows",
                        IEnumEnforcement.Types.SOFT,
                        ConstraintScope.all(),
                        Map.of("windows", windowParams(windows), "resourceId", teacherId),
                        null,
                        rule.getWeight() == null ? 1 : rule.getWeight(),
                        0));
            }
            ruleIndex++;
        }
    }

    public static List<PrecedenceRef> consecutiveSessionPredecessors(TeachingRequirement requirement, int session,
                                                                     String classCode) {
        if (requirement.getConsecutiveSlots() == null || session <= 1
                || session > requirement.getConsecutiveSlots()) {
            return List.of();
        }
        return List.of(new PrecedenceRef(
                "requirement-" + requirement.getId() + "-session-" + (session - 1)
                        + "-class-" + safeId(classCode),
                PrecedenceRef.Type.FINISH_START, 0, 0, null));
    }

    /**
     * Symmetry cut between the interchangeable weekly sessions of one (requirement, class): sessions that are NOT part of
     * the consecutive block are identical tasks (same teachers, rooms, slots, duration), so any plan can be re-labelled
     * so that session {@code k+1} starts after session {@code k} ends. The class resource is unary, so two sessions of
     * the same class never overlap and such an order always exists: no plan is lost, only equivalent permutations.
     * Sessions {@code 1..consecutiveSlots} keep their own (adjacency) edges and are not touched.
     */
    public static List<PrecedenceRef> symmetryPredecessors(TeachingRequirement requirement, int session,
                                                           String classCode) {
        int block = requirement.getConsecutiveSlots() != null && requirement.getConsecutiveSlots() >= 2
                ? requirement.getConsecutiveSlots() : 0;
        if (session < block + 2) {
            return List.of();
        }
        return List.of(new PrecedenceRef(
                "requirement-" + requirement.getId() + "-session-" + (session - 1)
                        + "-class-" + safeId(classCode),
                PrecedenceRef.Type.FINISH_START, 0, null, null));
    }

    public static List<PreferredWindowsParams.Window> preferredPeriodWindows(
            TeachingRequirement.PreferredPeriod preferredPeriod,
            TimeTableConfigurationDto configuration, Map<DayOfWeek, DayPlan> dayPlans,
            LocalDate weekStartDate, ZoneId zone) {
        List<PreferredWindowsParams.Window> result = new ArrayList<>();
        for (Map.Entry<DayOfWeek, DayPlan> entry : dayPlans.entrySet()) {
            TimeTableConfigurationDto.DaySchedule schedule = configuration.getDaySchedules().stream()
                    .filter(item -> Boolean.TRUE.equals(item.getActive())
                            && item.getDayOfWeek() == entry.getKey()
                            && "DEFAULT".equalsIgnoreCase(defaultPattern(item.getWeekPattern())))
                    .findFirst().orElse(null);
            if (schedule == null) {
                continue;
            }
            TimeTableConfigurationDto.BreakPeriod lunch = schedule.getBreaks() == null ? null
                    : schedule.getBreaks().stream().filter(Objects::nonNull)
                    .filter(item -> item.getType() == TimeTableConfigurationDto.BreakType.LUNCH)
                    .min(Comparator.comparing(TimeTableConfigurationDto.BreakPeriod::getStartTime))
                    .orElse(null);
            LocalTime boundary = lunch == null
                    ? schedule.getStartTime().plus(Duration.between(schedule.getStartTime(),
                    schedule.getEndTime()).dividedBy(2))
                    : preferredPeriod == TeachingRequirement.PreferredPeriod.MORNING
                    ? lunch.getStartTime() : lunch.getEndTime();
            TimeRange preferred = preferredPeriod == TeachingRequirement.PreferredPeriod.MORNING
                    ? new TimeRange(schedule.getStartTime(), boundary)
                    : new TimeRange(boundary, schedule.getEndTime());
            List<TimeRange> dailyWindows = TimeRanges.intersect(entry.getValue().windows(), List.of(preferred));
            result.addAll(CalendarBuilder.absoluteWindows(entry.getKey(), dailyWindows, weekStartDate, zone));
        }
        return result;
    }

    public static List<Map<String, Object>> windowParams(List<PreferredWindowsParams.Window> windows) {
        return windows.stream().map(window -> Map.<String, Object>of(
                "start", window.start(), "end", window.end())).toList();
    }

    private static String defaultPattern(String pattern) {
        return pattern == null || pattern.isBlank() ? "DEFAULT" : pattern.trim();
    }

    private static String safeId(String value) {
        return value.replaceAll("[^A-Za-z0-9_-]", "_");
    }
}
