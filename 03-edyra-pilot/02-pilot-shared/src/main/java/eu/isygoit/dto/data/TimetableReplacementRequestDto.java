package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableDto;
import lombok.EqualsAndHashCode;
import eu.isygoit.enums.IEnumTimetableReplacementStatus;
import lombok.AllArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    private String previousTeacher;
    private String newTeacher;
    private String previousRoom;
    private String newRoom;
    private String reason;
    private IEnumTimetableReplacementStatus.Types status;
    private String requestedBy;
    private LocalDateTime requestedAt;
    private String reviewedBy;
    private LocalDateTime reviewedAt;
    private String reviewComment;
}
