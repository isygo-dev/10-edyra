package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumEnrollmentStatus;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * An enrollment record linking a student to a school year.
 * <p>
 * Server-side filterable fields (see {@code @Criteria}) are limited to the
 * 5 most useful for school administration: {@code student},
 * {@code schoolYear}, {@code status}, {@code registrationDate},
 * {@code isRepeating}.
 * Free-text search over the remaining fields is handled client-side by
 * {@code EnrollmentView.matchesSearch(...)}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_ENROLLMENT,
        uniqueConstraints = {
                @UniqueConstraint(name = SchemaUcConstantName.UC_ENROLLMENT_TENANT_STUDENT_YEAR,
                        columnNames = {SchemaColumnConstantName.C_TENANT,
                                SchemaColumnConstantName.C_STUDENT,
                                SchemaColumnConstantName.C_SCHOOL_YEAR}),
                // the registration number is unique on its own, like the student code
                @UniqueConstraint(name = SchemaUcConstantName.UC_ENROLLMENT_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        },
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_ENROLLMENT_TENANT,
                        columnList = SchemaColumnConstantName.C_TENANT),
                @Index(name = SchemaIndexConstantName.IDX_ENROLLMENT_STUDENT,
                        columnList = SchemaColumnConstantName.C_STUDENT),
                @Index(name = SchemaIndexConstantName.IDX_ENROLLMENT_YEAR,
                        columnList = SchemaColumnConstantName.C_SCHOOL_YEAR)
        })
public class Enrollment extends AuditableEntity<Long>
        implements ITenantAssignable, ICodeAssignable,
        IStatusAssignable<IEnumEnrollmentStatus.Types> {

    @Id
    @SequenceGenerator(name = "enrollment_seq_generator", sequenceName = "enrollment_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "enrollment_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    /**
     * Server-assigned code of the enrollment, exposed to clients as its registration number. Generated when the
     * enrollment is created (REG-year-sequence) and never changed afterwards. Nullable only so that rows created
     * before the code existed can be backfilled.
     */
    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE, length = SchemaConstantSize.CODE, updatable = false)
    private String code;

    @Column(name = SchemaColumnConstantName.C_STUDENT, length = SchemaConstantSize.CODE)
    private String student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_STUDENT,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ENROLLMENT_REF_STUDENT))
    private Student studentRef;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_SCHOOL_YEAR, nullable = false, length = 20)
    private String schoolYear;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SCHOOL_YEAR,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ENROLLMENT_REF_YEAR))
    private SchoolYear schoolYearRef;

    @Criteria
    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_REGISTRATION_DATE)
    private LocalDate registrationDate;

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS,
            length = IEnumEnrollmentStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumEnrollmentStatus.Types status;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = SchemaColumnConstantName.C_NOTES)
    private String notes;

    @Criteria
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

    @Criteria
    @Builder.Default
    @ColumnDefault("'false'")
    @Column(name = SchemaColumnConstantName.C_IS_REPEATING, nullable = false)
    private Boolean isRepeating = false;

    /* ------------------------------------------------------------------
     * Collections
     * ------------------------------------------------------------------ */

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