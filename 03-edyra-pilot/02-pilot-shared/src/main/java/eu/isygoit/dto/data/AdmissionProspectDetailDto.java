package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * The full file of a prospect: the record, its group and its three trails (stage history, activities,
 * consent events), each most recent first.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionProspectDetailDto {

    private AdmissionProspectDto prospect;
    private AdmissionProspectGroupMinDto group;
    @Builder.Default
    private List<AdmissionProspectStageHistoryDto> stageHistory = new ArrayList<>();
    @Builder.Default
    private List<AdmissionProspectActivityDto> activities = new ArrayList<>();
    @Builder.Default
    private List<AdmissionProspectConsentEventDto> consentEvents = new ArrayList<>();
}
