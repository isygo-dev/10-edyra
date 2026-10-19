package eu.isygoit.dto.data;

import eu.isygoit.dto.common.LinkedFileMinDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
@AllArgsConstructor
public class DepartmentLinkedFileDto extends LinkedFileMinDto<Long> {
}