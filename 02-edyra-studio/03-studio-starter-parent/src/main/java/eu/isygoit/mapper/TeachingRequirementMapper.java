package eu.isygoit.mapper;

import eu.isygoit.dto.data.TeachingRequirementDto;
import eu.isygoit.model.TeachingRequirement;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = "spring")
public interface TeachingRequirementMapper
        extends EntityMapper<TeachingRequirement, TeachingRequirementDto> {
}
