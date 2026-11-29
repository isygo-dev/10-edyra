package eu.isygoit.dto.data;

import com.fasterxml.jackson.annotation.JsonProperty;
import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.enums.IEnumProspectStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

/**
 * List projection of an {@link eu.isygoit.model.AdmissionProspect}: what the cards and the grid show.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionProspectMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String tenant;
    private Long groupId;
    private String cohort;
    private String source;
    private String campaign;
    private LocalDate inquiryDate;
    private String firstName;
    private String lastName;
    private String contactEmail;
    private String contactPhone;
    /**
     * Pipeline stage; moved by the workflow only (the generic update ignores it).
     */
    private IEnumAdmissionStage.Types currentStage;
    /**
     * OPEN / CONVERTED / LOST; moved by the workflow only.
     */
    private IEnumProspectStatus.Types status;
    /**
     * Business code of the staff member in charge.
     */
    private String owner;
    private LocalDate nextFollowUpDate;

    /**
     * Derived, never taken from a request.
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public String getFullName() {
        String f = firstName == null ? "" : firstName;
        String l = lastName == null ? "" : lastName;
        return (f + " " + l).trim();
    }
}
