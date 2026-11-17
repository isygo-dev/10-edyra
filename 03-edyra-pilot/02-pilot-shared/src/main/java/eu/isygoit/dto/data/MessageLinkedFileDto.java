package eu.isygoit.dto.data;

import eu.isygoit.dto.common.LinkedFileMinDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

/**
 * Message additional (multi) linked file — transport DTO.
 * <p>
 * Mirrors {@link eu.isygoit.model.MessageLinkedFile}.
 */
@Getter
@SuperBuilder
@AllArgsConstructor
public class MessageLinkedFileDto extends LinkedFileMinDto<Long> {
}