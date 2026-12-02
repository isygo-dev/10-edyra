package eu.isygoit.service;

import eu.isygoit.dto.request.Calendar;
import eu.isygoit.dto.request.Constraint;
import eu.isygoit.dto.request.Horizon;
import eu.isygoit.dto.request.Resource;
import eu.isygoit.dto.request.Slot;
import eu.isygoit.dto.request.Task;
import eu.isygoit.exception.TimetablePlanException;
import eu.isygoit.service.plan.request.LabelCatalog;
import eu.isygoit.service.plan.request.RequestDiagnostics;
import eu.isygoit.service.plan.request.SchoolPlanningData;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

public final class TimetableCapacityDiagnostics {

    private static final int CAPACITY_LISTED_NAMES = 12;
    private static final int CAPACITY_LISTED_SUBJECTS = 6;

    private TimetableCapacityDiagnostics() {
    }

    public static List<TimetablePlanException> capacityProblems(SchoolPlanningData.Snapshot planningData,
                                                                  Horizon horizon, List<Slot> slots,
                                                                  List<Calendar> calendars, List<Resource> resources,
                                                                  List<Task> tasks, List<Constraint> constraints,
                                                                  LabelCatalog labels) {
        List<TimetableGroupCapacity.Shortage> shortages = TimetableGroupCapacity.find(
                horizon, slots, calendars, resources, tasks, constraints);
        if (shortages.isEmpty()) {
            return List.of();
        }
        Map<String, Resource> resourcesById = new HashMap<>();
        resources.forEach(resource -> resourcesById.put(resource.id(), resource));
        Map<String, String> subjectLabels = new HashMap<>();
        List<TimetablePlanException> problems = new ArrayList<>();
        for (TimetableGroupCapacity.Shortage shortage : shortages) {
            boolean teachers = TimetableGroupCapacity.TEACHER_ROLE.equals(shortage.role());
            List<String> names = shortage.resourceIds().stream()
                    .map(id -> {
                        Resource resource = resourcesById.get(id);
                        return resource != null && StringUtils.hasText(resource.name()) ? resource.name() : id;
                    })
                    .sorted().toList();
            Map<String, Long> sessionsBySubject = new TreeMap<>();
            for (Task task : shortage.tasks()) {
                Object code = task.attributes().get("subjectCode");
                String subject = code == null ? Objects.toString(task.name(), task.id())
                        : subjectLabels.computeIfAbsent(code.toString(),
                        key -> RequestDiagnostics.subjectLabel(planningData, key));
                sessionsBySubject.merge(subject, 1L, Long::sum);
            }
            List<String> subjects = sessionsBySubject.entrySet().stream()
                    .sorted(Map.Entry.<String, Long>comparingByValue().reversed().thenComparing(Map.Entry::getKey))
                    .limit(CAPACITY_LISTED_SUBJECTS)
                    .map(entry -> entry.getKey() + " × " + entry.getValue()).toList();
            long deficit = Math.max(1, shortage.deficitMinutes());
            int sessions = shortage.tasks().size();
            double averageSession = (double) shortage.demandMinutes() / sessions;
            double averageSupply = (double) shortage.supplyMinutes() / names.size();
            long missingSessions = Math.max(1, (long) Math.ceil(deficit / averageSession));
            long missingResources = averageSupply > 0 ? Math.max(1, (long) Math.ceil(deficit / averageSupply)) : 1;
            String listedNames = String.join(", ", names.subList(0, Math.min(names.size(), CAPACITY_LISTED_NAMES)))
                    + (names.size() > CAPACITY_LISTED_NAMES
                    ? ", … (+" + (names.size() - CAPACITY_LISTED_NAMES) + ")" : "");
            String listedSubjects = String.join("\n- ", subjects)
                    + (sessionsBySubject.size() > subjects.size() ? "\n- …" : "");
            Object[] args = {String.valueOf(names.size()), listedNames, listedSubjects, String.valueOf(sessions),
                    labels.duration(shortage.demandMinutes()), labels.duration(shortage.supplyMinutes()),
                    labels.duration(deficit), String.valueOf(missingSessions), String.valueOf(missingResources)};
            String code = teachers ? "capacity.teachers" : "capacity.rooms";
            problems.add(new TimetablePlanException(HttpStatus.BAD_REQUEST, code,
                    (teachers ? "Not enough teacher time: " : "Not enough room time: ")
                            + names.size() + (teachers ? " teachers" : " rooms") + " can host these " + sessions
                            + " lessons, which need " + args[4] + " per week, but offer only " + args[5]
                            + " (" + args[6] + " short, about " + missingSessions + " lessons): "
                            + listedNames + ".", args));
        }
        return problems;
    }
}
