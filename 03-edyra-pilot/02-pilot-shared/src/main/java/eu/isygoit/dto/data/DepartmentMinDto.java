package eu.isygoit.dto.data;

import eu.isygoit.dto.IFileUploadDto;
import eu.isygoit.dto.IImageUploadDto;
import eu.isygoit.dto.common.FileEntityDto;
import eu.isygoit.enums.IEnumDepartmentType;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentMinDto extends FileEntityDto<Long>
        implements IImageUploadDto, IFileUploadDto {

    private Long id;
    private String code;
    private String name;
    private IEnumDepartmentType.Types departmentType;
    private IEnumEnabledBinaryStatus.Types status;
    private String responsibleStaffCode;
    private String site;
    private String imagePath;
}