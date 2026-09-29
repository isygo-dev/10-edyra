package eu.isygoit.mapper;

import eu.isygoit.dto.data.EnrollmentMinDto;
import eu.isygoit.model.Enrollment;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link Enrollment} — used in list /
 * lookup endpoints. See {@link EnrollmentMapper} for the detail projection.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface EnrollmentMinMapper extends EntityMapper<Enrollment, EnrollmentMinDto> {
}
