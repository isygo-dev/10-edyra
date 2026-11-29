package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumHealthEventCategory;
import eu.isygoit.enums.IEnumHealthEventStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class StudentHealthEventMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private String studentCode;
    private LocalDateTime eventAt;
    private IEnumHealthEventCategory.Types category;
    private IEnumHealthEventStatus.Types status;
    private Boolean guardianNotified;
    private LocalDate followUpDate;
    private String handledBy;
}
