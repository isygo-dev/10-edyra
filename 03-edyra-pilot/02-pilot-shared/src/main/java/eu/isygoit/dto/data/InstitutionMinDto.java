package eu.isygoit.dto.data;

import eu.isygoit.dto.IDto;
import eu.isygoit.dto.IFileUploadDto;
import eu.isygoit.dto.IIdAssignableDto;
import eu.isygoit.dto.IImageUploadDto;
import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;

import java.util.List;

/**
 * Institution general information — mirrors {@code InstitutionProfile}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class InstitutionMinDto extends AuditableIdAssignableDto<Long> implements IImageUploadDto, IFileUploadDto {

    private Long id;
    private String code;
    private Boolean active;

    private String imagePath; //IImageUploadDto
    private String originalFileName; //IFileUploadDto

    private List<InstitutionLinkedFileDto> additionalFiles;
}