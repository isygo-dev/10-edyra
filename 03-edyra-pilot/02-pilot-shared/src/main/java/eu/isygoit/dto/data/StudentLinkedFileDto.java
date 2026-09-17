package eu.isygoit.dto.data;

import eu.isygoit.dto.common.LinkedFileMinDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

/**
 * Student additional (multi) linked file — transport DTO.
 * <p>
 * Mirrors {@link eu.isygoit.model.StudentLinkedFile}.
 */
@Getter
@SuperBuilder
@AllArgsConstructor
public class StudentLinkedFileDto extends LinkedFileMinDto<Long> {
}