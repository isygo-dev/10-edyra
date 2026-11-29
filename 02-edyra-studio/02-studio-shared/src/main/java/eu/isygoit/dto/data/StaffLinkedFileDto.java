package eu.isygoit.dto.data;

import eu.isygoit.dto.common.LinkedFileDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

/**
 * Staff additional (multi) linked file — transport DTO.
 * <p>
 * Mirrors {@link eu.isygoit.model.StaffLinkedFile}.
 */
@Getter
@SuperBuilder
@AllArgsConstructor
public class StaffLinkedFileDto extends LinkedFileDto<Long> {
}