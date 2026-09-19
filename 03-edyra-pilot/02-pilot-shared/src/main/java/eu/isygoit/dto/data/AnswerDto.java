package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.experimental.SuperBuilder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AnswerDto extends AuditableIdAssignableDto<Long> {
    private Long questionId;
    private String respondentProfile;
    private String respondentId;
    private String value;
    private LocalDateTime submittedAt;
}