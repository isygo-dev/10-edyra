package eu.isygoit.mapper;

import eu.isygoit.dto.data.AcademicPeriodMinDto;
import eu.isygoit.model.AcademicPeriod;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link AcademicPeriod} — used in list /
 * lookup endpoints. See {@link AcademicPeriodMapper} for the detail
 * projection.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface AcademicPeriodMinMapper extends EntityMapper<AcademicPeriod, AcademicPeriodMinDto> {
}