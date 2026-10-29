package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.enums.IEnumSectionStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Transport representation of {@link eu.isygoit.model.SchoolSection} —
 * lightweight projection used by pickers and list views.
 *
 * <p>This is the <b>write-side</b> counterpart of the {@code section} code
 * stored on {@link SchoolClassMinDto}: a class only carries the business
 * {@code code} of its section.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SchoolSectionMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private String name;

    private IEnumSectionStatus.Types status;
}