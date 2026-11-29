package eu.isygoit.mapper;

import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.model.Staff;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Staff} ↔ {@link StaffMinDto}.
 * <p>
 * Used when a lightweight staff reference is needed (e.g. inside
 * timetable, assignment, or evaluation DTOs).
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface StaffMinMapper extends EntityMapper<Staff, StaffMinDto> {
}