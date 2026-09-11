package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumSchoolCycle;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SchoolLevelDto extends AuditableIdAssignableDto<Long> {

    // Identification
    private Long id;
    private String name;
    private String code;
    private String description;

    // Classification
    private IEnumSchoolCycle.Types cycle;
    private Integer orderIndex;

    // Age / grade range
    private Integer minAge;
    private Integer maxAge;
    private String startGrade;
    private String endGrade;

    // Capacity & metadata
    private Integer capacity;
    private String colorCode;
    private String icon;

    // Status
    private Boolean active;

    // Multi-file
    private List<SchoolLevelLinkedFileDto> additionalFiles;
}