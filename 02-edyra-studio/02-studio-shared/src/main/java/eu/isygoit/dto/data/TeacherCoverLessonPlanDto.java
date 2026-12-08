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
public class TeacherCoverLessonPlanDto {

    private Long slotId;
    private LocalDate date;
    private String title;
    private String content;
    private boolean sharedWithCover;
    private boolean available;
}
