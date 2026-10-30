package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumSubjectCategory;
import eu.isygoit.enums.IEnumSubjectStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Transport representation of {@link eu.isygoit.model.Subject} — catalogue
 * entry. Per-level hours and coefficients live on
 * {@link SubjectForLevelDto}, exposed through {@link SubjectDto#getSubjectForLevels()}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SubjectMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String tenant;
    private String code;
    private String name;
    private IEnumSubjectCategory.Types category;
    private IEnumSubjectStatus.Types status;
}