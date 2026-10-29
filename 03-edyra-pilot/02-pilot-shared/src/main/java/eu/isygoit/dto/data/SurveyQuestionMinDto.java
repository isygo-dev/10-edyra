package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumQuestionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SurveyQuestionMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String survey;
    private String text;
    private IEnumQuestionType.Types type;
    private boolean required;
}
