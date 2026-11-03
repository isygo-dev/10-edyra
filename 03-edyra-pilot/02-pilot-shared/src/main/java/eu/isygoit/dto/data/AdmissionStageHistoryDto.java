package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumAdmissionStage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionStageHistoryDto {
    private IEnumAdmissionStage fromStage;
    private IEnumAdmissionStage toStage;
    private LocalDateTime changedAt;
    private String changedBy;
}
