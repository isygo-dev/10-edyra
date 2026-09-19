package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.experimental.SuperBuilder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class MilestoneDto extends AuditableIdAssignableDto<Long> {
    private String name;
    private java.time.LocalDate dueDate;
    private boolean completed;
    private String description;
}