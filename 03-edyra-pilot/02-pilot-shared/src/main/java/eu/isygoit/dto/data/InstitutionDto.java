package eu.isygoit.dto.data;

import eu.isygoit.dto.IFileUploadDto;
import eu.isygoit.dto.IImageUploadDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Institution general information — mirrors {@code InstitutionProfile}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class InstitutionDto extends InstitutionMinDto implements IImageUploadDto, IFileUploadDto {

    private InstitutionProfileDto institutionProfile;
}