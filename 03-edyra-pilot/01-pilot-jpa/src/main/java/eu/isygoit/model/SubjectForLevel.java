package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

/**
 * Per-level data for a {@link Subject}: how many weekly hours are taught at a
 * given {@link SchoolLevel}, and the weight used in averages.
 *
 * <p>Example:
 * <ul>
 *   <li>Français @ CP → 10h/week, coefficient 5</li>
 *   <li>Français @ CM2 → 10h/week, coefficient 6 (exam year)</li>
 * </ul>
 * All classes of a level inherit the same plan.
 *
 * <p><b>FK ownership.</b> The {@code subject} column on this table is owned by
 * {@link Subject#getSubjectForLevels()} — a unidirectional
 * {@code @OneToMany @JoinColumn}. This entity therefore carries <b>no</b>
 * field for {@code subject} and <b>no</b> {@code Subject} navigation; JPA
 * writes the FK from the parent and reads it via the parent's collection.
 *
 * <p><b>Level side.</b> The child carries the write-side
 * {@code schoolLevel} code and a read-only {@link SchoolLevel} navigation,
 * following the same pattern as {@link SchoolClass#getSchoolLevel()} /
 * {@link SchoolClass#getSchoolLevelRef()}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(
        name = SchemaTableConstantName.T_SUBJECT_FOR_LEVEL,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_SUBJECT_FOR_LEVEL_SUBJECT_LEVEL,
                        columnNames = {
                                SchemaColumnConstantName.C_TENANT,
                                SchemaColumnConstantName.C_SUBJECT,
                                SchemaColumnConstantName.C_SCHOOL_LEVEL
                        }
                )
        },
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_SUBJECT_FOR_LEVEL_SUBJECT,
                        columnList = SchemaColumnConstantName.C_SUBJECT),
                @Index(name = SchemaIndexConstantName.IDX_SUBJECT_FOR_LEVEL_LEVEL,
                        columnList = SchemaColumnConstantName.C_SCHOOL_LEVEL)
        }
)
public class SubjectForLevel extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "subject_for_level_seq_generator",
            sequenceName = "subject_for_level_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "subject_for_level_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    /* ── School level side ─────────────────────────────────────────── */

    @Criteria
    @Column(name = SchemaColumnConstantName.C_SCHOOL_LEVEL,
            nullable = false, length = SchemaConstantSize.CODE)
    private String schoolLevel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = SchemaColumnConstantName.C_SCHOOL_LEVEL,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SUBJECT_FOR_LEVEL_REF_LEVEL)
    )
    private SchoolLevel schoolLevelRef;

    /* ── Per-level data ────────────────────────────────────────────── */

    @Column(name = SchemaColumnConstantName.C_WEEKLY_HOURS)
    private Integer weeklyHours;

    @Column(name = SchemaColumnConstantName.C_COEFFICIENT)
    private Integer coefficient;
}