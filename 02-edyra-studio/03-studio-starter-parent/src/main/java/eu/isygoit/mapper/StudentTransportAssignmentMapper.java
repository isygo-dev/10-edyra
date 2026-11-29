package eu.isygoit.mapper;

import eu.isygoit.dto.data.StudentTransportAssignmentDto;
import eu.isygoit.model.StudentTransportAssignment;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface StudentTransportAssignmentMapper
        extends EntityMapper<StudentTransportAssignment, StudentTransportAssignmentDto> {
}
