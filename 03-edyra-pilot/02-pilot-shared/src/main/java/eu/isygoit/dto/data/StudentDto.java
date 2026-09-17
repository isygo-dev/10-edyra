package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumLanguage;
import eu.isygoit.enums.IEnumStudentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.List;

/**
 * Student full representation — identity, parents, academic record, learning
 * profile, and medical info.
 * <p>
 * Mirrors {@link eu.isygoit.model.Student}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class StudentDto extends StudentMinDto {

    /* ---- Identity ---- */

    /**
     * Honorific. Example: {@code "M."}, {@code "Mme"}, {@code "Mlle"}.
     */
    private String title;

    /**
     * Gender identity. Example: {@code FEMALE}, {@code MALE}.
     */
    private IEnumGender.Types gender;

    /**
     * Date of birth. Example: {@code 2012-05-14}.
     */
    private LocalDate birthDate;

    /**
     * Place of birth. Example: {@code "Sfax, Tunisia"}.
     */
    private String birthPlace;

    /**
     * National ID / SSN / NIN. Example: {@code "TN-87654321"}.
     */
    private String nationalId;

    /**
     * Nationality. Example: {@code "Tunisia"}.
     */
    private String nationality;

    /**
     * Street address. Example: {@code "22 avenue Habib Bourguiba"}.
     */
    private String address;

    /**
     * City. Example: {@code "Tunis"}.
     */
    private String city;

    /**
     * Postal / ZIP code. Example: {@code "1001"}.
     */
    private String postalCode;

    /**
     * Country. Example: {@code "Tunisia"}.
     */
    private String country;

    /* ---- Parents (family units) ---- */

    /**
     * Family unit(s) attached to this student, with father / mother references
     * and per-concern selection enums.
     */
    private List<StudentParentLinkDto> parents;

    /* ---- Academic record ---- */

    /**
     * Broad student category. Example: {@code "REGULAR"}, {@code "TRANSFER"}.
     */
    private String studentCategory;

    /**
     * Date of first enrollment. Example: {@code 2024-09-02}.
     */
    private LocalDate enrollmentDate;

    /**
     * Internal admission number. Example: {@code "ADM-2024-7890"}.
     */
    private String admissionNumber;

    /**
     * Registration number delivered to the student. Example: {@code "REG-2024-451"}.
     */
    private String registrationNumber;

    /**
     * Previous school attended. Example: {@code "Lycée Carnot, Tunis"}.
     */
    private String previousSchool;

    /**
     * Previous class completed. Example: {@code "Grade 8"}.
     */
    private String previousClass;

    /**
     * School levels the student is (or has been) associated with.
     */
    private List<SchoolLevelDto> levels;

    /**
     * School classes the student is (or has been) associated with.
     */
    private List<SchoolClassDto> classes;

    /**
     * Lifecycle status. Example: {@code ACTIVE}, {@code GRADUATED}, {@code TRANSFERRED}.
     */
    private IEnumStudentStatus.Types status;

    /* ---- Learning profile ---- */

    /**
     * Spoken languages. Example: {@code [FR, EN, AR]}.
     */
    private List<IEnumLanguage.Types> languages;

    /**
     * Whether the student has declared special educational needs.
     */
    private Boolean hasSpecialNeeds;

    /**
     * Free-form SEN description and accommodations.
     */
    private String specialNeedsDescription;

    /**
     * Whether the student holds a scholarship / financial aid.
     */
    private Boolean hasScholarship;

    /**
     * Scholarship programme reference. Example: {@code "National Merit Scholarship – 2024"}.
     */
    private String scholarshipReference;

    /* ---- Medical ---- */

    /**
     * Blood type. Example: {@code "A+"}, {@code "O-"}.
     */
    private String bloodType;

    /** Known allergies. Example: {@code "Peanuts, penicillin"}. */
    private String allergies;

    /** Free-form medical notes. */
    private String medicalNotes;

    /* ---- General notes ---- */

    /** Free-form internal notes. */
    private String notes;
}