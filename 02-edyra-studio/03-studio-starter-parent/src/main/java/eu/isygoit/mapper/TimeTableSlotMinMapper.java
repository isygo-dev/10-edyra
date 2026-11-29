package eu.isygoit.mapper;

import eu.isygoit.dto.data.TimetableSlotMinDto;
import eu.isygoit.model.TimeTableSlot;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link TimeTableSlot} — used in list /
 * lookup endpoints. See {@link TimeTableSlotMapper} for the detail
 * projection.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface TimeTableSlotMinMapper extends EntityMapper<TimeTableSlot, TimetableSlotMinDto> {
}
