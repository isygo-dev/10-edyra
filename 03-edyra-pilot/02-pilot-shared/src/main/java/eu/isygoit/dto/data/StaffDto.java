package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumContractType;
import eu.isygoit.enums.IEnumStaffRole;
import eu.isygoit.enums.IEnumStaffStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * Data Transfer Object representing a staff member (employee) in the institution.
 * Contains personal, professional, and contractual information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StaffDto {

    /**
     * Unique identifier of the staff member.
     */
    private Long id;

    /**
     * Unique employee code (e.g., "EMP-001").
     */
    private String code;

    /**
     * First name.
     */
    private String firstName;

    /**
     * Last name.
     */
    private String lastName;

    /**
     * Professional email address.
     */
    private String email;

    /**
     * Contact phone number.
     */
    private String phone;

    /**
     * Role within the institution (teacher, administrator, etc.).
     */
    private IEnumStaffRole.Types role;

    /**
     * Current employment status (active, on leave, etc.).
     */
    private IEnumStaffStatus.Types status;

    /**
     * Date when the employee was hired.
     */
    private LocalDate hireDate;

    /**
     * Department or service where the employee works (e.g., "Mathematics", "HR").
     */
    private String department;

    /**
     * List of qualifications or certifications (free text).
     */
    private String qualifications;

    /**
     * Type of employment contract.
     */
    private IEnumContractType.Types contractType;

    /**
     * Weekly workload in hours.
     */
    private Double workload;

    /**
     * Number of remaining paid leave days.
     */
    private Integer remainingLeaveDays;

    /**
     * List of training sessions attended or planned.
     */
    private List<String> trainings;

    /**
     * Additional free-text notes.
     */
    private String notes;
}