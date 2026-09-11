package eu.isygoit.dto.data;

import eu.isygoit.dto.common.LinkedFileMinDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

/**
 * The type SchoolLevel linked file dto.
 * Mirrors {@link SchoolYearLinkedFileDto}.
 */
@Getter
@AllArgsConstructor
@SuperBuilder
public class SchoolLevelLinkedFileDto extends LinkedFileMinDto<Long> {
}