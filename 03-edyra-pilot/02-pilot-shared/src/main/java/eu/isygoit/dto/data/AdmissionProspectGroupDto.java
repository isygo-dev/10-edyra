package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

/**
 * Detail projection of an {@link eu.isygoit.model.AdmissionProspectGroup}.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionProspectGroupDto extends AdmissionProspectGroupMinDto {

    private LocalDate inquiryDate;
    private String coordinatorName;
    private String coordinatorEmail;
    private String coordinatorPhone;
    /**
     * Business code of the staff member in charge.
     */
    private String owner;
    private String notes;
}
