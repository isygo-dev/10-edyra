package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.exception.BadRequestException;
import eu.isygoit.exception.ObjectNotFoundException;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.model.Subject;
import eu.isygoit.model.TeachingGroup;
import eu.isygoit.model.TeachingRequirement;
import eu.isygoit.model.Teacher;
import eu.isygoit.model.SchoolLevel;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyService;
import eu.isygoit.repository.SchoolClassRepository;
import eu.isygoit.repository.SchoolYearRepository;
import eu.isygoit.repository.SubjectRepository;
import eu.isygoit.repository.TeachingGroupRepository;
import eu.isygoit.repository.TeachingRequirementRepository;
import eu.isygoit.repository.TeacherRepository;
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
@InjectCodeGenKms(value = KmsIncrementalKeyService.class)
@InjectRepository(value = TeachingRequirementRepository.class)
public class TeachingRequirementService
        extends CodeAssignableTenantService<Long, TeachingRequirement, TeachingRequirementRepository>
        implements ITeachingRequirementService {

    private final TeachingRequirementRepository requirementRepository;
    private final TeachingGroupRepository groupRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SchoolYearRepository schoolYearRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;

    public TeachingRequirementService(TeachingRequirementRepository requirementRepository,
                                      TeachingGroupRepository groupRepository,
                                      SchoolClassRepository schoolClassRepository,
                                      SchoolYearRepository schoolYearRepository,
                                      SubjectRepository subjectRepository,
                                      TeacherRepository teacherRepository) {
        this.requirementRepository = requirementRepository;
        this.groupRepository = groupRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.schoolYearRepository = schoolYearRepository;
        this.subjectRepository = subjectRepository;
        this.teacherRepository = teacherRepository;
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
                || !StringUtils.hasText(requirement.getSubject())) {
            throw new BadRequestException("Requirement name, school year, and subject are required.");
        }
        if ((StringUtils.hasText(requirement.getSchoolClass())
                == StringUtils.hasText(requirement.getTeachingGroup()))) {
            throw new BadRequestException("A teaching requirement must target exactly one class or teaching group.");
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
        Subject subject = subjectRepository.findByTenantAndCode(tenant, requirement.getSubject().trim())
                .orElseThrow(() -> new BadRequestException("The selected subject is invalid for this tenant."));
        requirement.setTenant(tenant);
        requirement.setSchoolYear(schoolYear.getCode());
        requirement.setSubject(subject.getCode());

        List<SchoolClass> targetClasses;
        if (StringUtils.hasText(requirement.getSchoolClass())) {
            SchoolClass schoolClass = schoolClassRepository
                    .findByTenantAndCode(tenant, requirement.getSchoolClass().trim())
                    .filter(value -> value.getSchoolYear().equalsIgnoreCase(schoolYear.getCode()))
                    .orElseThrow(() -> new BadRequestException(
                            "The selected class does not belong to this tenant and school year."));
            requirement.setSchoolClass(schoolClass.getCode());
            targetClasses = List.of(schoolClass);
            requirement.setTeachingGroup(null);
        } else {
            TeachingGroup group = groupRepository
                    .findByTenantAndCodeWithClasses(tenant, requirement.getTeachingGroup().trim())
                    .filter(value -> value.getSchoolYear().equalsIgnoreCase(schoolYear.getCode()))
                    .orElseThrow(() -> new BadRequestException(
                            "The selected teaching group does not belong to this tenant and school year."));
            requirement.setTeachingGroup(group.getCode());
            requirement.setSchoolClass(null);
            targetClasses = List.copyOf(group.getSchoolClasses());
            if (targetClasses.isEmpty()) {
                throw new BadRequestException("The selected teaching group has no source classes.");
            }
        }

        boolean subjectAvailableForEveryClass = targetClasses.stream()
                .map(SchoolClass::getSchoolLevel)
                .filter(Objects::nonNull)
                .allMatch(level -> subjectRepository.countTenantSubjectLevelLinks(
                        tenant, subject.getCode(), level) > 0);
        if (!subjectAvailableForEveryClass) {
            throw new BadRequestException("The selected subject is not configured for every target class level.");
        }
        if (targetClasses.stream().anyMatch(schoolClass -> !StringUtils.hasText(schoolClass.getSchoolLevel()))) {
            throw new BadRequestException("Every target class must have a school level.");
        }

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
                    .filter(teacher -> canTeachRequirement(teacher, subject.getCode(), targetClasses))
                    .map(Teacher::getCode)
                    .collect(Collectors.toSet());
            if (candidateCodes.size() != requestedTeacherCodes.size()) {
                throw new BadRequestException(
                        "Every candidate teacher must be qualified for the subject and target class levels.");
            }
            requirement.setCandidateTeacherCodes(candidates.stream().map(Teacher::getCode).toList());
        } else {
            requirement.setCandidateTeacherCodes(List.of());
        }
    }

    private boolean canTeachRequirement(Teacher teacher, String subjectCode, List<SchoolClass> targetClasses) {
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
        return targetClasses.stream()
                .map(SchoolClass::getSchoolLevel)
                .filter(Objects::nonNull)
                .allMatch(level -> teachingLevels.contains(level.toLowerCase(Locale.ROOT)));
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
