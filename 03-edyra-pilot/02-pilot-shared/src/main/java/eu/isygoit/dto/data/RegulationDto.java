package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegulationDto {

    private Long id;
    private String category;       // "GRADING", "ATTENDANCE", "DISCIPLINE"
    private String key;
    private String value;
    private String description;
    private Boolean active;
}