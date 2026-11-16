package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumAdmissionContactPreference;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionProspectCreateDto {

    @NotBlank
    @Size(max = 50)
    private String cohort;

    @NotBlank
    @Size(max = 100)
    private String source;

    @NotBlank
    @Size(max = 100)
    private String campaign;

    @NotNull
    private LocalDate inquiryDate;

    @Size(max = 120)
    private String applicantName;

    @Size(max = 160)
    private String contactEmail;

    @Size(max = 30)
    private String contactPhone;

    private IEnumAdmissionContactPreference.Types contactPreference;

    @NotNull
    private Boolean contactConsent;
}
