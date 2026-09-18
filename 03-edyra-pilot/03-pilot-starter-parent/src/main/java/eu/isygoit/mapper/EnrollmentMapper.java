package eu.isygoit.mapper;

import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.model.Enrollment;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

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
}