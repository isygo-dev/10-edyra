package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumSchoolCycle;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SchoolLevelDto {

    private Long id;
    private String name;
    private String code;
    private IEnumSchoolCycle.Types cycle;          // e.g. "Collège", "Lycée"
    private Integer orderIndex;
    private Boolean active;
}