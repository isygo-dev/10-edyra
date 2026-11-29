package eu.isygoit.mapper;

import eu.isygoit.dto.data.DepartmentMinDto;
import eu.isygoit.model.Department;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface DepartmentMinMapper extends EntityMapper<Department, DepartmentMinDto> {
}