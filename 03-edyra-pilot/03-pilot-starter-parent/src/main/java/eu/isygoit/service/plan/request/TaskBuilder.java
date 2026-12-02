package eu.isygoit.service.plan.request;

import eu.isygoit.dto.request.PrecedenceRef;
import eu.isygoit.dto.request.ResourceRequirement;
import eu.isygoit.dto.request.ResourceSelector;
import eu.isygoit.dto.request.Task;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.model.TeachingRequirement;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class TaskBuilder {

    private static final String CLASS_RESOURCE = "class:";

    private TaskBuilder() {
    }

    public static Task build(TeachingRequirement requirement, SchoolClass schoolClass, int session,
                             List<String> teacherIds, List<String> roomIds, List<String> eligibleSlots,
                             Integer expectedHeadcount, String requirementTag, String pairTag, int tickSeconds,
                             boolean symmetryBreaking) {
        String taskId = "requirement-" + requirement.getId() + "-session-" + session
                + "-class-" + safeId(schoolClass.getCode());
        List<PrecedenceRef> predecessors = new ArrayList<>(ConstraintBuilder.consecutiveSessionPredecessors(
                requirement, session, schoolClass.getCode()));
        if (symmetryBreaking) {
            predecessors.addAll(ConstraintBuilder.symmetryPredecessors(requirement, session, schoolClass.getCode()));
        }
        List<ResourceRequirement> taskRequirements = new ArrayList<>();
        taskRequirements.add(new ResourceRequirement("teacher",
                new ResourceSelector(teacherIds, null, null, null, null, null), 1, null));
        taskRequirements.add(new ResourceRequirement("room",
                new ResourceSelector(roomIds, null, null, null, null, null), 1, null));
        taskRequirements.add(new ResourceRequirement("class-" + schoolClass.getCode(),
                new ResourceSelector(List.of(CLASS_RESOURCE + schoolClass.getCode()),
                        null, null, null, null, null), 1, null));
        Map<String, Object> attributes = new LinkedHashMap<>();
        attributes.put("requirementCode", requirement.getCode());
        attributes.put("subjectCode", requirement.getSubject());
        attributes.put("subjectName", requirement.getName());
        attributes.put("requirementLabel", label(requirement.getName(), requirement.getCode()));
        attributes.put("classLabel", label(schoolClass.getName(), schoolClass.getCode()));
        attributes.put("classes", List.of(schoolClass.getCode()));
        attributes.put("expectedHeadcount", expectedHeadcount);
        int durationTicks = Math.toIntExact(requirement.getSessionDurationMinutes() * 60L / tickSeconds);
        return new Task(taskId, "lesson", requirement.getName(), durationTicks, null,
                1, 0, true, null, taskRequirements, null, null, null,
                eligibleSlots, null, predecessors, null, Set.of("school-lesson", requirementTag, pairTag),
                List.of(), attributes);
    }

    private static String label(String name, String code) {
        if (!StringUtils.hasText(name)) {
            return Objects.toString(code, "—");
        }
        return StringUtils.hasText(code) && !name.trim().equalsIgnoreCase(code.trim())
                ? name.trim() + " (" + code.trim() + ")" : name.trim();
    }

    private static String safeId(String value) {
        return value.replaceAll("[^A-Za-z0-9_-]", "_");
    }
}
