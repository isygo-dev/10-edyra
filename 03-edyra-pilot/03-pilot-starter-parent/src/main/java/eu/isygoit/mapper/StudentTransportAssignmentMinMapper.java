package eu.isygoit.mapper;

import eu.isygoit.dto.data.StudentTransportAssignmentMinDto;
import eu.isygoit.model.StudentTransportAssignment;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface StudentTransportAssignmentMinMapper
        extends EntityMapper<StudentTransportAssignment, StudentTransportAssignmentMinDto> {
}
