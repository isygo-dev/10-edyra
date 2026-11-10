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
import eu.isygoit.model.Student;
import eu.isygoit.model.TeachingGroup;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyService;
import eu.isygoit.repository.SchoolClassRepository;
import eu.isygoit.repository.SchoolYearRepository;
import eu.isygoit.repository.StudentRepository;
import eu.isygoit.repository.TeachingGroupRepository;
import eu.isygoit.service.ITeachingGroupService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyService.class)
@InjectRepository(value = TeachingGroupRepository.class)
public class TeachingGroupService
        extends CodeAssignableTenantService<Long, TeachingGroup, TeachingGroupRepository>
        implements ITeachingGroupService {

    private final TeachingGroupRepository teachingGroupRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SchoolYearRepository schoolYearRepository;
    private final StudentRepository studentRepository;

    public TeachingGroupService(TeachingGroupRepository teachingGroupRepository,
                                SchoolClassRepository schoolClassRepository,
                                SchoolYearRepository schoolYearRepository,
                                StudentRepository studentRepository) {
        this.teachingGroupRepository = teachingGroupRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.schoolYearRepository = schoolYearRepository;
        this.studentRepository = studentRepository;
    }

    @Override
    @Transactional
    public TeachingGroup create(String tenant, TeachingGroup group) {
        if (group == null) {
            throw new BadRequestException("A teaching group is required.");
        }
        group.setCode(null);
        prepareGroup(tenant, group);
        return super.create(tenant, group);
    }

    @Override
    @Transactional
    public TeachingGroup update(String tenant, TeachingGroup group) {
        if (group.getId() == null) {
            throw new BadRequestException("A teaching group id is required for update.");
        }
        TeachingGroup existing = teachingGroupRepository.findByTenantAndId(tenant, group.getId())
                .orElseThrow(() -> new ObjectNotFoundException("with id: " + group.getId()));
        if (StringUtils.hasText(group.getCode()) && !existing.getCode().equalsIgnoreCase(group.getCode())) {
            throw new BadRequestException("A teaching group code cannot be changed.");
        }
        if (!existing.getSchoolYear().equalsIgnoreCase(group.getSchoolYear())) {
            throw new BadRequestException("A teaching group cannot be moved to another school year.");
        }
        group.setCode(existing.getCode());
        prepareGroup(tenant, group);
        return super.update(tenant, group);
    }

    private void prepareGroup(String tenant, TeachingGroup group) {
        if (group == null || !StringUtils.hasText(group.getName()) || group.getType() == null
                || !StringUtils.hasText(group.getSchoolYear())) {
            throw new BadRequestException("Group name, type, and school year are required.");
        }
        SchoolYear schoolYear = schoolYearRepository.findByTenantAndCode(tenant, group.getSchoolYear().trim())
                .orElseThrow(() -> new BadRequestException("The selected school year is invalid for this tenant."));
        group.setSchoolYear(schoolYear.getCode());

        Set<String> classCodes = requestedCodes(group.getSchoolClasses(), SchoolClass::getCode);
        if (classCodes.isEmpty()) {
            throw new BadRequestException("A teaching group must be linked to at least one source class.");
        }
        List<SchoolClass> classes = schoolClassRepository.findByTenantYearAndCodes(
                tenant, schoolYear.getCode(), classCodes);
        requireAllFound(classCodes, classes.stream().map(SchoolClass::getCode).collect(Collectors.toSet()),
                "Every source class must belong to this tenant and school year.");

        Set<String> studentCodes = requestedCodes(group.getStudents(), Student::getCode);
        List<Student> students = studentCodes.isEmpty() ? List.of()
                : studentRepository.findByTenantAndCodesWithClasses(tenant, studentCodes);
        requireAllFound(studentCodes, students.stream().map(Student::getCode).collect(Collectors.toSet()),
                "Every group member must belong to this tenant.");

        Set<String> classCodeSet = classes.stream().map(SchoolClass::getCode)
                .map(TeachingGroupService::normalizeCode).collect(Collectors.toSet());
        boolean membersOutsideSourceClasses = students.stream().anyMatch(student ->
                student.getClasses() == null || student.getClasses().stream()
                        .map(SchoolClass::getCode)
                        .map(TeachingGroupService::normalizeCode)
                        .noneMatch(classCodeSet::contains));
        if (membersOutsideSourceClasses) {
            throw new BadRequestException("Every group member must belong to at least one of its source classes.");
        }

        group.setTenant(tenant);
        group.setSchoolClasses(new HashSet<>(classes));
        group.setStudents(new HashSet<>(students));
    }

    private static <T> Set<String> requestedCodes(Set<T> values, Function<T, String> codeExtractor) {
        if (values == null) {
            return Set.of();
        }
        Set<String> codes = new HashSet<>();
        for (T value : values) {
            String code = value == null ? null : codeExtractor.apply(value);
            if (!StringUtils.hasText(code)) {
                throw new BadRequestException("Every referenced class and student must have a code.");
            }
            codes.add(normalizeCode(code));
        }
        return codes;
    }

    private static void requireAllFound(Set<String> requested, Set<String> found, String message) {
        if (!found.stream().map(TeachingGroupService::normalizeCode).collect(Collectors.toSet()).containsAll(requested)) {
            throw new BadRequestException(message);
        }
    }

    private static String normalizeCode(String code) {
        return code.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(TeachingGroup.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("TGR")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}
