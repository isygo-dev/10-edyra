package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableDto;
import eu.isygoit.enums.IEnumTimetableReplacementStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TimetableReplacementRequestDto extends AuditableDto {

    private Long id;
    private String timetableCode;
    private Long slotId;
    private LocalDate replacementDate;
    private String previousTeacher;
    private String newTeacher;
    private String previousRoom;
    private String newRoom;
    private String reason;
    private String coverWork;
    private IEnumTimetableReplacementStatus.Types status;
    private String requestedBy;
    private LocalDateTime requestedAt;
    private String reviewedBy;
    private LocalDateTime reviewedAt;
    private String reviewComment;
}
