package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import eu.isygoit.annotation.Criteria;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Teacher general information.
 * <p>
 * Server-side filterable fields (see {@code @Criteria}) are limited to the
 * 5 most useful: {@code code}, {@code lastName}, {@code email},
 * {@code status}, {@code specialization}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_TEACHER,
        uniqueConstraints = @UniqueConstraint(name = SchemaUcConstantName.UC_TEACHER_CODE,
                columnNames = SchemaColumnConstantName.C_CODE),
        indexes = @Index(name = SchemaIndexConstantName.IDX_TEACHER_TENANT,
                columnList = SchemaColumnConstantName.C_TENANT))
public class Teacher extends AuditableEntity<Long>
        implements ITenantAssignable, ICodeAssignable,
        IStatusAssignable<IEnumTeacherStatus.Types> {

    @Id
    @SequenceGenerator(name = "teacher_seq_generator", sequenceName = "teacher_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "teacher_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    //@Convert(converter = LowerCaseConverter.class)
    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE,
            length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_FIRST_NAME, nullable = false, length = 50)
    private String firstName;

    /* ── Criteria #2 : roster lookup ─────────────────────────── */

    @Criteria
    @Column(name = SchemaColumnConstantName.C_LAST_NAME, nullable = false, length = 50)
    private String lastName;

    /* ── Criteria #3 : primary contact ───────────────────────── */

    @Criteria
    @Column(name = SchemaColumnConstantName.C_EMAIL, length = 100)
    private String email;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_PHONE, length = 20)
    private String phone;

    /* ── Criteria #5 : teaching subject area ─────────────────── */

    @Criteria
    @Column(name = SchemaColumnConstantName.C_SPECIALIZATION, length = 100)
    private String specialization;

    @ElementCollection
    @CollectionTable(name = SchemaTableConstantName.T_TEACHER_QUALIFICATIONS,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_TEACHER))
    @Column(name = SchemaColumnConstantName.C_QUALIFICATION, length = 100)
    private List<String> qualifications;

    /* ── Criteria #4 : lifecycle (enum) ──────────────────────── */

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS,
            length = IEnumTeacherStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumTeacherStatus.Types status;

    @Column(name = SchemaColumnConstantName.C_HIRE_DATE)
    private LocalDateTime hireDate;

    @Column(name = SchemaColumnConstantName.C_STAFF)
    private String staff;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = SchemaColumnConstantName.C_STAFF,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TEACHER_REF_STAFF)
    )
    private Staff staffRef;
}