package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumAdmissionContactPreference;
import eu.isygoit.enums.IEnumAdmissionStage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionProspectDto {
    private Long id;
    private String cohort;
    private String source;
    private String campaign;
    private LocalDate inquiryDate;
    private IEnumAdmissionStage currentStage;
    private Boolean contactConsent;
    private LocalDateTime consentDate;
    private String applicantName;
    private String contactEmail;
    private String contactPhone;
    private IEnumAdmissionContactPreference contactPreference;

    @Builder.Default
    private List<AdmissionStageHistoryDto> history = new ArrayList<>();
}
