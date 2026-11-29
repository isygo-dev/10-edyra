package eu.isygoit.mapper;

import eu.isygoit.dto.data.ReportMinDto;
import eu.isygoit.model.Report;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link Report}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface ReportMinMapper extends EntityMapper<Report, ReportMinDto> {
}