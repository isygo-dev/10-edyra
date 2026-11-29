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
    private String tenant;

    /**
     * Server-assigned code of the enrollment (REG-year-sequence). Generated when the enrollment is created; a
     * value sent by a client is ignored.
     */
    private String code;
    private String student;
    private String studentName;
    /**
     * Id of the student (read-only, filled by the server), e.g. to load the student photo.
     */
    private Long studentId;
    private String schoolYear;
    /**
     * Code of the class the student is currently assigned to; {@code null} when none (list projection only).
     */
    private String schoolClass;
    /**
     * Name of that class (list projection only).
     */
    private String schoolClassName;
    /**
     * Name of the school level of that class (list projection only).
     */
    private String schoolLevelName;
    private LocalDate registrationDate;
    private IEnumEnrollmentStatus.Types status;

    /**
     * The registration number is the enrollment's own code: one source of truth, exposed under the name the
     * business uses. Read-only: it is never taken from a request.
     */
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    public String getRegistrationNumber() {
        return code;
    }
}
