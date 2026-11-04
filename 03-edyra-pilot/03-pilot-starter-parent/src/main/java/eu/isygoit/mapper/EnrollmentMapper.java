package eu.isygoit.mapper;

import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.model.Enrollment;
import eu.isygoit.model.Subject;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueCheckStrategy;
import org.springframework.util.CollectionUtils;

/**
 * Mapper for {@link Enrollment} ↔ {@link EnrollmentDto}.
 * <p>
 * Write-side fields {@code student} and {@code schoolYear} (String business
 * codes) are mapped one-to-one. Nested collections {@code payments} and
 * {@code assignments} are mapped via {@link PaymentMapper} and
 * {@link AssignmentMapper}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface EnrollmentMapper extends EntityMapper<Enrollment, EnrollmentDto> {

    @AfterMapping
    default void propagateTenantToPayments(@MappingTarget Enrollment enrollment) {
        if (enrollment.getTenant() == null || CollectionUtils.isEmpty(enrollment.getPayments())) {
            return;
        }
        enrollment.getPayments()
                .forEach(payment -> payment.setTenant(enrollment.getTenant()));
    }

    @AfterMapping
    default void propagateTenantToAssignments(@MappingTarget Enrollment enrollment) {
        if (enrollment.getTenant() == null || CollectionUtils.isEmpty(enrollment.getAssignments())) {
            return;
        }
        enrollment.getAssignments()
                .forEach(assignment -> assignment.setTenant(enrollment.getTenant()));
    }
}