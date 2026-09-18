package eu.isygoit.dto.data;

import eu.isygoit.enums.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.List;

/**
 * Staff full representation — identity, professional assignment, contract,
 * teaching profile, and branding.
 * <p>
 * Mirrors {@link eu.isygoit.model.Staff}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class StaffDto extends StaffMinDto {

    /* ---- Identity ---- */

    /**
     * Honorific. Example: {@code "M."}, {@code "Mme"}, {@code "Dr"}, {@code "Pr"}.
     */
    private String title;

    /**
     * Gender identity. Example: {@code FEMALE}, {@code MALE}.
     */
    private IEnumGender.Types gender;

    /**
     * Date of birth. Example: {@code 1985-04-12}.
     */
    private LocalDate birthDate;

    /** National ID / SSN / NIN. Example: {@code "08912345"}. */
    private String nationalId;

    /** Street address. Example: {@code "14 rue des Oliviers"}. */
    private String address;

    /** City. Example: {@code "Tunis"}. */
    private String city;

    /** Postal / ZIP code. Example: {@code "1002"}. */
    private String postalCode;

    /** Country. Example: {@code "Tunisia"}. */
    private String country;

    /**
     * Emergency contact full name. Example: {@code "Karim Ben Salah (spouse)"}.
     */
    private String emergencyContactName;

    /**
     * Emergency contact phone. Example: {@code "+216 98 765 432"}.
     */
    private String emergencyContactPhone;

    /* ---- Professional assignment ---- */

    /** Functional role. Example: {@code TEACHER}, {@code PRINCIPAL}. */
    private IEnumStaffRole.Types role;

    /** Employment status. Example: {@code ACTIVE}, {@code ON_LEAVE}. */
    private IEnumStaffStatus.Types status;

    /**
     * Broad staff category. Example: {@code "TEACHING"}, {@code "ADMINISTRATIVE"}.
     */
    private String staffCategory;

    /** Precise job title. Example: {@code "Mathematics Teacher"}. */
    private String jobTitle;

    /**
     * Administrative grade. Example: {@code "A1"}, {@code "Senior Lecturer"}.
     */
    private String grade;

    /**
     * Department / service. Example: {@code "Science Department"}.
     */
    private String service;

    /**
     * Physical site / campus. Example: {@code "Main Campus"}.
     */
    private String site;

    /**
     * Identifier of the hierarchical manager. Example: {@code 42L}.
     */
    private Long managerId;

    /**
     * Legacy department name. Example: {@code "Science"}.
     */
    private String department;

    /* ---- Employment / contract ---- */

    /**
     * Date the staff member first joined. Example: {@code 2018-09-01}.
     */
    private LocalDate hireDate;

    /**
     * Start date of the current contract. Example: {@code 2024-09-01}.
     */
    private LocalDate contractStartDate;

    /**
     * End date of the current contract. Example: {@code 2025-08-31}.
     */
    private LocalDate contractEndDate;

    /** End date of the probation period. Example: {@code 2024-12-01}. */
    private LocalDate probationEndDate;

    /**
     * Contract legal nature. Example: {@code PERMANENT}, {@code FIXED_TERM}.
     */
    private IEnumContractType.Types contractType;

    /** Workload category. Example: {@code FULL_TIME}, {@code HALF_TIME}. */
    private IEnumWorkload.Types workload;

    /**
     * Contractual weekly hours. Example: {@code 18.0}.
     */
    private Double weeklyHours;

    /**
     * Full-Time Equivalent ratio. Example: {@code 1.0}, {@code 0.5}.
     */
    private Double fte;

    /** Human-readable work schedule. Example: {@code "Mon-Fri 08:00-16:00"}. */
    private String workSchedule;

    /**
     * Remaining paid leave days. Example: {@code 12}.
     */
    private Integer remainingLeaveDays;

    /* ==================================================================
     * Teaching / academic profile — main subject (write + read)
     * ================================================================== */

    /**
     * Write-side of the {@code mainSubject} link — business code of the
     * {@link eu.isygoit.model.Subject} (codifiable).
     * <p>
     * Example: {@code "MATH-G10"}.
     */
    private String mainSubject;

    /**
     * Read-only navigation to the full {@link SubjectDto}, mapped to the same
     * column as {@link #mainSubject}. Ignored on the DTO → entity direction
     * (Hibernate manages the column through the write side).
     */
    private SubjectDto mainSubjectRef;

    /**
     * Additional subjects the staff member is qualified to teach
     * (many-to-many — unchanged).
     */
    private List<SubjectDto> secondarySubjects;

    /**
     * School levels assigned to the staff member (many-to-many — unchanged).
     */
    private List<SchoolLevelDto> teachingLevels;

    /**
     * Spoken languages. Example: {@code [FR, EN, AR]}.
     */
    private List<IEnumLanguage.Types> languages;

    /**
     * Professional certifications. Example: {@code ["Cambridge CELTA"]}.
     */
    private List<String> certifications;

    /** Relevant skills. Example: {@code ["Curriculum design", "Python"]}. */
    private List<String> skills;

    /** Free-form qualifications text. */
    private String qualifications;

    /** Continuous professional development entries. */
    private List<String> trainings;

    /** Free-form internal notes. */
    private String notes;
}