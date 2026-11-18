package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumAdmissionStage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The full file of a group of prospects: the group, its members, its activities (most recent first), the open
 * members per stage and how many members have not given their data-processing consent yet.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionProspectGroupDetailDto {

    private AdmissionProspectGroupDto group;
    @Builder.Default
    private List<AdmissionProspectMinDto> members = new ArrayList<>();
    @Builder.Default
    private List<AdmissionProspectActivityDto> activities = new ArrayList<>();
    @Builder.Default
    private Map<IEnumAdmissionStage.Types, Long> openMembersByStage = new EnumMap<>(IEnumAdmissionStage.Types.class);
    private long membersWithoutConsent;
}
