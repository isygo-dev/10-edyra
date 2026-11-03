package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimetableReplacementCandidateDto {

    private String teacherCode;
    private String teacherName;
    private String roomCode;
    private String roomName;
}
