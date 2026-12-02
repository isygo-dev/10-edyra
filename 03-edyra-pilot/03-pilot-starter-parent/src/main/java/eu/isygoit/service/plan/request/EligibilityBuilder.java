package eu.isygoit.service.plan.request;

import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.model.Room;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.model.Teacher;
import eu.isygoit.model.TeachingRequirement;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class EligibilityBuilder {

    private static final String TEACHER_RESOURCE = "teacher:";
    private static final String ROOM_RESOURCE = "room:";

    private EligibilityBuilder() {
    }

    public static List<String> eligibleTeachers(TeachingRequirement requirement,
                                                List<SchoolClass> targetClasses,
                                                Map<String, Teacher> teachersByCode,
                                                Map<String, String> teacherCalendarIds) {
        Set<String> requested = requirement.getCandidateTeacherCodes() == null
                ? Set.of() : requirement.getCandidateTeacherCodes().stream().map(EligibilityBuilder::normalize)
                .collect(Collectors.toSet());
        return teachersByCode.values().stream()
                .filter(teacher -> teacherCalendarIds.containsKey(normalize(teacher.getCode())))
                .filter(EligibilityBuilder::teacherEligibleForPlanning)
                .filter(teacher -> requested.isEmpty() || requested.contains(normalize(teacher.getCode())))
                .filter(teacher -> canTeachSubject(teacher, requirement.getSubject()))
                .filter(teacher -> targetClasses.stream()
                        .allMatch(schoolClass -> canTeachLevel(teacher, schoolClass.getSchoolLevel())))
                .map(teacher -> TEACHER_RESOURCE + teacher.getCode())
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    public static List<String> eligibleRooms(TeachingRequirement requirement, Integer headcount, List<Room> rooms,
                                             Map<String, String> roomCalendarIds,
                                             Map<Long, Set<String>> equipmentCodesByRoom) {
        Set<String> requiredEquipmentCodes = requirement.getRequiredEquipmentCodes() == null
                ? Set.of() : requirement.getRequiredEquipmentCodes().stream().filter(StringUtils::hasText)
                .map(EligibilityBuilder::normalize).collect(Collectors.toSet());
        return rooms.stream()
                .filter(room -> roomCalendarIds.containsKey(normalize(room.getCode())))
                .filter(room -> room.getCapacity() != null && headcount != null && room.getCapacity() >= headcount)
                .filter(room -> !StringUtils.hasText(requirement.getRequiredRoomType())
                        || room.getType() != null
                        && room.getType().name().equalsIgnoreCase(requirement.getRequiredRoomType()))
                .filter(room -> !Boolean.TRUE.equals(requirement.getRequiresAccessibleRoom())
                        || Boolean.TRUE.equals(room.getAccessible()))
                .filter(room -> equipmentCodesByRoom.getOrDefault(room.getId(), Set.of())
                        .containsAll(requiredEquipmentCodes))
                .map(room -> ROOM_RESOURCE + room.getCode())
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    public static boolean teacherEligibleForPlanning(Teacher teacher) {
        return teacher.getStatus() == IEnumTeacherStatus.Types.ACTIVE
                && teacher.getStaffRef() != null
                && teacher.getStaffRef().getStatus() != null
                && Set.of("ACTIVE", "PROBATION").contains(teacher.getStaffRef().getStatus().name());
    }

    public static boolean canTeachSubject(Teacher teacher, String subject) {
        return same(teacher.getMainSubject(), subject)
                || teacher.getSecondarySubjects() != null && teacher.getSecondarySubjects().stream()
                .anyMatch(item -> same(item.getCode(), subject));
    }

    public static boolean canTeachLevel(Teacher teacher, String level) {
        return !StringUtils.hasText(level) || teacher.getTeachingLevels() == null
                || teacher.getTeachingLevels().isEmpty()
                || teacher.getTeachingLevels().stream().anyMatch(item -> same(item.getCode(), level));
    }

    private static boolean same(String first, String second) {
        return first != null && second != null && first.equalsIgnoreCase(second);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
