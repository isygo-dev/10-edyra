package eu.isygoit.mapper;

import eu.isygoit.dto.data.KpiMinDto;
import eu.isygoit.model.Kpi;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link Kpi} — used in list / lookup
 * endpoints. See {@link KpiMapper} for the detail projection.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface KpiMinMapper extends EntityMapper<Kpi, KpiMinDto> {
}
