package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumFollowUpPolicyState;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceFollowUpPolicyDto {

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
