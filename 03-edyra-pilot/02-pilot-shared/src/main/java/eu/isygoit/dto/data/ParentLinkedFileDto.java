package eu.isygoit.dto.data;

import eu.isygoit.dto.common.LinkedFileMinDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

/**
 * Parent additional (multi) linked file — transport DTO.
 * <p>
 * Mirrors {@link eu.isygoit.model.ParentLinkedFile}.
 */
@Getter
@SuperBuilder
@AllArgsConstructor
public class ParentLinkedFileDto extends LinkedFileMinDto<Long> {
}