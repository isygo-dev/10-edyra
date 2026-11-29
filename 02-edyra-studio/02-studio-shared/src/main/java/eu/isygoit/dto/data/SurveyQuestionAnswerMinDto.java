package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SurveyQuestionAnswerMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private Long questionId;
    private String respondentProfile;
    private String respondentId;
    private String respondent;
    private LocalDateTime submittedAt;
}
