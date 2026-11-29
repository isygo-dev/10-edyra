package eu.isygoit.mapper;

import eu.isygoit.dto.data.StudentAttendanceMinDto;
import eu.isygoit.model.StudentAttendance;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface StudentAttendanceMinMapper extends EntityMapper<StudentAttendance, StudentAttendanceMinDto> {
}
