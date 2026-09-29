package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String student;
    private String studentName;
    private String schoolYear;
    private LocalDate registrationDate;
    private IEnumEnrollmentStatus.Types status;
}
