package eu.isygoit.service.plan.request;

import eu.isygoit.model.Room;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.model.Teacher;
import eu.isygoit.model.TeachingRequirement;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public final class RequestDiagnostics {

    private RequestDiagnostics() {
    }

    public static Object[] teacherEligibilityArgs(SchoolPlanningData.Snapshot planningData,
                                                   TeachingRequirement requirement, SchoolClass schoolClass,
                                                   Map<String, Teacher> teachersByCode,
                                                   Map<String, String> teacherCalendarIds,
                                                   LabelCatalog labels) {
        List<Teacher> teachers = new ArrayList<>(teachersByCode.values());
        List<Teacher> active = teachers.stream()
                .filter(EligibilityBuilder::teacherEligibleForPlanning).toList();
        List<Teacher> subjectQualified = active.stream()
                .filter(teacher -> EligibilityBuilder.canTeachSubject(teacher, requirement.getSubject())).toList();
        List<Teacher> levelQualified = subjectQualified.stream()
                .filter(teacher -> EligibilityBuilder.canTeachLevel(teacher, schoolClass.getSchoolLevel())).toList();
        List<Teacher> candidateMatched = levelQualified.stream()
                .filter(teacher -> requirement.getCandidateTeacherCodes() == null
                        || requirement.getCandidateTeacherCodes().isEmpty()
                        || requirement.getCandidateTeacherCodes().stream()
                        .anyMatch(code -> same(code, teacher.getCode())))
                .toList();
        List<Teacher> available = candidateMatched.stream()
                .filter(teacher -> teacherCalendarIds.containsKey(normalize(teacher.getCode())))
                .toList();
        return new Object[]{labels.label(requirement.getName(), requirement.getCode()),
                labels.label(schoolClass.getName(), schoolClass.getCode()),
                subjectLabel(planningData, requirement.getSubject()),
                levelLabel(planningData, schoolClass.getSchoolLevel()), teachers.size(),
                labels.teacherStep(active), labels.teacherStep(subjectQualified), labels.teacherStep(levelQualified),
                requirement.getCandidateTeacherCodes() == null || requirement.getCandidateTeacherCodes().isEmpty()
                        ? "—" : requirement.getCandidateTeacherCodes().stream()
                        .map(code -> teachersByCode.containsKey(normalize(code))
                                ? labels.teacherLabel(teachersByCode.get(normalize(code))) : code)
                        .sorted(String.CASE_INSENSITIVE_ORDER).collect(Collectors.joining(", ")),
                labels.teacherStep(candidateMatched), labels.teacherStep(available)};
    }

    public static Object[] roomEligibilityArgs(SchoolPlanningData.Snapshot planningData,
                                                TeachingRequirement requirement, SchoolClass schoolClass,
                                                Integer headcount, List<Room> rooms,
                                                Map<String, String> roomCalendarIds,
                                                Map<Long, Set<String>> equipmentCodesByRoom,
                                                LabelCatalog labels) {
        List<Room> scheduled = rooms.stream()
                .filter(room -> roomCalendarIds.containsKey(normalize(room.getCode()))).toList();
        List<Room> capacityMatched = scheduled.stream()
                .filter(room -> room.getCapacity() != null && headcount != null
                        && room.getCapacity() >= headcount).toList();
        List<Room> typeMatched = capacityMatched.stream()
                .filter(room -> !StringUtils.hasText(requirement.getRequiredRoomType())
                        || room.getType() != null
                        && room.getType().name().equalsIgnoreCase(requirement.getRequiredRoomType())).toList();
        List<Room> accessibilityMatched = typeMatched.stream()
                .filter(room -> !Boolean.TRUE.equals(requirement.getRequiresAccessibleRoom())
                        || Boolean.TRUE.equals(room.getAccessible())).toList();
        Set<String> requiredEquipment = requirement.getRequiredEquipmentCodes() == null
                ? Set.of() : requirement.getRequiredEquipmentCodes().stream().filter(StringUtils::hasText)
                .map(RequestDiagnostics::normalize).collect(Collectors.toSet());
        List<Room> equipmentMatched = accessibilityMatched.stream()
                .filter(room -> equipmentCodesByRoom.getOrDefault(room.getId(), Set.of())
                        .containsAll(requiredEquipment)).toList();
        return new Object[]{labels.label(requirement.getName(), requirement.getCode()),
                labels.label(schoolClass.getName(), schoolClass.getCode()), rooms.size(), labels.roomStep(scheduled),
                Objects.toString(headcount, "—"), labels.roomStep(capacityMatched),
                StringUtils.hasText(requirement.getRequiredRoomType())
                        ? "i18n:room.type." + requirement.getRequiredRoomType().trim().toUpperCase(Locale.ROOT) : "—",
                labels.roomStep(typeMatched),
                Boolean.TRUE.equals(requirement.getRequiresAccessibleRoom()) ? "✓" : "—",
                labels.roomStep(accessibilityMatched),
                equipmentLabels(planningData, requirement.getRequiredEquipmentCodes()),
                labels.roomStep(equipmentMatched)};
    }

    public static String subjectLabel(SchoolPlanningData.Snapshot planningData, String code) {
        return StringUtils.hasText(code) ? planningData.subjectLabels().getOrDefault(normalize(code), code)
                : Objects.toString(code, "—");
    }

    public static String levelLabel(SchoolPlanningData.Snapshot planningData, String code) {
        return StringUtils.hasText(code) ? planningData.levelLabels().getOrDefault(normalize(code), code) : "—";
    }

    private static String equipmentLabels(SchoolPlanningData.Snapshot planningData, List<String> codes) {
        List<String> wanted = codes == null ? List.of() : codes.stream().filter(StringUtils::hasText)
                .map(String::trim).distinct().toList();
        if (wanted.isEmpty()) {
            return "—";
        }
        return wanted.stream().map(code -> planningData.equipmentLabels().getOrDefault(normalize(code), code))
                .sorted(String.CASE_INSENSITIVE_ORDER).collect(Collectors.joining(", "));
    }

    private static boolean same(String first, String second) {
        return first != null && second != null && first.equalsIgnoreCase(second);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
