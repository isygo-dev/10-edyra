package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimetableReplacementRequestCreateDto {

    private Long slotId;
    private LocalDate replacementDate;
    private String newTeacherCode;
    private String newRoomCode;
    private String reason;
}
