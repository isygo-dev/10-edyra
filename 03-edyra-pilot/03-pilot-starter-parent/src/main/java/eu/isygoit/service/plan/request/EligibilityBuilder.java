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

    /**
     * Narrows the room candidates of an ORDINARY lesson (no required room type, equipment or accessibility) to shrink the
     * model: every extra room is an optional interval per lesson in the solver.
     * <ol>
     *   <li>the class's home room, when it is eligible and used by this class alone (a shared home room would turn the
     *       narrowing into a hard clash);</li>
     *   <li>otherwise the eligible CLASSROOM-type rooms, when that is a strict subset (labs, gyms, amphitheatres are kept
     *       for lessons that ask for them);</li>
     *   <li>otherwise the unchanged list.</li>
     * </ol>
     * This is a heuristic restriction, not a pure symmetry cut: it is applied for the fast/balanced generation levels only.
     */
    public static List<String> narrowRooms(TeachingRequirement requirement, SchoolClass schoolClass,
                                           List<String> eligibleRoomIds, List<Room> rooms,
                                           Map<String, Integer> homeRoomUse) {
        boolean specialised = StringUtils.hasText(requirement.getRequiredRoomType())
                || Boolean.TRUE.equals(requirement.getRequiresAccessibleRoom())
                || requirement.getRequiredEquipmentCodes() != null
                && requirement.getRequiredEquipmentCodes().stream().anyMatch(StringUtils::hasText);
        if (specialised || eligibleRoomIds.size() < 2) {
            return eligibleRoomIds;
        }
        String home = schoolClass.getHomeRoom();
        if (StringUtils.hasText(home) && homeRoomUse.getOrDefault(normalize(home), 0) == 1) {
            String homeId = ROOM_RESOURCE + home.trim();
            for (String id : eligibleRoomIds) {
                if (id.equalsIgnoreCase(homeId)) {
                    return List.of(id);
                }
            }
        }
        Set<String> classroomIds = rooms.stream()
                .filter(room -> room.getType() == eu.isygoit.enums.IEnumRoomType.Types.CLASSROOM)
                .map(room -> ROOM_RESOURCE + room.getCode())
                .collect(Collectors.toSet());
        List<String> classrooms = eligibleRoomIds.stream().filter(classroomIds::contains).toList();
        return !classrooms.isEmpty() && classrooms.size() < eligibleRoomIds.size() ? classrooms : eligibleRoomIds;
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
