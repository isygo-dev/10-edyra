package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumTeacherLinkStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Who the signed-in user is in the school's records.
 * <p>
 * Summary only: identity and teaching profile. Classes, subjects and timetable slots are served by their own
 * contracts. Always answered with HTTP 200; {@link #status} tells whether the link could be made, so that a
 * business outcome ("not linked") is never confused with a transport failure.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherContextDto {

    /**
     * Outcome of the resolution. All other fields are only filled when {@code LINKED} or {@code INACTIVE}.
     */
    private IEnumTeacherLinkStatus.Types status;

    /**
     * Teacher business code. Example: {@code "TCH000012"}.
     */
    private String teacherCode;

    /**
     * Staff business code of the same person. Example: {@code "STF000034"}.
     */
    private String staffCode;

    /**
     * Staff record ID, used to retrieve the teacher's photo.
     */
    private Long staffId;

    private String title;
    private String firstName;
    private String lastName;
    private String email;

    /**
     * Main subject code.
     */
    private String mainSubject;

    /**
     * Main subject display name.
     */
    private String mainSubjectName;

    /**
     * Secondary subject display names.
     */
    private List<String> secondarySubjectNames;

    /**
     * School level codes the teacher is able to teach.
     */
    private List<String> teachingLevels;
}
