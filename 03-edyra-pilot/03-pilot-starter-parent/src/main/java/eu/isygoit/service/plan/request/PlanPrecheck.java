package eu.isygoit.service.plan.request;

import eu.isygoit.dto.data.PlanIssue;
import eu.isygoit.dto.data.TimetablePlanPrecheckCheckDto;
import eu.isygoit.dto.data.TimetablePlanRequestSummaryDto;
import eu.isygoit.dto.request.Calendar;
import eu.isygoit.dto.request.PlanningRequest;
import eu.isygoit.dto.request.RecurringWindow;
import eu.isygoit.dto.request.Resource;
import eu.isygoit.dto.request.ResourceRequirement;
import eu.isygoit.dto.request.ResourceSelector;
import eu.isygoit.dto.request.Task;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public final class PlanPrecheck {

    private static final long SECONDS_PER_WEEK = 7L * 24 * 60 * 60;
    private static final Set<DayOfWeek> DEFAULT_WORKING_DAYS = Set.of(
            DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);

    public List<PlanIssue> check(String schoolYear, PlanningRequest request) {
        return analyze(schoolYear, request).issues();
    }

    public Result analyze(String schoolYear, PlanningRequest request) {
        if (request == null) {
            return new Result(List.of(issue("REQUEST_MISSING", "REQUEST", "",
                    "Planning request was not created.", List.of(),
                    "timetable.plan.precheck.fix.request", null, "")), List.of(), null);
        }

        Map<String, Resource> resourcesById = new HashMap<>();
        request.resources().forEach(resource -> resourcesById.put(resource.id(), resource));
        Map<String, Calendar> calendarsById = new HashMap<>();
        request.calendars().forEach(calendar -> calendarsById.put(calendar.id(), calendar));

        List<PlanIssue> issues = new ArrayList<>();
        List<TimetablePlanPrecheckCheckDto> checks = new ArrayList<>();
        checkTaskEligibility(schoolYear, request, resourcesById, issues);

        Map<String, Long> capacitiesByResource = new HashMap<>();
        for (Resource resource : request.resources()) {
            capacitiesByResource.put(resource.id(),
                    weeklyCapacitySeconds(resource, calendarsById, request.horizon().tickSeconds()));
        }

        List<Resource> teachers = resourcesOfType(request.resources(), "teacher");
        List<Resource> classes = resourcesOfType(request.resources(), "class");
        List<Resource> rooms = resourcesOfType(request.resources(), "room");
        long totalDemandSeconds = requiredTeachingSeconds(request);
        Long teacherCapacity = totalCapacitySeconds(teachers, capacitiesByResource);
        Long classCapacity = totalCapacitySeconds(classes, capacitiesByResource);
        Long roomCapacity = totalCapacitySeconds(rooms, capacitiesByResource);

        addCapacityCheck(schoolYear, checks, issues, "GLOBAL_TEACHER_CAPACITY",
                "timetable.plan.precheck.check.globalTeacherCapacity",
                "timetable.plan.precheck.scope.allLessons", "TEACHER", totalDemandSeconds, teacherCapacity,
                "timetable.plan.precheck.fix.teacherCapacity");
        addCapacityCheck(schoolYear, checks, issues, "GLOBAL_CLASS_CAPACITY",
                "timetable.plan.precheck.check.globalClassCapacity",
                "timetable.plan.precheck.scope.allLessons", "CLASS", totalDemandSeconds, classCapacity,
                "timetable.plan.precheck.fix.classCapacity");
        addCapacityCheck(schoolYear, checks, issues, "GLOBAL_ROOM_CAPACITY",
                "timetable.plan.precheck.check.globalRoomCapacity",
                "timetable.plan.precheck.scope.allLessons", "ROOM", totalDemandSeconds, roomCapacity,
                "timetable.plan.precheck.fix.roomCapacity");

        Map<String, Long> classDemand = new LinkedHashMap<>();
        Map<String, String> classLabels = new LinkedHashMap<>();
        Map<String, DemandGroup> subjectDemand = new LinkedHashMap<>();
        Map<String, DemandGroup> subjectClassDemand = new LinkedHashMap<>();
        collectGroupedDemand(request, resourcesById, classDemand, classLabels, subjectDemand,
                subjectClassDemand);

        classDemand.forEach((classCode, requiredSeconds) -> {
            String resourceId = "class:" + classCode;
            Long available = capacitiesByResource.get(resourceId);
            addCapacityCheck(schoolYear, checks, issues, "CLASS_CAPACITY",
                    "timetable.plan.precheck.check.classCapacity",
                    classLabels.getOrDefault(classCode, classCode), "CLASS", requiredSeconds, available,
                    "timetable.plan.precheck.fix.classCapacity");
        });
        subjectDemand.forEach((subject, demand) ->
                addCapacityCheck(schoolYear, checks, issues, "SUBJECT_TEACHER_CAPACITY",
                        "timetable.plan.precheck.check.subjectTeacherCapacity", demand.label,
                        "TEACHER", demand.requiredSeconds,
                        totalCapacitySeconds(demand.teacherIds, capacitiesByResource),
                        "timetable.plan.precheck.fix.teacherCapacity"));
        subjectClassDemand.forEach((group, demand) -> {
            addCapacityCheck(schoolYear, checks, issues, "SUBJECT_CLASS_TEACHER_CAPACITY",
                    "timetable.plan.precheck.check.subjectClassTeacherCapacity", demand.label,
                    "TEACHER", demand.requiredSeconds,
                    totalCapacitySeconds(demand.teacherIds, capacitiesByResource),
                    "timetable.plan.precheck.fix.teacherCapacity");
            addCapacityCheck(schoolYear, checks, issues, "SUBJECT_CLASS_ROOM_CAPACITY",
                    "timetable.plan.precheck.check.subjectClassRoomCapacity", demand.label,
                    "ROOM", demand.requiredSeconds,
                    totalCapacitySeconds(demand.roomIds, capacitiesByResource),
                    "timetable.plan.precheck.fix.roomCapacity");
        });

        TimetablePlanRequestSummaryDto summary = requestSummary(schoolYear, request, totalDemandSeconds,
                teachers.size(), classes.size(), rooms.size(), teacherCapacity, classCapacity, roomCapacity);
        return new Result(issues, checks, summary);
    }

    private static void checkTaskEligibility(String schoolYear, PlanningRequest request,
                                             Map<String, Resource> resourcesById, List<PlanIssue> issues) {
        for (int taskIndex = 0; taskIndex < request.tasks().size(); taskIndex++) {
            Task task = request.tasks().get(taskIndex);
            List<ResourceRequirement> requirements = task.effectiveRequirements();
            for (int requirementIndex = 0; requirementIndex < requirements.size(); requirementIndex++) {
                ResourceRequirement requirement = requirements.get(requirementIndex);
                int candidateCount = candidates(requirement.selector(), resourcesById).size();
                if (candidateCount >= requirement.count()) {
                    continue;
                }
                String classLabel = text(task.attributes().get("classLabel"), "");
                String requirementLabel = text(task.attributes().get("requirementLabel"),
                        text(task.name(), task.id()));
                String entityCode = classLabel.isBlank()
                        ? requirementLabel : requirementLabel + " — " + classLabel;
                List<String> args = List.of(requirementLabel, requirement.role(),
                        String.valueOf(requirement.count()), String.valueOf(candidateCount));
                issues.add(new PlanIssue(
                        "NO_ELIGIBLE_RESOURCES",
                        "ERROR",
                        requirement.role(),
                        entityCode,
                        "timetable.plan.precheck.noEligibleResources",
                        "The lesson has fewer eligible resources than its requirement needs.",
                        args,
                        "timetable.plan.precheck.fix.resources",
                        deepLink(schoolYear),
                        "tasks[" + taskIndex + "].requirements[" + requirementIndex + "]"));
            }
        }
    }

    private static void collectGroupedDemand(PlanningRequest request, Map<String, Resource> resourcesById,
                                             Map<String, Long> classDemand, Map<String, String> classLabels,
                                             Map<String, DemandGroup> subjectDemand,
                                             Map<String, DemandGroup> subjectClassDemand) {
        for (Task task : request.tasks()) {
            if (!task.requiredTask() || task.duration() == null) {
                continue;
            }
            long taskSeconds = task.duration().longValue() * request.horizon().tickSeconds();
            String subjectCode = text(task.attributes().get("subjectCode"),
                    text(task.attributes().get("requirementCode"), text(task.name(), task.id())));
            String subjectName = text(task.attributes().get("subjectName"),
                    text(task.attributes().get("requirementLabel"), subjectCode));
            String subjectLabel = subjectName.equals(subjectCode)
                    ? subjectName : subjectName + " (" + subjectCode + ")";
            Set<String> teacherIds = eligibleResourceIds(task, "teacher", "teacher", resourcesById);
            Set<String> roomIds = eligibleResourceIds(task, "room", "room", resourcesById);
            DemandGroup subjectGroup = subjectDemand.computeIfAbsent(subjectCode,
                    ignored -> new DemandGroup(subjectLabel));
            subjectGroup.add(taskSeconds, teacherIds, roomIds);

            for (String classCode : classCodes(task)) {
                classDemand.merge(classCode, taskSeconds, Long::sum);
                String classLabel = text(task.attributes().get("classLabel"), classCode);
                classLabels.putIfAbsent(classCode, classLabel);
                String key = subjectCode + "\u0000" + classCode;
                DemandGroup subjectClassGroup = subjectClassDemand.computeIfAbsent(key,
                        ignored -> new DemandGroup(subjectLabel + " — " + classLabel));
                subjectClassGroup.add(taskSeconds, teacherIds, roomIds);
            }
        }
    }

    private static Set<String> classCodes(Task task) {
        Object value = task.attributes().get("classes");
        if (!(value instanceof Collection<?> values)) {
            return Set.of();
        }
        Set<String> codes = new HashSet<>();
        values.stream().filter(item -> item != null && StringUtils.hasText(item.toString()))
                .map(Object::toString).forEach(codes::add);
        return codes;
    }

    private static Set<String> eligibleResourceIds(Task task, String role, String resourceType,
                                                   Map<String, Resource> resourcesById) {
        Set<String> ids = new HashSet<>();
        for (ResourceRequirement requirement : task.effectiveRequirements()) {
            if (!role.equalsIgnoreCase(requirement.role())) {
                continue;
            }
            candidates(requirement.selector(), resourcesById).stream()
                    .filter(resource -> resourceType.equalsIgnoreCase(resource.typeId()))
                    .map(Resource::id)
                    .forEach(ids::add);
        }
        return ids;
    }

    private static void addCapacityCheck(String schoolYear, List<TimetablePlanPrecheckCheckDto> checks,
                                         List<PlanIssue> issues, String code, String labelKey, String scope,
                                         String entityKind, long requiredSeconds, Long availableSeconds,
                                         String fixHint) {
        String severity = availableSeconds == null ? "WARNING"
                : availableSeconds < requiredSeconds ? "ERROR" : "PASS";
        long requiredMinutes = ceilMinutes(requiredSeconds);
        Long availableMinutes = availableSeconds == null ? null : availableSeconds / 60;
        String detailKey = availableSeconds == null
                ? "timetable.plan.precheck.capacity.unknown"
                : "ERROR".equals(severity) ? "timetable.plan.precheck.capacity.shortage"
                : "timetable.plan.precheck.capacity.pass";
        checks.add(new TimetablePlanPrecheckCheckDto(code, severity, labelKey, scope, requiredMinutes,
                availableMinutes, detailKey, "ERROR".equals(severity) ? fixHint : ""));
        if ("ERROR".equals(severity)) {
            long gapMinutes = ceilMinutes(requiredSeconds - availableSeconds);
            issues.add(new PlanIssue(
                    "INSUFFICIENT_CAPACITY",
                    "ERROR",
                    entityKind,
                    scope,
                    "timetable.plan.precheck.capacity.issue",
                    "Weekly demand for " + scope + " is " + requiredMinutes + " minutes; available capacity is "
                            + availableMinutes + " minutes (short by " + gapMinutes + ").",
                    List.of(scope, String.valueOf(requiredMinutes), String.valueOf(availableMinutes),
                            String.valueOf(gapMinutes)),
                    fixHint,
                    deepLink(schoolYear),
                    ""));
        }
    }

    private static TimetablePlanRequestSummaryDto requestSummary(String schoolYear, PlanningRequest request,
                                                                  long requiredSeconds,
                                                                  int teacherCount, int classCount, int roomCount,
                                                                  Long teacherCapacitySeconds,
                                                                  Long classCapacitySeconds,
                                                                  Long roomCapacitySeconds) {
        var solver = request.solverOptions();
        return new TimetablePlanRequestSummaryDto(
                schoolYear,
                request.meta() == null ? null : request.meta().timezone(),
                classCount,
                teacherCount,
                roomCount,
                request.resources().size(),
                request.tasks().size(),
                request.slots().size(),
                request.constraints().size(),
                request.objectives().size(),
                ceilMinutes(requiredSeconds),
                minutes(teacherCapacitySeconds),
                minutes(classCapacitySeconds),
                minutes(roomCapacitySeconds),
                request.horizon().tickSeconds(),
                request.horizon().start(),
                request.horizon().end(),
                solver.engine(),
                solver.profile().name(),
                solver.feasibilityMode().name(),
                solver.maxTimeSeconds(),
                solver.numWorkers(),
                solver.gapTolerance(),
                solver.deterministic());
    }

    private static List<Resource> resourcesOfType(List<Resource> resources, String type) {
        return resources.stream().filter(resource -> type.equalsIgnoreCase(resource.typeId())).toList();
    }

    private static Long totalCapacitySeconds(List<Resource> resources, Map<String, Long> capacitiesByResource) {
        long total = 0;
        for (Resource resource : resources) {
            Long capacity = capacitiesByResource.get(resource.id());
            if (capacity == null) {
                return null;
            }
            total += capacity;
        }
        return total;
    }

    private static Long totalCapacitySeconds(Set<String> resourceIds, Map<String, Long> capacitiesByResource) {
        long total = 0;
        for (String resourceId : resourceIds) {
            Long capacity = capacitiesByResource.get(resourceId);
            if (capacity == null) {
                return null;
            }
            total += capacity;
        }
        return total;
    }

    private static long requiredTeachingSeconds(PlanningRequest request) {
        return request.tasks().stream()
                .filter(Task::requiredTask)
                .filter(task -> task.duration() != null)
                .mapToLong(task -> task.duration().longValue() * request.horizon().tickSeconds())
                .sum();
    }

    private static Long weeklyCapacitySeconds(Resource resource, Map<String, Calendar> calendarsById,
                                              int tickSeconds) {
        Calendar calendar = StringUtils.hasText(resource.calendarId())
                ? calendarsById.get(resource.calendarId()) : null;
        List<RecurringWindow> recurring;
        List<RecurringWindow> breaks = calendar == null ? List.of() : calendar.breaks();
        if (calendar == null || calendar.recurring().isEmpty() && calendar.windows().isEmpty()) {
            if (isTeacherOrClass(resource)) {
                recurring = defaultSchoolWindows();
            } else if (calendar == null) {
                return cappedCapacity(SECONDS_PER_WEEK, resource.maxLoadTicks(), tickSeconds);
            } else {
                recurring = List.of();
            }
        } else if (!calendar.windows().isEmpty()) {
            return null;
        } else {
            recurring = calendar.recurring();
        }
        if (recurring.stream().anyMatch(window -> window.validFrom() != null || window.validTo() != null)) {
            return null;
        }
        EnumMap<DayOfWeek, List<Interval>> workingByDay = intervalsByDay(recurring, recurring.isEmpty());
        EnumMap<DayOfWeek, List<Interval>> breaksByDay = intervalsByDay(breaks, false);
        long seconds = 0;
        for (DayOfWeek day : DayOfWeek.values()) {
            List<Interval> working = merge(workingByDay.get(day));
            List<Interval> dayBreaks = merge(breaksByDay.get(day));
            seconds += (unionLength(working) - intersectionLength(working, dayBreaks)) * 60;
        }
        return cappedCapacity(seconds, resource.maxLoadTicks(), tickSeconds);
    }

    private static boolean isTeacherOrClass(Resource resource) {
        return "teacher".equalsIgnoreCase(resource.typeId()) || "class".equalsIgnoreCase(resource.typeId());
    }

    private static List<RecurringWindow> defaultSchoolWindows() {
        return List.of(new RecurringWindow(DEFAULT_WORKING_DAYS, LocalTime.of(8, 0),
                LocalTime.of(17, 0), null, null));
    }

    private static Long cappedCapacity(long seconds, Integer maxLoadTicks, int tickSeconds) {
        if (maxLoadTicks == null) {
            return seconds;
        }
        return Math.min(seconds, maxLoadTicks.longValue() * tickSeconds);
    }

    private static EnumMap<DayOfWeek, List<Interval>> intervalsByDay(List<RecurringWindow> windows,
                                                                     boolean allDayWhenEmpty) {
        EnumMap<DayOfWeek, List<Interval>> result = new EnumMap<>(DayOfWeek.class);
        for (DayOfWeek day : DayOfWeek.values()) {
            result.put(day, new ArrayList<>());
        }
        if (allDayWhenEmpty) {
            for (DayOfWeek day : DayOfWeek.values()) {
                result.get(day).add(new Interval(0, 24 * 60));
            }
        }
        for (RecurringWindow window : windows) {
            if (window.from() == null || window.to() == null) {
                continue;
            }
            Set<DayOfWeek> days = window.days().isEmpty()
                    ? EnumSet.allOf(DayOfWeek.class) : window.days();
            int start = minuteOfDay(window.from());
            int end = minuteOfDay(window.to());
            if (end <= start) {
                end += 24 * 60;
            }
            for (DayOfWeek day : days) {
                addInterval(result, day, start, end);
            }
        }
        return result;
    }

    private static void addInterval(EnumMap<DayOfWeek, List<Interval>> intervals, DayOfWeek day,
                                    int start, int end) {
        intervals.get(day).add(new Interval(start, Math.min(end, 24 * 60)));
        if (end > 24 * 60) {
            DayOfWeek nextDay = day.plus(1);
            intervals.get(nextDay).add(new Interval(0, end - 24 * 60));
        }
    }

    private static List<Interval> merge(List<Interval> intervals) {
        if (intervals == null || intervals.isEmpty()) {
            return List.of();
        }
        List<Interval> sorted = intervals.stream()
                .filter(interval -> interval.end > interval.start)
                .sorted(Comparator.comparingInt(Interval::start))
                .toList();
        List<Interval> merged = new ArrayList<>();
        for (Interval current : sorted) {
            if (merged.isEmpty() || merged.get(merged.size() - 1).end < current.start) {
                merged.add(current);
                continue;
            }
            Interval previous = merged.remove(merged.size() - 1);
            merged.add(new Interval(previous.start, Math.max(previous.end, current.end)));
        }
        return merged;
    }

    private static long unionLength(List<Interval> intervals) {
        return intervals.stream().mapToLong(interval -> interval.end - interval.start).sum();
    }

    private static long intersectionLength(List<Interval> first, List<Interval> second) {
        long total = 0;
        int firstIndex = 0;
        int secondIndex = 0;
        while (firstIndex < first.size() && secondIndex < second.size()) {
            Interval left = first.get(firstIndex);
            Interval right = second.get(secondIndex);
            total += Math.max(0, Math.min(left.end, right.end) - Math.max(left.start, right.start));
            if (left.end <= right.end) {
                firstIndex++;
            } else {
                secondIndex++;
            }
        }
        return total;
    }

    private static int minuteOfDay(LocalTime time) {
        return time.toSecondOfDay() / 60;
    }

    private static long ceilMinutes(long seconds) {
        return (seconds + 59) / 60;
    }

    private static Long minutes(Long seconds) {
        return seconds == null ? null : seconds / 60;
    }

    private static List<Resource> candidates(ResourceSelector selector, Map<String, Resource> resourcesById) {
        Set<String> selectedIds = new HashSet<>(selector.resourceIds());
        Set<String> excludedIds = new HashSet<>(selector.excludeResourceIds());
        List<String> types = selector.resourceTypeIds();
        List<String> skills = selector.skills();
        List<String> anySkills = selector.anySkills();
        List<String> tags = selector.tags();
        return resourcesById.values().stream()
                .filter(resource -> selectedIds.isEmpty() || selectedIds.contains("ALL")
                        || selectedIds.contains(resource.id()))
                .filter(resource -> types.isEmpty() || types.contains(resource.typeId()))
                .filter(resource -> skills.isEmpty() || resource.skills().containsAll(skills))
                .filter(resource -> anySkills.isEmpty()
                        || anySkills.stream().anyMatch(resource.skills()::contains))
                .filter(resource -> tags.isEmpty() || resource.tags().containsAll(tags))
                .filter(resource -> !excludedIds.contains(resource.id()))
                .toList();
    }

    private static String deepLink(String schoolYear) {
        if (!StringUtils.hasText(schoolYear)) {
            return null;
        }
        return "edyra-pilot/timetable-configuration?schoolYear="
                + URLEncoder.encode(schoolYear, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private static String text(Object value, String fallback) {
        return value == null || !StringUtils.hasText(value.toString()) ? fallback : value.toString();
    }

    private static PlanIssue issue(String code, String kind, String entityCode, String message,
                                   List<String> args, String hint, String deepLink, String path) {
        return new PlanIssue(code, "ERROR", kind, entityCode, "timetable.plan.precheck." + code,
                message, args, hint, deepLink, path);
    }

    private static final class DemandGroup {
        private final String label;
        private long requiredSeconds;
        private final Set<String> teacherIds = new HashSet<>();
        private final Set<String> roomIds = new HashSet<>();

        private DemandGroup(String label) {
            this.label = label;
        }

        private void add(long seconds, Set<String> eligibleTeachers, Set<String> eligibleRooms) {
            requiredSeconds += seconds;
            teacherIds.addAll(eligibleTeachers);
            roomIds.addAll(eligibleRooms);
        }
    }

    private record Interval(int start, int end) {
    }

    public record Result(List<PlanIssue> issues, List<TimetablePlanPrecheckCheckDto> checks,
                         TimetablePlanRequestSummaryDto requestSummary) {
        public Result {
            issues = List.copyOf(issues);
            checks = List.copyOf(checks);
        }
    }
}
