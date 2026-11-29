package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentDto extends DepartmentMinDto {

    private String description;
    private List<ServiceDto> services;
    private List<DepartmentLinkedFileDto> additionalFiles;
}