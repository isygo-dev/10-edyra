package eu.isygoit.mapper;

import eu.isygoit.dto.data.StudentAttendanceDto;
import eu.isygoit.model.StudentAttendance;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface StudentAttendanceMapper extends EntityMapper<StudentAttendance, StudentAttendanceDto> {
}
