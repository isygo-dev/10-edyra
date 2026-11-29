package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumAdmissionContactPreference;
import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumProspectLostReason;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Detail projection of an {@link eu.isygoit.model.AdmissionProspect}: {@link AdmissionProspectMinDto} plus the
 * rest of the record. The pipeline outcome (lost / converted) and the consent snapshot are read-only: they are
 * written by the workflow endpoints.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionProspectDto extends AdmissionProspectMinDto {

    private String intake;
    private LocalDate dateOfBirth;
    private IEnumGender.Types gender;
    private IEnumAdmissionContactPreference.Types contactPreference;
    /**
     * Business code of the school level the prospect applies to.
     */
    private String intendedLevel;
    private String notes;

    // ---------- read-only: written by the workflow ----------
    private IEnumProspectLostReason.Types lostReason;
    private LocalDateTime lostDate;
    private Long convertedStudentId;
    /**
     * Code of the enrollment the conversion created or linked (or the direct enrollment that closed the prospect).
     */
    private String convertedEnrollment;
    private LocalDateTime conversionDate;
    private Boolean contactConsent;
    private LocalDateTime consentDate;
}
