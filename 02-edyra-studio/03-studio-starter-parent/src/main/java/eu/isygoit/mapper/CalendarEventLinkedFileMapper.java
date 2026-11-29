package eu.isygoit.mapper;

import eu.isygoit.dto.data.CalendarEventLinkedFileDto;
import eu.isygoit.model.CalendarEventLinkedFile;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * The interface SchoolLevel linked file mapper.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface CalendarEventLinkedFileMapper extends EntityMapper<CalendarEventLinkedFile, CalendarEventLinkedFileDto> {
}
