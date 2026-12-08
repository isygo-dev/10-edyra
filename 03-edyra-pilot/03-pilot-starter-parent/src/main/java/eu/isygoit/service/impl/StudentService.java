package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.dto.data.AddressMapDto;
import eu.isygoit.exception.BadRequestException;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.Student;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.StudentRepository;
import eu.isygoit.service.IStudentService;
import eu.isygoit.util.CityCoordinates;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * CRUD service implementation for {@link Student}.
 * <p>
 * Mirrors {@link InstitutionService} for consistency across the pilot domain.
 */
@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectRepository(value = StudentRepository.class)
public class StudentService
        extends CodeAssignableTenantService<Long, Student, StudentRepository>
        implements IStudentService {

    static final String ADMISSION_PREFIX = "ADM-";

    /**
     * The admission number of a student: "ADM-" followed by the student code.
     */
    static String admissionNumberFor(String code) {
        return ADMISSION_PREFIX + code;
    }

    private static void rejectChange(String field, String stored, String requested) {
        if (StringUtils.hasText(requested) && StringUtils.hasText(stored) && !stored.equals(requested)) {
            throw new BadRequestException("The student " + field + " cannot be changed");
        }
    }

    /**
     * The student code is always server-assigned: a code sent with a new student is dropped.
     */
    @Override
    @Transactional
    public Student create(String tenant, Student student) {
        student.setCode(null);
        // The status after creation is moved by the workflow only; a student record starts before the admission.
        if (student.getStatus() == null) {
            student.setStatus(eu.isygoit.enums.IEnumStudentStatus.Types.PROSPECT);
        } else if (!eu.isygoit.enums.IEnumStudentStatus.INITIAL.contains(student.getStatus())) {
            throw eu.isygoit.exception.StatusTransitionException.refused("initialNotAllowed",
                    "A student cannot be created in status " + student.getStatus(),
                    eu.isygoit.exception.CodedManagedException.TRANSLATED_ARG_PREFIX
                            + "student.status." + student.getStatus());
        }
        return super.create(tenant, student);
    }

    /**
     * The code has just been assigned: the admission number is derived from it, once, and stored.
     */
    @Override
    public Student beforeCreate(String tenant, Student student) {
        student.setAdmissionNumber(admissionNumberFor(student.getCode()));
        return super.beforeCreate(tenant, student);
    }

    /**
     * The code and the admission number are permanent. A different value in the request is refused; an absent one
     * is filled from the stored student (so the generic update never generates a new code). The registration
     * number and the enrollment date are derived from the enrollments and cannot be written at all.
     */
    @Override
    @Transactional
    public Student update(String tenant, Student student) {
        if (student.getId() != null) {
            repository().findById(student.getId()).ifPresent(existing -> {
                rejectChange("code", existing.getCode(), student.getCode());
                rejectChange("admissionNumber", existing.getAdmissionNumber(), student.getAdmissionNumber());
                student.setCode(existing.getCode());
                student.setAdmissionNumber(existing.getAdmissionNumber());
                // The status is moved by the workflow (transition endpoint), never by a plain update.
                if (student.getStatus() == null) {
                    student.setStatus(existing.getStatus());
                } else if (student.getStatus() != existing.getStatus()) {
                    throw eu.isygoit.exception.StatusTransitionException.refused("useWorkflow",
                            "The status of a student is changed through the transition endpoint");
                }
            });
        }
        return super.update(tenant, student);
    }

    @Override
    @Transactional(readOnly = true)
    public List<eu.isygoit.dto.data.StudentLookupDto> lookupByClasses(String tenant, List<String> classCodes) {
        java.util.Set<String> normalized = classCodes == null ? java.util.Set.of() : classCodes.stream()
                .filter(StringUtils::hasText)
                .map(code -> code.trim().toLowerCase(java.util.Locale.ROOT))
                .collect(java.util.stream.Collectors.toSet());
        if (normalized.isEmpty()) {
            return List.of();
        }
        // Two sources: classes picked on the student record, and live class assignments of enrolments.
        List<eu.isygoit.repository.StudentLookupView> views = new java.util.ArrayList<>(
                repository().findActiveLookupByClasses(tenant, normalized,
                        eu.isygoit.enums.IEnumStudentStatus.Types.ENROLLED));
        views.addAll(repository().findActiveLookupByAssignments(tenant, normalized,
                eu.isygoit.enums.IEnumStudentStatus.Types.ENROLLED));
        java.util.Set<String> seen = new java.util.HashSet<>();
        return views.stream()
                .filter(view -> seen.add((view.getCode() + "|" + view.getClassCode()).toLowerCase(java.util.Locale.ROOT)))
                .map(view -> eu.isygoit.dto.data.StudentLookupDto.builder()
                        .code(view.getCode())
                        .firstName(view.getFirstName())
                        .lastName(view.getLastName())
                        .classCode(view.getClassCode())
                        .build())
                .sorted(java.util.Comparator
                        .comparing(eu.isygoit.dto.data.StudentLookupDto::getLastName,
                                java.util.Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                        .thenComparing(eu.isygoit.dto.data.StudentLookupDto::getFirstName,
                                java.util.Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                        .thenComparing(eu.isygoit.dto.data.StudentLookupDto::getCode,
                                java.util.Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressMapDto> findLocations(String tenant) {
        return repository().findLocationsByTenant(tenant).stream()
                .map(view -> {
                    CityCoordinates.Position position = CityCoordinates.find(view.getCity()).orElse(null);
                    return AddressMapDto.builder()
                            .id(view.getId())
                            .code(view.getCode())
                            .firstName(view.getFirstName())
                            .lastName(view.getLastName())
                            .address(view.getAddress())
                            .city(view.getCity() == null ? null : view.getCity().trim())
                            .postalCode(view.getPostalCode())
                            .country(view.getCountry())
                            .status(view.getStatus())
                            .latitude(position == null ? null : position.latitude())
                            .longitude(position == null ? null : position.longitude())
                            .build();
                })
                .toList();
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(Student.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("STU")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}