package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumAudienceScope;
import eu.isygoit.enums.IEnumRecipientKind;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Transport representation of {@link eu.isygoit.model.RecipientGroup} — list
 * projection.
 *
 * <p>{@code code} is the business identifier used by
 * {@link MessageDto#getTargetGroups()}; {@code name} is the label shown in
 * pickers. {@code kind} and {@code scope} drive the display badges without
 * requiring the (potentially large) audience lists to be fetched.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class RecipientGroupMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String tenant;
    private String code;
    private String name;

    private IEnumRecipientKind.Types kind;
    private IEnumAudienceScope.Types scope;
    private String schoolYear;
}