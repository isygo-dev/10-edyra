package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumAdmissionStage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionProspectStageHistoryDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String tenant;

    private Long prospectId;

    private IEnumAdmissionStage.Types fromStage;
    private IEnumAdmissionStage.Types toStage;

    private LocalDateTime changedAt;
    private String changedBy;
    private String reason;
}