package eu.isygoit.dto.data;

import eu.isygoit.dto.IFileUploadDto;
import eu.isygoit.dto.IImageUploadDto;
import eu.isygoit.dto.common.FileEntityDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * Institution general information — mirrors {@code InstitutionProfile}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class InstitutionMinDto extends FileEntityDto<Long>
        implements IImageUploadDto, IFileUploadDto {

    private Long id;
    private String code;
    private IEnumEnabledBinaryStatus.Types status;

    private String imagePath; //IImageUploadDto
}