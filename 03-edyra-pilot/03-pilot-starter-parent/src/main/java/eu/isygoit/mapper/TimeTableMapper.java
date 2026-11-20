package eu.isygoit.mapper;

import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.model.TimeTable;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link TimeTable} ↔ {@link TimetableDto}.
 * <p>
 * The {@code schoolClass} write-side field is a String business code. The
 * {@code slots} collection is mapped via {@link TimeTableSlotMapper}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface TimeTableMapper extends EntityMapper<TimeTable, TimetableDto> {

    @Mapping(target = "schoolClassName", source = "schoolClassRef.name")
    @Override
    TimetableDto entityToDto(TimeTable object);
}