package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumSubjectCategory;
import eu.isygoit.enums.IEnumSubjectStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.util.ArrayList;
import java.util.List;

/**
 * A subject taught in the school — the <b>catalogue</b> entry
 * (e.g. Mathematics, History).
 *
 * <p>The hours/coefficient that apply at each {@link SchoolLevel} live on
 * {@link SubjectForLevel}. A class inherits the subject mix through its own
 * {@code schoolLevel} — every class of the same level follows the same plan.
 *
 * <p>The {@link #subjectForLevels} collection is the <b>owning side</b> of the
 * unidirectional relationship: the FK column {@code subject} on
 * {@code subject_for_level} is written by JPA from
 * {@code referencedColumnName = "code"} on this side.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_SUBJECT,
        uniqueConstraints = {
                @UniqueConstraint(name = SchemaUcConstantName.UC_SUBJECT_TENANT_CODE,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}),
                @UniqueConstraint(name = SchemaUcConstantName.UC_SUBJECT_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        })
public class Subject extends AuditableEntity<Long>
        implements ITenantAssignable, ICodeAssignable,
        IStatusAssignable<IEnumSubjectStatus.Types> {

    @Id
    @SequenceGenerator(name = "subject_seq_generator", sequenceName = "subject_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "subject_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 100)
    private String name;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE,
            length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION,
            length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CATEGORY,
            length = IEnumSubjectCategory.STR_ENUM_SIZE)
    private IEnumSubjectCategory.Types category;

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS,
            length = IEnumSubjectStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumSubjectStatus.Types status;

    /* ── Per-level plan (owning side) ──────────────────────────────── */

    /**
     * Hours and weight for each {@link SchoolLevel} at which this subject is
     * taught.
     *
     * <p><b>Owning side</b> of a unidirectional {@code @OneToMany}. The
     * FK column {@code subject_for_level.subject} is written by JPA from
     * {@code this.code} (via {@code referencedColumnName = "code"}). The
     * child has no field for that column — JPA reads it back through this
     * collection.
     *
     * <p>{@code cascade = ALL} makes save/update/delete of the parent
     * cascade to the children; {@code orphanRemoval = true} makes a child
     * removed from the list get deleted on the parent's next save.
     */
    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(
            name = SchemaColumnConstantName.C_SUBJECT,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SUBJECT_FOR_LEVEL_REF_SUBJECT)
    )
    private List<SubjectForLevel> subjectForLevels = new ArrayList<>();
}