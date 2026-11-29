package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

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
        uniqueConstraints = {
                @UniqueConstraint(name = SchemaUcConstantName.UC_TEACHER_CODE,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}),
                @UniqueConstraint(name = SchemaUcConstantName.UC_TEACHER_STAFF,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_STAFF})
        },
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

    @Column(name = SchemaColumnConstantName.C_STAFF)
    private String staff;

    /* ── Teaching subjects ────────────────────────────────────── */

    @Column(name = SchemaColumnConstantName.C_MAIN_SUBJECT, length = SchemaConstantSize.CODE)
    private String mainSubject;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = SchemaColumnConstantName.C_MAIN_SUBJECT,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TEACHER_REF_MAIN_SUBJECT)
    )
    private Subject mainSubjectRef;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = SchemaTableConstantName.T_TEACHER_SECONDARY_SUBJECTS,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_TEACHER,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TEACHER_SEC_SUBJECTS_REF_TEACHER)),
            inverseJoinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_SUBJECT,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TEACHER_SEC_SUBJECTS_REF_SUBJECT))
    )
    @Builder.Default
    private Set<Subject> secondarySubjects = new LinkedHashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = SchemaTableConstantName.T_TEACHER_TEACHING_LEVELS,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_TEACHER,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TEACHER_LEVELS_REF_TEACHER)),
            inverseJoinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_SCHOOL_LEVEL,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TEACHER_LEVELS_REF_SCHOOL_LEVEL))
    )
    @Builder.Default
    private Set<SchoolLevel> teachingLevels = new LinkedHashSet<>();

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = SchemaColumnConstantName.C_STAFF,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TEACHER_REF_STAFF)
    )
    private Staff staffRef;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = SchemaTableConstantName.T_TEACHER_INCIDENTS,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_TEACHER_ID,
                    referencedColumnName = SchemaColumnConstantName.C_ID,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TEACHER_INCIDENT_REF_TEACHER)),
            inverseJoinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_INCIDENT_ID,
                    referencedColumnName = SchemaColumnConstantName.C_ID,
                    unique = true,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TEACHER_INCIDENT_REF_INCIDENT))
    )
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Incident> incidents = new ArrayList<>();
}