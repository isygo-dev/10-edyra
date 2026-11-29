package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class MilestoneMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String project;
    private String name;
    private LocalDate dueDate;
    private boolean completed;
}
