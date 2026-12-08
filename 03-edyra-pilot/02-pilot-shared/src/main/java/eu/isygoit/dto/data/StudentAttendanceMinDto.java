package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumAttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class StudentAttendanceMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private String studentCode;
    private String classCode;
    private Long slotId;
    private LocalDate attendanceDate;
    private IEnumAttendanceStatus.Types status;
    private LocalTime arrivalTime;
    private String recordedBy;
}
