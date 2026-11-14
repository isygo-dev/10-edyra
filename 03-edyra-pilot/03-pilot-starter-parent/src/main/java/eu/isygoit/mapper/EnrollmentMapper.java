package eu.isygoit.mapper;

import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.model.Enrollment;
import eu.isygoit.repository.StudentRepository;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueCheckStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * Mapper for {@link Enrollment} ↔ {@link EnrollmentDto}.
 * <p>
 * Write-side fields {@code student} and {@code schoolYear} (String business
 * codes) are mapped one-to-one. Nested collections {@code payments} and
 * {@code assignments} are mapped via {@link PaymentMapper} and
 * {@link AssignmentMapper}. The read-only {@code studentName} is looked up from the student code.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring",
        uses = AssignmentMapper.class)
public abstract class EnrollmentMapper implements EntityMapper<Enrollment, EnrollmentDto> {

    @Autowired
    private StudentRepository students;

    @AfterMapping
    protected void propagateTenantToPayments(@MappingTarget Enrollment enrollment) {
        if (enrollment.getTenant() == null || CollectionUtils.isEmpty(enrollment.getPayments())) {
            return;
        }
        enrollment.getPayments()
                .forEach(payment -> payment.setTenant(enrollment.getTenant()));
    }

    @AfterMapping
    protected void propagateTenantToAssignments(@MappingTarget Enrollment enrollment) {
        if (enrollment.getTenant() == null || CollectionUtils.isEmpty(enrollment.getAssignments())) {
            return;
        }
        enrollment.getAssignments()
                .forEach(assignment -> assignment.setTenant(enrollment.getTenant()));
    }

    @AfterMapping
    protected void fillStudentName(Enrollment entity, @MappingTarget EnrollmentDto dto) {
        String name = EnrollmentStudentName.of(entity, students);
        if (name != null) {
            dto.setStudentName(name);
        }
    }
}
