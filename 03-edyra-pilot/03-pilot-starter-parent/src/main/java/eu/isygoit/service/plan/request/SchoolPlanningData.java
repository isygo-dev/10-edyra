package eu.isygoit.service.plan.request;

import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumSubjectStatus;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.model.TeachingRequirement;
import eu.isygoit.repository.SchoolLevelRepository;
import eu.isygoit.repository.ResourceRepository;
import eu.isygoit.repository.SubjectRepository;
import eu.isygoit.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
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
    @Autowired(required = false)
    private SubjectRepository subjectRepository;
    @Autowired(required = false)
    private SchoolLevelRepository schoolLevelRepository;

    public SchoolPlanningData(StudentRepository studentRepository, ResourceRepository resourceRepository) {
        this.studentRepository = studentRepository;
        this.resourceRepository = resourceRepository;
    }

    public Snapshot load(String tenant, List<SchoolClass> classes) {
        return load(tenant, classes, List.of());
    }

    public Snapshot load(String tenant, List<SchoolClass> classes, List<TeachingRequirement> requirements) {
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

        Set<String> subjectCodes = requirements.stream()
                .map(TeachingRequirement::getSubject)
                .filter(StringUtils::hasText)
                .map(SchoolPlanningData::normalize)
                .collect(Collectors.toSet());
        Set<String> levelCodes = new HashSet<>();
        classes.stream().map(SchoolClass::getSchoolLevel).filter(StringUtils::hasText)
                .map(SchoolPlanningData::normalize).forEach(levelCodes::add);
        requirements.stream().map(TeachingRequirement::getSchoolLevel).filter(StringUtils::hasText)
                .map(SchoolPlanningData::normalize).forEach(levelCodes::add);

        Map<String, Boolean> subjectActiveByCode = new HashMap<>();
        subjectCodes.forEach(code -> subjectActiveByCode.put(code, true));
        Map<String, String> subjectLabels = new HashMap<>();
        if (subjectRepository != null && !subjectCodes.isEmpty()) {
            subjectRepository.findByTenantAndLowerCodes(tenant, subjectCodes).forEach(subject -> {
                String code = normalize(subject.getCode());
                subjectActiveByCode.put(code, subject.getStatus() == null
                        || subject.getStatus() == IEnumSubjectStatus.Types.ACTIVE);
                subjectLabels.put(code, label(subject.getName(), subject.getCode()));
            });
        }

        Map<String, Boolean> levelEnabledByCode = new HashMap<>();
        levelCodes.forEach(code -> levelEnabledByCode.put(code, true));
        Map<String, String> levelLabels = new HashMap<>();
        if (schoolLevelRepository != null && !levelCodes.isEmpty()) {
            schoolLevelRepository.findByTenantAndLowerCodes(tenant, levelCodes).forEach(level -> {
                String code = normalize(level.getCode());
                levelEnabledByCode.put(code, level.getStatus() == null
                        || level.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED);
                levelLabels.put(code, label(level.getName(), level.getCode()));
            });
        }

        Set<String> equipmentCodes = requirements.stream()
                .filter(requirement -> requirement.getRequiredEquipmentCodes() != null)
                .flatMap(requirement -> requirement.getRequiredEquipmentCodes().stream())
                .filter(StringUtils::hasText)
                .map(SchoolPlanningData::normalize)
                .collect(Collectors.toSet());
        Map<String, String> equipmentLabels = new HashMap<>();
        if (!equipmentCodes.isEmpty()) {
            resourceRepository.findByTenantAndLowerCodes(tenant, equipmentCodes).forEach(resource ->
                    equipmentLabels.put(normalize(resource.getCode()),
                            label(resource.getName(), resource.getCode())));
        }

        Map<Long, Set<String>> equipmentByRoom = new HashMap<>();
        resourceRepository.findRoomEquipmentByTenant(tenant, EQUIPMENT_CATEGORIES, EQUIPMENT_STATUSES).stream()
                .filter(resource -> resource.getRoomId() != null && StringUtils.hasText(resource.getCode()))
                .forEach(resource -> equipmentByRoom
                        .computeIfAbsent(resource.getRoomId(), ignored -> new HashSet<>())
                        .add(normalize(resource.getCode())));
        return new Snapshot(classSizes, equipmentByRoom, subjectActiveByCode, levelEnabledByCode,
                subjectLabels, levelLabels, equipmentLabels);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private static String label(String name, String code) {
        if (!StringUtils.hasText(name)) {
            return java.util.Objects.toString(code, "—");
        }
        return StringUtils.hasText(code) && !name.trim().equalsIgnoreCase(code.trim())
                ? name.trim() + " (" + code.trim() + ")" : name.trim();
    }

    public record Snapshot(Map<String, Integer> classSizes,
                           Map<Long, Set<String>> equipmentCodesByRoom,
                           Map<String, Boolean> subjectActiveByCode,
                           Map<String, Boolean> levelEnabledByCode,
                           Map<String, String> subjectLabels,
                           Map<String, String> levelLabels,
                           Map<String, String> equipmentLabels) {
        public Snapshot {
            classSizes = Map.copyOf(classSizes);
            equipmentCodesByRoom = equipmentCodesByRoom.entrySet().stream().collect(Collectors.toUnmodifiableMap(
                    Map.Entry::getKey, entry -> Set.copyOf(entry.getValue())));
            subjectActiveByCode = Map.copyOf(subjectActiveByCode);
            levelEnabledByCode = Map.copyOf(levelEnabledByCode);
            subjectLabels = Map.copyOf(subjectLabels);
            levelLabels = Map.copyOf(levelLabels);
            equipmentLabels = Map.copyOf(equipmentLabels);
        }
    }
}
