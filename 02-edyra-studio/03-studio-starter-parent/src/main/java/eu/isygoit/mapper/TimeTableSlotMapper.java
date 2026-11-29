package eu.isygoit.mapper;

import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.model.TimeTableSlot;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link TimeTableSlot} ↔ {@link TimetableSlotDto}.
 * <p>
 * All parent refs ({@code timetable}, {@code subject}, {@code teacher},
 * {@code room}) are String business codes on both sides — mapped
 * one-to-one. The read-only {@code *Ref} fields are not part of the DTO.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface TimeTableSlotMapper extends EntityMapper<TimeTableSlot, TimetableSlotDto> {
}