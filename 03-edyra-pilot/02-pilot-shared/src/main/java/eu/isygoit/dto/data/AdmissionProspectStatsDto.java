package eu.isygoit.dto.data;

import com.fasterxml.jackson.annotation.JsonProperty;
import eu.isygoit.enums.IEnumAdmissionStage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.EnumMap;
import java.util.Map;

/**
 * Counters of the admission pipeline of the tenant: prospects per status, open prospects per stage and
 * overdue follow-ups.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionProspectStatsDto {

    private long open;
    private long converted;
    private long lost;
    /**
     * Open prospects whose next follow-up date is already past.
     */
    private long overdueFollowUps;
    /**
     * Open prospects per stage; every stage is present, possibly with zero.
     */
    @Builder.Default
    private Map<IEnumAdmissionStage.Types, Long> openByStage = new EnumMap<>(IEnumAdmissionStage.Types.class);

    /**
     * Derived, never taken from a response.
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public long getTotal() {
        return open + converted + lost;
    }
}
