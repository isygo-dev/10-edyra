package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumSurveyStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SurveyMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private String title;
    private IEnumSurveyStatus.Types status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer totalResponses;
}