package eu.isygoit.dto.data;

import eu.isygoit.dto.common.LinkedFileDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
@AllArgsConstructor
public class DepartmentLinkedFileDto extends LinkedFileDto<Long> {
}