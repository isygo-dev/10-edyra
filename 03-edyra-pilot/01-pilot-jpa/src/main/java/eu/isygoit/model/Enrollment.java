package eu.isygoit.model;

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
                        SchemaColumnConstantName.C_STUDENT_ID,
                        SchemaColumnConstantName.C_SCHOOL_YEAR_ID}),
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_ENROLLMENT_TENANT, columnList = SchemaColumnConstantName.C_TENANT),
                @Index(name = SchemaIndexConstantName.IDX_ENROLLMENT_STUDENT, columnList = SchemaColumnConstantName.C_STUDENT_ID),
                @Index(name = SchemaIndexConstantName.IDX_ENROLLMENT_YEAR, columnList = SchemaColumnConstantName.C_SCHOOL_YEAR_ID)
        })
public class Enrollment extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "enrollment_seq", sequenceName = "enrollment_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "enrollment_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_STUDENT_ID,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ENROLLMENT_REF_STUDENT))
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SCHOOL_YEAR_ID, referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ENROLLMENT_REF_YEAR))
    private SchoolYear schoolYear;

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
    @ColumnDefault("false")
    @Column(name = SchemaColumnConstantName.C_IS_REPEATING, nullable = false)
    private Boolean isRepeating = false;

    @OneToMany(mappedBy = "enrollment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Payment> payments = new ArrayList<>();

    @OneToMany(mappedBy = "enrollment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Assignment> assignments = new ArrayList<>();
}