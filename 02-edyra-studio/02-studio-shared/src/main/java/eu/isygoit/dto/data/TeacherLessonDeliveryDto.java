package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumLessonDeliveryStatus;
import eu.isygoit.enums.IEnumObjectivesReached;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * What was actually taught in one lesson (diary entry). One entry per timetable slot and date. The slot, class and
 * subject belong to PILOT and are only referenced. {@code revision} counts the edits made after publication.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherLessonDeliveryDto {

    private Long id;
    private Long slotId;
    private LocalDate lessonDate;
    private String classCode;
    private String className;
    private String subjectCode;
    private String subjectName;
    private Long planId;
    private String planTitle;
    private String contentCovered;
    private IEnumObjectivesReached.Types objectivesReached;
    private String adaptations;
    private String resources;
    private String remarks;
    private IEnumLessonDeliveryStatus.Types status;
    private int revision;
    private LocalDateTime publishedAt;
    private LocalDateTime lastEditedAt;
    private String withdrawalReason;
    private Long version;
}
