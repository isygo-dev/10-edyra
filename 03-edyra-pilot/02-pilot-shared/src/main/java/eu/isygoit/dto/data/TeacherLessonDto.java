package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * One lesson of a teacher's day, as read from the published timetable.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherLessonDto {

    /**
     * Timetable slot id: the stable reference for attendance, diary and plan.
     */
    private Long slotId;
    private String timetableCode;
    private String classCode;
    private String className;
    private String subjectCode;
    private String subjectName;
    private String roomCode;
    private String roomName;
    private LocalTime startTime;
    private LocalTime endTime;
    /**
     * {@code DEFAULT}, {@code A} or {@code B}.
     */
    private String weekPattern;
    /**
     * False when the slot belongs to week A or B but the timetable has no start date to tell which week it is: the
     * lesson is listed (nothing is hidden) and the screen should say it is unconfirmed.
     */
    private boolean weekPatternResolved;
    private boolean changed;
    private String previousTeacher;
    private String previousRoom;
    private LocalDateTime changedAt;
    private boolean coverLesson;
    private String coverForTeacher;
    private String coverWork;
}
