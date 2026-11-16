package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumAdmissionContactPreference;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionContactUpdateDto {
    @NotNull
    private Boolean contactConsent;

    @Size(max = 120)
    private String applicantName;

    @Size(max = 160)
    private String contactEmail;

    @Size(max = 30)
    private String contactPhone;
    private IEnumAdmissionContactPreference.Types contactPreference;
}
