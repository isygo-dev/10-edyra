package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableDto;
import eu.isygoit.enums.IEnumFollowUpPolicyState;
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
public class AttendanceFollowUpPolicyDto extends AuditableDto {

    private Long id;
    private Integer revision;
    private Integer windowDays;
    private Integer absenceThreshold;
    private Integer lateThreshold;
    private Integer absenceEscalationThreshold;
    private Integer lateEscalationThreshold;
    private IEnumFollowUpPolicyState.Types state;
    private String submittedBy;
    private LocalDateTime submittedAt;
    private String approvedBy;
    private LocalDateTime approvedAt;
}
