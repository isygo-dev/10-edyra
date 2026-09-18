package eu.isygoit.mapper;

import eu.isygoit.dto.data.AssignmentDto;
import eu.isygoit.model.Assignment;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Assignment} ↔ {@link AssignmentDto}.
 * <p>
 * The {@code enrollment} write-side field is a {@code Long} (parent
 * {@code Enrollment} is not codifiable); {@code schoolClass} is a String
 * business code (parent {@code SchoolClass} is codifiable). Both are mapped
 * one-to-one.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface AssignmentMapper extends EntityMapper<Assignment, AssignmentDto> {
}