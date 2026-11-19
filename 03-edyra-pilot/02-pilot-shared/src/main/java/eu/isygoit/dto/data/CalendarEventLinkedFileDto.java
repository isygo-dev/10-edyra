package eu.isygoit.dto.data;

import eu.isygoit.dto.common.LinkedFileDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

@Getter
@AllArgsConstructor
@SuperBuilder
public class CalendarEventLinkedFileDto extends LinkedFileDto<Long> {
}