package eu.isygoit.service;

import eu.isygoit.dto.data.PlanJobDto;
import eu.isygoit.dto.request.*;
import eu.isygoit.dto.request.Calendar;
import eu.isygoit.dto.response.*;
import eu.isygoit.i18n.service.LocaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.text.MessageFormat;
import java.time.Duration;
import java.util.*;

/**
 * Explains in words what Plan answered, whatever the answer: why the timetable could not be built, what exactly is
 * in conflict (named by the resources the user knows: teacher, room, class, course, rule, each with its code) and
 * what can be corrected.
 *
 * <p>The text is in the language of the caller and uses the light structure the screen already knows how to display
 * (see {@code PlanErrorMessages} of the UI):
 * <pre>
 * First line: what happened
 * # Title of a list of facts
 * - fact
 * #&gt; Title of the list of corrections
 * - correction
 * </pre>
 * Everything comes from the Plan job itself (its request, its result, its diagnostics) plus a check of the weekly
 * capacity of the school, which names the likely cause even when the solver gives no explanation. Bundle keys:
 * {@code timetable.plan.diagnosis.*}. Stateless and thread-safe.
 */
@Component
public class TimetablePlanDiagnosis {

    static final int MAX_ITEMS = 12;
    private static final int MAX_LENGTH = 8000;
    private static final int MAX_SUBJECTS = 8;
    private static final String PREFIX = "timetable.plan.diagnosis.";
    private static final String GROUP_CAPACITY_EXCEEDED = "GROUP_CAPACITY_EXCEEDED";
    private final LocaleService localeService;

    @Autowired
    public TimetablePlanDiagnosis(LocaleService localeService) {
        this.localeService = localeService;
    }

    /**
     * For tests and callers that bring their own texts.
     */
    TimetablePlanDiagnosis() {
        this.localeService = null;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> groupCapacityDetails(Diagnostics diagnostics) {
        if (diagnostics == null || !(diagnostics.details().get("groupCapacity") instanceof List<?> list)) {
            return List.of();
        }
        List<Map<String, Object>> groups = new ArrayList<>();
        for (Object entry : list) {
            if (entry instanceof Map<?, ?> map && number(map.get("deficit")) > 0) {
                groups.add((Map<String, Object>) map);
            }
        }
        return groups;
    }

    /**
     * Teacher, room or class when every resource of the group is of that type, otherwise "other".
     */
    private static String groupType(Names names, List<String> resourceIds) {
        Set<String> types = new LinkedHashSet<>();
        for (String id : resourceIds) {
            Resource resource = names.resourceOf(id);
            types.add(resource == null ? "" : Objects.toString(resource.typeId(), ""));
        }
        return types.size() == 1 && Set.of("teacher", "room", "class").contains(types.iterator().next())
                ? types.iterator().next() : "other";
    }

    /* ───────────────────────────── answers ───────────────────────────── */

    private static String listOf(Report report, List<String> resourceIds, long total) {
        List<String> names = new ArrayList<>();
        for (String id : resourceIds) {
            names.add(report.names.resource(id));
        }
        String joined = String.join(", ", names.subList(0, Math.min(names.size(), MAX_ITEMS)));
        long hidden = Math.max(total, names.size()) - Math.min(names.size(), MAX_ITEMS);
        return hidden > 0 ? joined + " " + report.text("more", hidden) : joined;
    }

    /**
     * Weekly lesson time in the affected resource group, grouped by subject and class.
     */
    private static String subjects(Report report, List<String> taskIds, long tickSeconds) {
        Map<String, long[]> demandBySubject = new LinkedHashMap<>();
        for (String id : taskIds) {
            Task task = report.names.taskData(id);
            String subject = report.names.subject(id);
            if (task != null && task.attributes() != null
                    && task.attributes().get("classLabel") instanceof String classLabel
                    && StringUtils.hasText(classLabel)) {
                subject += " — " + classLabel;
            }
            long[] demand = demandBySubject.computeIfAbsent(subject, ignored -> new long[2]);
            demand[0]++;
            long durationTicks = task == null || task.duration() == null ? 0 : task.duration();
            demand[1] += durationTicks;
        }
        List<String> entries = new ArrayList<>();
        demandBySubject.entrySet().stream()
                .sorted((left, right) -> Long.compare(right.getValue()[1], left.getValue()[1]))
                .limit(MAX_SUBJECTS)
                .forEach(entry -> {
                    long durationMinutes = toMinutes(entry.getValue()[1], tickSeconds);
                    entries.add(report.text("group.subject.entry."
                                    + (entry.getValue()[0] == 1 ? "one" : "many"), entry.getKey(),
                            entry.getValue()[0], durationMinutes / 60, durationMinutes % 60));
                });
        int hidden = demandBySubject.size() - entries.size();
        String joined = String.join(", ", entries);
        return hidden > 0 ? joined + " " + report.text("more", hidden) : joined;
    }

    private static long toMinutes(long ticks, long tickSeconds) {
        return Math.round(ticks * tickSeconds / 60.0);
    }

    private static long number(Object value) {
        return value instanceof Number number ? number.longValue() : 0;
    }

    private static List<String> strings(Object value) {
        List<String> result = new ArrayList<>();
        if (value instanceof List<?> list) {
            list.forEach(item -> result.add(String.valueOf(item)));
        }
        return result;
    }

    /**
     * Minutes of one week covered by the recurring windows of a calendar, breaks removed.
     */
    static long minutes(Calendar calendar) {
        if (calendar == null) {
            return 0;
        }
        long total = windowMinutes(calendar.recurring()) - windowMinutes(calendar.breaks());
        return Math.max(0, total);
    }

    private static long windowMinutes(List<RecurringWindow> windows) {
        long total = 0;
        for (RecurringWindow window : windows) {
            if (window.from() == null || window.to() == null || window.days() == null) {
                continue;
            }
            long minutes = Duration.between(window.from(), window.to()).toMinutes();
            if (minutes > 0) {
                total += minutes * window.days().size();
            }
        }
        return total;
    }

    private static String firstText(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    /**
     * Same format as the generation screen ("45 s", "10 min", "1 h 30 min"), so the message repeats the announced time.
     */
    static String duration(int seconds) {
        if (seconds < 60) {
            return seconds + " s";
        }
        int minutes = Math.round(seconds / 60f);
        if (minutes < 60) {
            return minutes + " min";
        }
        return minutes % 60 == 0 ? minutes / 60 + " h" : minutes / 60 + " h " + minutes % 60 + " min";
    }

    private Messages current() {
        Locale locale = LocaleContextHolder.getLocale();
        return (key, args) -> {
            String text = localeService.getMessage(key, locale);
            if (!StringUtils.hasText(text) || text.equals(key)) {
                return null;
            }
            return args == null || args.length == 0 ? text : MessageFormat.format(text, args);
        };
    }

    /**
     * The job ended INFEASIBLE (or the solver proved there is no timetable).
     */
    public String infeasible(PlanJobDto job, SolveResult result) {
        return infeasible(job, result, current());
    }

    String infeasible(PlanJobDto job, SolveResult result, Messages m) {
        Report report = new Report(m, job);
        report.summary("infeasible.summary");
        Diagnostics diagnostics = job != null && job.getDiagnostics() != null ? job.getDiagnostics()
                : result == null ? null : result.diagnostics();
        report.performance(result == null ? null : result.metrics());
        List<String> fixes = new ArrayList<>();
        Set<String> reasons = new LinkedHashSet<>();
        // A group of resources shared by too many lessons is explained as a whole: its core items (one per resource
        // and per lesson, dozens in a real school) would only bury the answer.
        List<Map<String, Object>> groups = groupCapacityDetails(diagnostics);
        groupCapacity(report, groups, fixes);
        if (diagnostics != null && diagnostics.core() != null && !diagnostics.core().items().isEmpty()) {
            List<String> items = new ArrayList<>();
            for (CoreItem item : diagnostics.core().items()) {
                if (!groups.isEmpty() && GROUP_CAPACITY_EXCEEDED.equals(item.reasonCode())) {
                    continue;
                }
                items.add(report.coreItem(item));
                if (StringUtils.hasText(item.reasonCode())) {
                    reasons.add(item.reasonCode());
                }
            }
            report.facts("facts.core", items);
        }
        capacity(report, fixes);
        reasons.forEach(reason -> report.addFix(fixes, "fix." + reason));
        if (diagnostics != null && StringUtils.hasText(diagnostics.message())) {
            report.facts("facts.technical", List.of(diagnostics.message().trim()));
        }
        warnings(report, diagnostics);
        report.addFix(fixes, "fix.infeasible");
        report.fixes(fixes);
        return report.build();
    }

    /**
     * The job ended SUCCEEDED but the solver gave no usable timetable (unknown, or no solution before the limit).
     */
    public String noUsableSolution(PlanJobDto job, SolveResult result) {
        return noUsableSolution(job, result, current());
    }

    String noUsableSolution(PlanJobDto job, SolveResult result, Messages m) {
        if (result != null && result.status() != null && "INFEASIBLE".equals(result.status().name())) {
            return infeasible(job, result, m);
        }
        Report report = new Report(m, job);
        report.summary("unknown.summary", result == null || result.status() == null ? "-" : result.status().name());
        List<String> fixes = new ArrayList<>();
        capacity(report, fixes);
        warnings(report, result == null ? null : result.diagnostics());
        report.addFix(fixes, "fix.unknown");
        report.fixes(fixes);
        return report.build();
    }

    /**
     * The job ended FAILED (engine or infrastructure problem).
     */
    public String failed(PlanJobDto job) {
        return failed(job, current());
    }

    /**
     * Shown while the simplified request runs after the full one found no timetable in time.
     */
    public String retried() {
        return retried(current());
    }

    /**
     * The drafts come from the simplified search: tells what was not applied.
     */
    public String simplifiedDone() {
        return simplifiedDone(current());
    }

    /* ───────────────────────── group capacity ───────────────────────── */

    String simplifiedDone(Messages m) {
        Report report = new Report(m, null);
        report.summary("simplified.done");
        List<String> fixes = new ArrayList<>();
        report.addFix(fixes, "fix.simplified");
        report.fixes(fixes);
        return report.build();
    }

    String retried(Messages m) {
        return new Report(m, null).text("retry.notice");
    }

    /**
     * The solver stopped (time limit) without any timetable and without proof that none exists.
     */

    String failed(PlanJobDto job, Messages m) {
        if (job != null && "SOLVER_UNKNOWN".equals(job.getErrorCode())) {
            return noSolutionInTime(job, m);
        }
        Report report = new Report(m, job);
        report.performance(job == null || job.getResult() == null ? null : job.getResult().metrics());
        String reason = job == null ? null : firstText(job.getMessage(), job.getErrorCode());
        report.summary("failed.summary", reason == null ? "-" : reason);
        List<String> technical = new ArrayList<>();
        if (job != null && StringUtils.hasText(job.getErrorCode())) {
            technical.add(report.text("technical.errorCode", job.getErrorCode()));
        }
        if (job != null && StringUtils.hasText(job.getMessage())) {
            technical.add(report.text("technical.message", job.getMessage().trim()));
        }
        report.facts("facts.technical", technical);
        List<String> fixes = new ArrayList<>();
        report.addFix(fixes, "fix.failed");
        report.fixes(fixes);
        return report.build();
    }

    private String noSolutionInTime(PlanJobDto job, Messages m) {
        Report report = new Report(m, job);
        report.performance(job == null || job.getResult() == null ? null : job.getResult().metrics());
        Integer seconds = job.getRequest() == null ? null : job.getRequest().solverOptions().maxTimeSeconds();
        report.summary("failed.unknown.summary", seconds == null ? "-" : duration(seconds));
        String diagnostic = job.getDiagnostics() == null ? null : job.getDiagnostics().message();
        if (!StringUtils.hasText(diagnostic)) {
            diagnostic = job.getMessage();
        }
        if (StringUtils.hasText(diagnostic)) {
            report.facts("facts.technical", List.of(report.text("technical.message", diagnostic.trim())));
        }
        List<String> fixes = new ArrayList<>();
        capacity(report, fixes);
        warnings(report, job.getDiagnostics());
        report.addFix(fixes, "fix.unknown");
        report.fixes(fixes);
        return report.build();
    }

    /**
     * The job ended without any solve result.
     */
    public String noResult(PlanJobDto job) {
        return noResult(job, current());
    }

    String noResult(PlanJobDto job, Messages m) {
        Report report = new Report(m, job);
        report.summary("noResult.summary");
        List<String> fixes = new ArrayList<>();
        report.addFix(fixes, "fix.failed");
        report.fixes(fixes);
        return report.build();
    }

    /**
     * The drafts were created, but Plan had to drop some relaxable rules to find them (for example one teacher for all
     * the sessions of a class): says which ones, for which course and class.
     */
    public String relaxed(PlanJobDto job, SolveResult result) {
        return relaxed(job, result, current());
    }

    String relaxed(PlanJobDto job, SolveResult result, Messages m) {
        if (result == null || result.relaxations() == null || result.relaxations().isEmpty()) {
            return null;
        }
        Report report = new Report(m, job);
        report.performance(result.metrics());
        report.summary("relaxed.summary", result.relaxations().size());
        List<String> lines = new ArrayList<>();
        List<String> fixes = new ArrayList<>();
        for (var relaxation : result.relaxations()) {
            lines.add(report.constraint(relaxation.constraintId()));
        }
        report.facts("facts.relaxed", lines);
        report.addFix(fixes, "fix.relaxed");
        report.fixes(fixes);
        return report.build();
    }

    /**
     * Plan found a timetable but it cannot be stored as drafts.
     *
     * @param reason one of {@code job, incomplete, duplicate, unknownSession, missingResource, missingTime,
     *               crossesDay, outsideYear, notEveryClass}
     */
    public String applyFailed(String reason, PlanJobDto job, SolveResult result) {
        return applyFailed(reason, job, result, List.of(), current());
    }

    public String applyFailed(String reason, PlanJobDto job, SolveResult result, List<String> context) {
        return applyFailed(reason, job, result, context, current());
    }

    /* ───────────────────────── capacity check ───────────────────────── */

    String applyFailed(String reason, PlanJobDto job, SolveResult result, List<String> context, Messages m) {
        Report report = new Report(m, job);
        report.summary("apply." + reason);
        if (context != null && !context.isEmpty()) {
            List<String> items = new ArrayList<>();
            for (String item : context) {
                items.add(report.text("item.context", item));
            }
            report.facts("facts.context", items);
        }
        if (result != null && result.solution() != null) {
            List<String> unassigned = new ArrayList<>();
            for (UnassignedTask task : result.solution().unassignedTasks()) {
                unassigned.add(report.unassigned(task));
            }
            report.facts("facts.unassigned", unassigned);
            List<String> violations = new ArrayList<>();
            for (ConstraintViolation violation : result.solution().hardViolations()) {
                violations.add(report.violation(violation));
            }
            report.facts("facts.violations", violations);
        }
        List<String> fixes = new ArrayList<>();
        if (result != null && result.solution() != null && !result.solution().unassignedTasks().isEmpty()) {
            capacity(report, fixes);
        }
        report.addFix(fixes, "fix.apply." + reason);
        report.addFix(fixes, "fix.apply");
        report.fixes(fixes);
        return report.build();
    }

    /**
     * Explains a group of resources (typically interchangeable teachers) that together cannot give the lessons only
     * they can give: even if each of them is free enough, the whole group is not. Says who, how much is missing, for
     * which subjects, and by how many sessions or resources to correct it.
     */
    private void groupCapacity(Report report, List<Map<String, Object>> groups, List<String> fixes) {
        List<String> lines = new ArrayList<>();
        for (Map<String, Object> group : groups) {
            List<String> resourceIds = strings(group.get("resources"));
            List<String> taskIds = strings(group.get("tasks"));
            long resourceCount = Math.max(resourceIds.size(), number(group.get("resourceCount")));
            long taskCount = Math.max(taskIds.size(), number(group.get("taskCount")));
            long tickSeconds = Math.max(1, number(group.get("tickSeconds")));
            long demand = toMinutes(number(group.get("demand")), tickSeconds);
            long supply = toMinutes(number(group.get("supply")), tickSeconds);
            long deficit = Math.max(1, toMinutes(number(group.get("deficit")), tickSeconds));
            double sessionMinutes = taskCount > 0 && demand > 0 ? (double) demand / taskCount : deficit;
            long missingSessions = Math.max(1, (long) Math.ceil(deficit / sessionMinutes));
            double perResource = resourceCount > 0 && supply > 0 ? (double) supply / resourceCount : 0;
            long missingResources = perResource > 0 ? Math.max(1, (long) Math.ceil(deficit / perResource)) : 1;
            String type = groupType(report.names, resourceIds);
            lines.add(report.text("group.line", report.text("group.type." + type), resourceCount, taskCount, demand,
                    supply, deficit, missingSessions));
            lines.add(report.text("group.resources." + type, listOf(report, resourceIds, resourceCount)));
            lines.add(report.text("group.subjects", subjects(report, taskIds, tickSeconds)));
            String sessionCount = report.text("group.session.count."
                    + (missingSessions == 1 ? "one" : "many"), missingSessions);
            String resourceCountLabel = report.text("group.resource.count." + type + "."
                    + (missingResources == 1 ? "one" : "many"), missingResources);
            report.addFix(fixes, "fix.group." + type, sessionCount, resourceCountLabel);
        }
        report.facts("facts.groups", lines);
    }

    /**
     * Compares, in minutes per week, what the lessons need with what the school offers: per class, then all
     * teachers together, then all rooms together. Only the shortages are reported.
     */
    private void capacity(Report report, List<String> fixes) {
        PlanningRequest request = report.request;
        if (request == null || request.horizon() == null) {
            return;
        }
        int tickSeconds = request.horizon().tickSeconds();
        Map<String, Calendar> calendars = new LinkedHashMap<>();
        request.calendars().forEach(calendar -> calendars.put(calendar.id(), calendar));
        Map<String, Long> classDemandTicks = new LinkedHashMap<>();
        long totalTicks = 0;
        for (Task task : request.tasks()) {
            long durationTicks = task.duration() == null ? 0 : task.duration();
            totalTicks += durationTicks;
            Object classes = task.attributes() == null ? null : task.attributes().get("classes");
            if (classes instanceof List<?> list) {
                for (Object code : list) {
                    classDemandTicks.merge("class:" + code, durationTicks, Long::sum);
                }
            }
        }
        long total = toMinutes(totalTicks, tickSeconds);
        List<String> lines = new ArrayList<>();
        for (Resource resource : request.resources()) {
            if (!"class".equals(resource.typeId())) {
                continue;
            }
            long demand = toMinutes(classDemandTicks.getOrDefault(resource.id(), 0L), tickSeconds);
            long supply = minutes(calendars.get(resource.calendarId()));
            if (demand > supply) {
                lines.add(report.text("capacity.class", report.names.resource(resource.id()), demand, supply));
                report.addFix(fixes, "fix.capacity.class", report.names.resource(resource.id()));
            }
        }
        long teacherSupply = 0;
        long roomSupply = 0;
        for (Resource resource : request.resources()) {
            long supply = minutes(calendars.get(resource.calendarId()));
            if ("teacher".equals(resource.typeId())) {
                long maxLoad = resource.maxLoadTicks() == null ? supply
                        : toMinutes(resource.maxLoadTicks(), tickSeconds);
                teacherSupply += Math.min(supply, maxLoad);
            } else if ("room".equals(resource.typeId())) {
                roomSupply += supply;
            }
        }
        if (total > teacherSupply) {
            lines.add(report.text("capacity.teachers", total, teacherSupply));
            report.addFix(fixes, "fix.capacity.teachers");
        }
        if (total > roomSupply) {
            lines.add(report.text("capacity.rooms", total, roomSupply));
            report.addFix(fixes, "fix.capacity.rooms");
        }
        report.facts("facts.capacity", lines);
    }

    private void warnings(Report report, Diagnostics diagnostics) {
        if (diagnostics == null || diagnostics.warnings().isEmpty()) {
            return;
        }
        List<String> lines = new ArrayList<>();
        for (DiagnosticIssue issue : diagnostics.warnings()) {
            lines.add(report.issue(issue));
        }
        report.facts("facts.warnings", lines);
    }

    /**
     * Translates a bundle key and fills its {@code {n}} placeholders; {@code null} when the key is unknown.
     */
    @FunctionalInterface
    public interface Messages {
        String text(String key, Object... args);
    }

    /* ───────────────────────────── names ───────────────────────────── */

    /**
     * What the user knows the objects of the Plan request by: the name and the code.
     */
    static final class Names {
        private final Map<String, Resource> resources = new LinkedHashMap<>();
        private final Map<String, Task> tasks = new LinkedHashMap<>();
        private final Map<String, Constraint> constraints = new LinkedHashMap<>();
        private final List<Task> taskList;

        Names(PlanningRequest request) {
            taskList = request == null ? List.of() : request.tasks();
            if (request != null) {
                request.resources().forEach(resource -> resources.put(resource.id(), resource));
                request.tasks().forEach(task -> tasks.put(task.id(), task));
                request.constraints().forEach(constraint -> constraints.put(constraint.id(), constraint));
            }
        }

        Resource resourceOf(String id) {
            return resources.get(id);
        }

        /**
         * "Name (CODE)" of a resource; the id without its type prefix when it is not part of the request.
         */
        String resource(String id) {
            Resource resource = resources.get(id);
            if (resource != null && StringUtils.hasText(resource.name())) {
                return resource.name();
            }
            return id == null ? "-" : id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        }

        /**
         * "Subject (CODE)" of a task: the subject name is the part of the course name before the class.
         */
        String subject(String id) {
            Task task = tasks.get(id);
            if (task == null) {
                return id == null ? "-" : id;
            }
            Map<String, Object> attributes = task.attributes() == null ? Map.of() : task.attributes();
            Object code = attributes.get("subjectCode");
            Object name = attributes.get("subjectName");
            String label = name == null ? null : String.valueOf(name);
            if (label != null && label.contains(" — ")) {
                label = label.substring(0, label.indexOf(" — "));
            }
            if (!StringUtils.hasText(label)) {
                return code != null ? String.valueOf(code) : task(id);
            }
            return code == null || label.contains(String.valueOf(code)) ? label : label + " (" + code + ")";
        }

        Task taskData(String id) {
            return tasks.get(id);
        }

        /**
         * "Course (CODE) — Class (CODE)" of a task.
         */
        String task(String id) {
            Task task = tasks.get(id);
            if (task == null) {
                return id == null ? "-" : id;
            }
            Map<String, Object> attributes = task.attributes() == null ? Map.of() : task.attributes();
            Object requirement = attributes.get("requirementLabel");
            Object schoolClass = attributes.get("classLabel");
            if (requirement != null && schoolClass != null) {
                return requirement + " — " + schoolClass;
            }
            return StringUtils.hasText(task.name()) ? task.name() : task.id();
        }

        /**
         * The label of what a rule applies to (a resource, or the course carrying a tag).
         */
        String scopeTarget(Constraint constraint) {
            if (constraint.scope() == null || !StringUtils.hasText(constraint.scope().value())) {
                return null;
            }
            String value = constraint.scope().value();
            if ("resource".equals(constraint.scope().kind())) {
                return resource(value);
            }
            if ("tag".equals(constraint.scope().kind())) {
                String requirement = null;
                Set<String> classLabels = new LinkedHashSet<>();
                for (Task task : taskList) {
                    Map<String, Object> attributes = task.attributes() == null ? Map.of() : task.attributes();
                    if (task.tags() != null && task.tags().contains(value)
                            && attributes.get("requirementLabel") != null) {
                        if (requirement == null) {
                            requirement = String.valueOf(attributes.get("requirementLabel"));
                        }
                        if (attributes.get("classLabel") != null) {
                            classLabels.add(String.valueOf(attributes.get("classLabel")));
                        }
                    }
                }
                if (requirement != null) {
                    return classLabels.size() == 1 ? requirement + " — " + classLabels.iterator().next() : requirement;
                }
            }
            return value;
        }

        Constraint constraint(String id) {
            return constraints.get(id);
        }
    }

    /* ───────────────────────────── text ───────────────────────────── */

    private static final class Report {
        private final Messages messages;
        private final PlanningRequest request;
        private final Names names;
        private final StringBuilder out = new StringBuilder();
        private final Set<String> fixTexts = new LinkedHashSet<>();

        Report(Messages messages, PlanJobDto job) {
            this.messages = messages;
            this.request = job == null ? null : job.getRequest();
            this.names = new Names(request);
        }

        String text(String key, Object... args) {
            String text = messages.text(PREFIX + key, args);
            return text != null ? text : PREFIX + key;
        }

        private String optional(String key, Object... args) {
            return messages.text(PREFIX + key, args);
        }

        void summary(String key, Object... args) {
            out.append(text(key, args)).append('\n');
        }

        void performance(Metrics metrics) {
            if (metrics == null) return;
            List<String> stats = new ArrayList<>();
            if (metrics.buildMillis() > 0) {
                stats.add(text("technical.preparation", duration((int) (metrics.buildMillis() / 1000))));
            }
            if (metrics.solveMillis() > 0) {
                stats.add(text("technical.calculation", duration((int) (metrics.solveMillis() / 1000))));
            }
            if (!stats.isEmpty()) {
                facts("facts.performance", stats);
            }
        }

        void facts(String key, List<String> lines) {
            if (lines.isEmpty()) {
                return;
            }
            out.append("# ").append(text(key + ".title")).append('\n');
            for (int i = 0; i < Math.min(lines.size(), MAX_ITEMS); i++) {
                out.append("- ").append(lines.get(i)).append('\n');
            }
            if (lines.size() > MAX_ITEMS) {
                out.append("- ").append(text("more", lines.size() - MAX_ITEMS)).append('\n');
            }
        }

        void addFix(List<String> fixes, String key, Object... args) {
            String text = key.startsWith("fix.") ? optional(key, args) : null;
            if (text != null && fixTexts.add(text)) {
                fixes.add(text);
            }
        }

        void fixes(List<String> fixes) {
            if (fixes.isEmpty()) {
                return;
            }
            out.append("#> ").append(text("fixes.title")).append('\n');
            fixes.forEach(fix -> out.append("- ").append(fix).append('\n'));
        }

        String build() {
            String result = out.toString().stripTrailing();
            return result.length() <= MAX_LENGTH ? result : result.substring(0, MAX_LENGTH - 3) + "...";
        }

        /* items */

        String coreItem(CoreItem item) {
            String reason = reason(item.reasonCode(), item.message());
            String kind = item.kind() == null ? "" : item.kind();
            return switch (kind) {
                case "TASK" -> text("item.task", names.task(item.id()), reason);
                case "RESOURCE" -> {
                    Resource resource = names.resourceOf(item.id());
                    String type = resource == null ? null : optional("resource.type." + resource.typeId());
                    yield text("item.resource", type == null ? "" : type, names.resource(item.id()), reason);
                }
                case "CONSTRAINT" -> text("item.constraint", constraint(item.id()), reason);
                case "EDGE" -> {
                    String[] parts = item.id() == null ? new String[0] : item.id().split("->", 2);
                    yield parts.length == 2
                            ? text("item.edge", names.task(parts[0]), names.task(parts[1]), reason)
                            : text("item.other", item.id() == null ? "-" : item.id(), reason);
                }
                default -> text("item.other", item.id() == null ? "-" : item.id(), reason);
            };
        }

        String unassigned(UnassignedTask task) {
            String reason = reason(task.reasonCode(), task.reason());
            return StringUtils.hasText(task.suggestion())
                    ? text("item.unassigned.hint", names.task(task.taskId()), reason, task.suggestion().trim())
                    : text("item.unassigned", names.task(task.taskId()), reason);
        }

        String violation(ConstraintViolation violation) {
            String subject = StringUtils.hasText(violation.constraintId()) ? constraint(violation.constraintId())
                    : StringUtils.hasText(violation.code()) ? violation.code() : "-";
            String where = StringUtils.hasText(violation.taskId()) ? names.task(violation.taskId())
                    : StringUtils.hasText(violation.resourceId()) ? names.resource(violation.resourceId()) : null;
            String detail = Objects.toString(violation.message(), "");
            return where == null ? text("item.violation", subject, detail)
                    : text("item.violation.on", subject, where, detail);
        }

        String issue(DiagnosticIssue issue) {
            String where = StringUtils.hasText(issue.path()) ? " (" + issue.path() + ")" : "";
            return "[" + Objects.toString(issue.code(), "-") + "] " + Objects.toString(issue.message(), "") + where;
        }

        /**
         * "Kind of rule — target" of a rule of the request, e.g. "Daily teaching limit — Ali (T001)".
         */
        String constraint(String id) {
            Constraint constraint = names.constraint(id);
            if (constraint == null) {
                return id == null ? "-" : id;
            }
            String kind = optional("constraint." + constraint.type());
            String target = names.scopeTarget(constraint);
            if (kind == null) {
                kind = Objects.toString(constraint.type(), id);
            }
            return target == null ? kind : kind + " — " + target;
        }

        private String reason(String code, String engineMessage) {
            String translated = StringUtils.hasText(code) ? optional("reason." + code) : null;
            if (translated != null) {
                return translated;
            }
            return StringUtils.hasText(engineMessage) ? engineMessage.trim() : Objects.toString(code, "-");
        }
    }
}
