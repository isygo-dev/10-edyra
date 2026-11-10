package eu.isygoit.mapper;

import eu.isygoit.dto.data.TeacherPlanningProfileDto;
import eu.isygoit.model.TeacherPlanningProfile;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = "spring")
public interface TeacherPlanningProfileMapper
        extends EntityMapper<TeacherPlanningProfile, TeacherPlanningProfileDto> {
}
