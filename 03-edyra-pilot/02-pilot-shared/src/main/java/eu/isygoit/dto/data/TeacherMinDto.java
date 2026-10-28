package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumTeacherStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private IEnumTeacherStatus.Types status;

    private StaffDto staffRef;
}