package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.experimental.SuperBuilder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentDto extends AuditableIdAssignableDto<Long> {

    private Long id;

    /**
     * Write-side of the {@code student} link — business code of the
     * {@code Student} (codifiable).
     */
    private String student;

    /**
     * Read-only, resolved display name of the student.
     */
    private String studentName;

    /**
     * Write-side of the school year link: the school year code
     * (e.g. {@code "SY2026"}). Set directly by the application when
     * creating / updating a class.
     */
    private String schoolYear;

    private LocalDate registrationDate;
    private IEnumEnrollmentStatus.Types status;
    private String notes;
    private List<PaymentDto> payments;  // Suivi des paiements

    // Champs spécifiques à l'inscription
    private String contactPhone;
    private String contactEmail;
    private String address;
    private String emergencyContact;
    private String medicalInfo;

    // Champs optionnels (selon les besoins)
    private String previousSchool;
    private String previousClass;
    private Boolean isRepeating;

    @Builder.Default
    private List<AssignmentDto> assignments = new ArrayList<>(); // Affectations successives
}