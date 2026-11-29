package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SubjectForLevelDto extends AuditableIdAssignableDto<Long> {

    private Long id;

    /**
     * Populated by the mapper from the parent {@link SubjectDto#getCode()}.
     */
    private String subject;

    private String schoolLevel;
    private SchoolLevelDto schoolLevelRef;

    /**
     * Denormalized display name — filled by the mapper from SchoolLevelServiceApi.
     */
    private String schoolLevelName;

    private Integer weeklyHours;

    private Integer coefficient;
}