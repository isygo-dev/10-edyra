package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_ENROLLMENT,
        uniqueConstraints = @UniqueConstraint(name = SchemaUcConstantName.UC_ENROLLMENT_TENANT_STUDENT_YEAR,
                columnNames = {SchemaColumnConstantName.C_TENANT,
                        SchemaColumnConstantName.C_STUDENT,
                        SchemaColumnConstantName.C_SCHOOL_YEAR}),
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_ENROLLMENT_TENANT, columnList = SchemaColumnConstantName.C_TENANT),
                @Index(name = SchemaIndexConstantName.IDX_ENROLLMENT_STUDENT, columnList = SchemaColumnConstantName.C_STUDENT),
                @Index(name = SchemaIndexConstantName.IDX_ENROLLMENT_YEAR, columnList = SchemaColumnConstantName.C_SCHOOL_YEAR)
        })
public class Enrollment extends AuditableEntity<Long> implements ITenantAssignable ,
        IStatusAssignable<IEnumEnrollmentStatus.Types> {

    @Id
    @SequenceGenerator(name = "enrollment_seq_generator", sequenceName = "enrollment_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "enrollment_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    // ------------------------------------------------------------------
    // Student link — write side holds the Student business code
    // ------------------------------------------------------------------

    /**
     * Write-side of the {@code student} link: the business code of the
     * {@link Student}. {@code Student} implements {@code ICodeAssignable}, so
     * the FK targets its {@code C_CODE} column.
     * <p>
     * Example: {@code "STD-2024-02451"}.
     */
    @Column(name = SchemaColumnConstantName.C_STUDENT, length = SchemaConstantSize.CODE)
    private String student;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_STUDENT,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ENROLLMENT_REF_STUDENT))
    private Student studentRef;

    // ------------------------------------------------------------------
    // School-year link — code is the write side, @ManyToOne is read-only
    // ------------------------------------------------------------------

    /**
     * Write-side of the school year link: the school year code
     * (e.g. {@code "SY2026"}). Set directly by the application when
     * creating / updating an enrollment.
     */
    @Column(name = SchemaColumnConstantName.C_SCHOOL_YEAR, nullable = false, length = 20)
    private String schoolYear;

    /**
     * Read-only navigation to the full {@link SchoolYear} entity, mapped to
     * the same FK column as {@link #schoolYear}.
     * <p>
     * Marked {@code insertable = false, updatable = false} so Hibernate does
     * not write the column twice — the write side is handled by
     * {@link #schoolYear}.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SCHOOL_YEAR,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ENROLLMENT_REF_YEAR))
    private SchoolYear schoolYearRef;

    // ------------------------------------------------------------------
    // Enrollment details
    // ------------------------------------------------------------------

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_REGISTRATION_DATE)
    private LocalDate registrationDate;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumEnrollmentStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumEnrollmentStatus.Types status;

    @Lob
    @Column(name = SchemaColumnConstantName.C_NOTES)
    private String notes;

    @Column(name = SchemaColumnConstantName.C_CONTACT_PHONE, length = 20)
    private String contactPhone;

    @Column(name = SchemaColumnConstantName.C_CONTACT_EMAIL, length = 100)
    private String contactEmail;

    @Column(name = SchemaColumnConstantName.C_ADDRESS, length = 255)
    private String address;

    @Column(name = SchemaColumnConstantName.C_EMERGENCY_CONTACT, length = 255)
    private String emergencyContact;

    @Lob
    @Column(name = SchemaColumnConstantName.C_MEDICAL_INFO)
    private String medicalInfo;

    @Column(name = SchemaColumnConstantName.C_PREVIOUS_SCHOOL, length = 255)
    private String previousSchool;

    @Column(name = SchemaColumnConstantName.C_PREVIOUS_CLASS, length = 50)
    private String previousClass;

    @Builder.Default
    @ColumnDefault("'false'")
    @Column(name = SchemaColumnConstantName.C_IS_REPEATING, nullable = false)
    private Boolean isRepeating = false;

    // ------------------------------------------------------------------
    // Collections (unidirectionnelles)
    // ------------------------------------------------------------------

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = SchemaColumnConstantName.C_ENROLLMENT,
            referencedColumnName = SchemaColumnConstantName.C_ID,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_PAYMENT_REF_ENROLLMENT))
    private List<Payment> payments = new ArrayList<>();

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = SchemaColumnConstantName.C_ENROLLMENT,
            referencedColumnName = SchemaColumnConstantName.C_ID,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ASSIGNMENT_REF_ENROLLMENT))
    private List<Assignment> assignments = new ArrayList<>();
}