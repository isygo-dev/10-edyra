package eu.isygoit.dto.data;

import eu.isygoit.dto.IFileUploadDto;
import eu.isygoit.dto.IImageUploadDto;
import eu.isygoit.dto.common.FileEntityDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumServiceType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceMinDto extends FileEntityDto<Long>
        implements IImageUploadDto, IFileUploadDto {

    private Long id;
    private String code;
    private String name;
    private IEnumServiceType.Types serviceType;
    private IEnumEnabledBinaryStatus.Types status;
    private String responsibleStaffCode;
    private String site;
    private String departmentCode;
    private String imagePath;
}