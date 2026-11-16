package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableDto;
import eu.isygoit.enums.IEnumAdmissionContactPreference;
import eu.isygoit.enums.IEnumAdmissionStage;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionProspectDto extends AuditableDto {
    private Long id;
    private String cohort;
    private String source;
    private String campaign;
    private LocalDate inquiryDate;
    private IEnumAdmissionStage.Types currentStage;
    private Boolean contactConsent;
    private LocalDateTime consentDate;
    private String applicantName;
    private String contactEmail;
    private String contactPhone;
    private IEnumAdmissionContactPreference.Types contactPreference;

    @Builder.Default
    private List<AdmissionStageHistoryDto> history = new ArrayList<>();
}
