package eu.isygoit.dto.data;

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
    private String cycle;          // e.g. "Collège", "Lycée"
    private Integer orderIndex;
    private Boolean active;
}