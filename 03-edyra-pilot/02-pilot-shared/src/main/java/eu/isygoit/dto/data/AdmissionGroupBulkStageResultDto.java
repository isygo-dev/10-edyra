package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Outcome of moving the open members of a group to a stage: how many moved, how many were already further, and the
 * names of those left behind because their gender or date of birth is missing (required from the application stage on).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionGroupBulkStageResultDto {

    private int moved;
    private int alreadyBeyond;
    @Builder.Default
    private List<String> missingIdentity = new ArrayList<>();
}
