package eu.isygoit.service.plan.request;

import eu.isygoit.dto.data.PlanIssue;
import eu.isygoit.dto.request.PlanningRequest;
import eu.isygoit.dto.request.Resource;
import eu.isygoit.dto.request.ResourceRequirement;
import eu.isygoit.dto.request.ResourceSelector;
import eu.isygoit.dto.request.Task;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public final class PlanPrecheck {

    public List<PlanIssue> check(String schoolYear, PlanningRequest request) {
        if (request == null) {
            return List.of(issue("REQUEST_MISSING", "REQUEST", "", "Planning request was not created.",
                    List.of(), "timetable.plan.precheck.fix.request", null, ""));
        }
        Map<String, Resource> resourcesById = new HashMap<>();
        request.resources().forEach(resource -> resourcesById.put(resource.id(), resource));
        List<PlanIssue> issues = new ArrayList<>();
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
        return List.copyOf(issues);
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
}
