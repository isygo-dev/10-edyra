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
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private IEnumTeacherStatus.Types status;

    public String getFullName() {
        return firstName + " " + lastName;
    }

    private StaffDto staffRef;
}