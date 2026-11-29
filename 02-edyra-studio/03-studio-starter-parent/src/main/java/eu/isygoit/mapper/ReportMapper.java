package eu.isygoit.mapper;

import eu.isygoit.dto.data.ReportDto;
import eu.isygoit.model.Report;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Report} ↔ {@link ReportDto}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface ReportMapper extends EntityMapper<Report, ReportDto> {
}