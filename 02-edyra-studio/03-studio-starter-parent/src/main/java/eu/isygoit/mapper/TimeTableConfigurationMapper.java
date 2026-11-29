package eu.isygoit.mapper;

import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.model.TimeTableConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = "spring")
public interface TimeTableConfigurationMapper
        extends EntityMapper<TimeTableConfiguration, TimeTableConfigurationDto> {
}
