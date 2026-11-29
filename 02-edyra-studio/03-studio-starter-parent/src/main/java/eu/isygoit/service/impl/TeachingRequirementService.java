package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
import eu.isygoit.exception.BadRequestException;
import eu.isygoit.exception.ObjectNotFoundException;
import eu.isygoit.model.*;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.*;
import eu.isygoit.service.ITeachingRequirementService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectRepository(value = TeachingRequirementRepository.class)
public class TeachingRequirementService
        extends CodeAssignableTenantService<Long, TeachingRequirement, TeachingRequirementRepository>
        implements ITeachingRequirementService {

    private final TeachingRequirementRepository requirementRepository;
    private final SchoolYearRepository schoolYearRepository;
    private final SchoolLevelRepository schoolLevelRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final ResourceRepository resourceRepository;

    public TeachingRequirementService(TeachingRequirementRepository requirementRepository,
                                      SchoolYearRepository schoolYearRepository,
                                      SchoolLevelRepository schoolLevelRepository,
                                      SubjectRepository subjectRepository,
                                      TeacherRepository teacherRepository,
                                      ResourceRepository resourceRepository) {
        this.requirementRepository = requirementRepository;
        this.schoolYearRepository = schoolYearRepository;
        this.schoolLevelRepository = schoolLevelRepository;
        this.subjectRepository = subjectRepository;
        this.teacherRepository = teacherRepository;
        this.resourceRepository = resourceRepository;
    }

    @Override
    @Transactional
    public TeachingRequirement create(String tenant, TeachingRequirement requirement) {
        if (requirement == null) {
            throw new BadRequestException("A teaching requirement is required.");
        }
        requirement.setCode(null);
        prepareRequirement(tenant, requirement);
        return super.create(tenant, requirement);
    }

    @Override
    @Transactional
    public TeachingRequirement update(String tenant, TeachingRequirement requirement) {
        if (requirement == null || requirement.getId() == null) {
            throw new BadRequestException("A teaching requirement id is required for update.");
        }
        TeachingRequirement existing = requirementRepository.findByTenantAndId(tenant, requirement.getId())
                .orElseThrow(() -> new ObjectNotFoundException("with id: " + requirement.getId()));
        if (StringUtils.hasText(requirement.getCode())
                && !existing.getCode().equalsIgnoreCase(requirement.getCode())) {
            throw new BadRequestException("A teaching requirement code cannot be changed.");
        }
        requirement.setCode(existing.getCode());
        prepareRequirement(tenant, requirement);
        return super.update(tenant, requirement);
    }

    private void prepareRequirement(String tenant, TeachingRequirement requirement) {
        if (!StringUtils.hasText(requirement.getName())
                || !StringUtils.hasText(requirement.getSchoolYear())
                || !StringUtils.hasText(requirement.getSchoolLevel())
                || !StringUtils.hasText(requirement.getSubject())) {
            throw new BadRequestException("Requirement name, school year, school level, and subject are required.");
        }
        if (requirement.getSessionsPerWeek() == null || requirement.getSessionsPerWeek() < 1
                || requirement.getSessionDurationMinutes() == null || requirement.getSessionDurationMinutes() < 1) {
            throw new BadRequestException("Weekly sessions and session duration must be positive.");
        }
        if (requirement.getConsecutiveSlots() != null
                && (requirement.getConsecutiveSlots() < 1
                || requirement.getConsecutiveSlots() > requirement.getSessionsPerWeek())) {
            throw new BadRequestException("Consecutive slots must be positive and no greater than weekly sessions.");
        }
        if (requirement.getMaxSessionsPerDay() != null
                && (requirement.getMaxSessionsPerDay() < 1
                || requirement.getMaxSessionsPerDay() > requirement.getSessionsPerWeek())) {
            throw new BadRequestException("Daily sessions must be positive and no greater than weekly sessions.");
        }

        SchoolYear schoolYear = schoolYearRepository.findByTenantAndCode(tenant, requirement.getSchoolYear().trim())
                .orElseThrow(() -> new BadRequestException("The selected school year is invalid for this tenant."));
        SchoolLevel schoolLevel = schoolLevelRepository
                .findByTenantAndCode(tenant, requirement.getSchoolLevel().trim())
                .orElseThrow(() -> new BadRequestException("The selected school level is invalid for this tenant."));
        Subject subject = subjectRepository.findByTenantAndCode(tenant, requirement.getSubject().trim())
                .orElseThrow(() -> new BadRequestException("The selected subject is invalid for this tenant."));
        if (subjectRepository.countTenantSubjectLevelLinks(tenant, subject.getCode(), schoolLevel.getCode()) == 0) {
            throw new BadRequestException("The selected subject is not configured for the selected school level.");
        }
        requirement.setTenant(tenant);
        requirement.setSchoolYear(schoolYear.getCode());
        requirement.setSchoolLevel(schoolLevel.getCode());
        requirement.setSubject(subject.getCode());

        List<String> requestedTeacherCodes = requirement.getCandidateTeacherCodes() == null
                ? List.of()
                : requirement.getCandidateTeacherCodes().stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .distinct()
                .toList();
        if (!requestedTeacherCodes.isEmpty()) {
            List<Teacher> candidates = teacherRepository.findScheduleCandidatesByTenantAndCodes(
                    tenant, requestedTeacherCodes);
            if (candidates.size() != requestedTeacherCodes.size()) {
                throw new BadRequestException("Every candidate teacher must belong to this tenant.");
            }
            Set<String> candidateCodes = candidates.stream()
                    .filter(teacher -> canTeachRequirement(teacher, subject.getCode(), schoolLevel.getCode()))
                    .map(Teacher::getCode)
                    .collect(Collectors.toSet());
            if (candidateCodes.size() != requestedTeacherCodes.size()) {
                throw new BadRequestException(
                        "Every candidate teacher must be qualified for the subject and school level.");
            }
            requirement.setCandidateTeacherCodes(candidates.stream().map(Teacher::getCode).toList());
        } else {
            requirement.setCandidateTeacherCodes(List.of());
        }

        List<String> requestedEquipmentCodes = requirement.getRequiredEquipmentCodes() == null
                ? List.of()
                : requirement.getRequiredEquipmentCodes().stream()
                .filter(StringUtils::hasText)
                .map(code -> code.trim().toLowerCase(Locale.ROOT))
                .distinct()
                .toList();
        if (!requestedEquipmentCodes.isEmpty()) {
            List<Resource> equipment = resourceRepository.findRoomEquipmentByTenantAndCodes(
                    tenant, requestedEquipmentCodes, roomEquipmentCategories(), roomEquipmentStatuses());
            if (equipment.size() != requestedEquipmentCodes.size()) {
                throw new BadRequestException(
                        "Every required equipment item must be an available resource assigned to a room.");
            }
            requirement.setRequiredEquipmentCodes(equipment.stream().map(Resource::getCode).toList());
        } else {
            requirement.setRequiredEquipmentCodes(List.of());
        }
    }

    private List<IEnumResourceCategory.Types> roomEquipmentCategories() {
        return List.of(IEnumResourceCategory.Types.EQUIPEMENT_PEDAGOGIQUE,
                IEnumResourceCategory.Types.MATERIEL_PEDAGOGIQUE,
                IEnumResourceCategory.Types.INFORMATIQUE,
                IEnumResourceCategory.Types.AUDIOVISUEL,
                IEnumResourceCategory.Types.MOBILIER);
    }

    private List<IEnumResourceStatus.Types> roomEquipmentStatuses() {
        return List.of(IEnumResourceStatus.Types.AVAILABLE, IEnumResourceStatus.Types.ASSIGNED);
    }

    private boolean canTeachRequirement(Teacher teacher, String subjectCode, String schoolLevel) {
        boolean subjectQualified = Objects.equals(teacher.getMainSubject(), subjectCode)
                || (teacher.getSecondarySubjects() != null
                && teacher.getSecondarySubjects().stream()
                .anyMatch(subject -> Objects.equals(subject.getCode(), subjectCode)));
        if (!subjectQualified) {
            return false;
        }
        if (teacher.getTeachingLevels() == null || teacher.getTeachingLevels().isEmpty()) {
            return true;
        }
        Set<String> teachingLevels = teacher.getTeachingLevels().stream()
                .map(SchoolLevel::getCode)
                .filter(Objects::nonNull)
                .map(code -> code.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
        return teachingLevels.contains(schoolLevel.toLowerCase(Locale.ROOT));
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(TeachingRequirement.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("TRQ")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}
