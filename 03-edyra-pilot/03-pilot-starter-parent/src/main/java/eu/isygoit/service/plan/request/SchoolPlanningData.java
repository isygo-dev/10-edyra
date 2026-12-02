package eu.isygoit.service.plan.request;

import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.repository.ResourceRepository;
import eu.isygoit.repository.StudentRepository;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public final class SchoolPlanningData {

    private static final List<IEnumResourceCategory.Types> EQUIPMENT_CATEGORIES = List.of(
            IEnumResourceCategory.Types.EQUIPEMENT_PEDAGOGIQUE,
            IEnumResourceCategory.Types.MATERIEL_PEDAGOGIQUE,
            IEnumResourceCategory.Types.INFORMATIQUE,
            IEnumResourceCategory.Types.AUDIOVISUEL,
            IEnumResourceCategory.Types.MOBILIER);
    private static final List<IEnumResourceStatus.Types> EQUIPMENT_STATUSES = List.of(
            IEnumResourceStatus.Types.AVAILABLE, IEnumResourceStatus.Types.ASSIGNED);

    private final StudentRepository studentRepository;
    private final ResourceRepository resourceRepository;

    public SchoolPlanningData(StudentRepository studentRepository, ResourceRepository resourceRepository) {
        this.studentRepository = studentRepository;
        this.resourceRepository = resourceRepository;
    }

    public Snapshot load(String tenant, List<SchoolClass> classes) {
        Set<String> classCodes = classes.stream()
                .map(SchoolClass::getCode)
                .filter(StringUtils::hasText)
                .map(SchoolPlanningData::normalize)
                .collect(Collectors.toSet());
        Map<String, Integer> enrolledByClass = new HashMap<>();
        if (!classCodes.isEmpty()) {
            studentRepository.countStudentsByClasses(tenant, classCodes).forEach(count ->
                    enrolledByClass.put(normalize(count.getClassCode()),
                            Math.toIntExact(count.getStudentCount())));
        }
        Map<String, Integer> classSizes = new HashMap<>();
        for (SchoolClass schoolClass : classes) {
            int size = schoolClass.getMaxStudents() != null
                    ? schoolClass.getMaxStudents()
                    : enrolledByClass.getOrDefault(normalize(schoolClass.getCode()), 0);
            classSizes.put(normalize(schoolClass.getCode()), size);
        }

        Map<Long, Set<String>> equipmentByRoom = new HashMap<>();
        resourceRepository.findRoomEquipmentByTenant(tenant, EQUIPMENT_CATEGORIES, EQUIPMENT_STATUSES).stream()
                .filter(resource -> resource.getRoomId() != null && StringUtils.hasText(resource.getCode()))
                .forEach(resource -> equipmentByRoom
                        .computeIfAbsent(resource.getRoomId(), ignored -> new HashSet<>())
                        .add(normalize(resource.getCode())));
        return new Snapshot(classSizes, equipmentByRoom);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    public record Snapshot(Map<String, Integer> classSizes, Map<Long, Set<String>> equipmentCodesByRoom) {
        public Snapshot {
            classSizes = Map.copyOf(classSizes);
            equipmentCodesByRoom = equipmentCodesByRoom.entrySet().stream().collect(Collectors.toUnmodifiableMap(
                    Map.Entry::getKey, entry -> Set.copyOf(entry.getValue())));
        }
    }
}
