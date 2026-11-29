package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumGroupStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

/**
 * List projection of an {@link eu.isygoit.model.AdmissionProspectGroup}.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionProspectGroupMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String tenant;
    private String groupName;
    private String organizationName;
    private String cohort;
    private String source;
    private String campaign;
    private LocalDate visitDate;
    private Integer expectedSize;
    private IEnumGroupStatus.Types status;
    /**
     * Members of the group, all statuses (read-only, computed by the server).
     */
    private Long memberCount;
    /**
     * Members still open in the pipeline (read-only, computed by the server).
     */
    private Long openMemberCount;
}
