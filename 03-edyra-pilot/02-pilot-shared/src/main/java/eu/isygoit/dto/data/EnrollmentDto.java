package eu.isygoit.dto.data;

import eu.isygoit.enums.EnrollmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentDto {

    private Long id;
    private Long studentId;
    private String studentName;
    private String schoolYear;      // ex: "2025-2026"
    private LocalDate registrationDate;
    private EnrollmentStatus status;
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