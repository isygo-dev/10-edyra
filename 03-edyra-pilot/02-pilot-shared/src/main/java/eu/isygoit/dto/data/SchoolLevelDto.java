package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SchoolLevelDto extends SchoolLevelMinDto {

    private String description;
    private Integer minAge;
    private Integer maxAge;
    private String startGrade;
    private String endGrade;
    private Integer capacity;
    private String colorCode;
    private String icon;

    private List<SchoolLevelLinkedFileDto> additionalFiles;
}