package eu.isygoit.mapper;

import eu.isygoit.dto.data.KpiDto;
import eu.isygoit.model.Kpi;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Kpi} ↔ {@link KpiDto}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface KpiMapper extends EntityMapper<Kpi, KpiDto> {
}