package eu.isygoit.dto.data;

import eu.isygoit.dto.IFileUploadDto;
import eu.isygoit.dto.IImageUploadDto;
import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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