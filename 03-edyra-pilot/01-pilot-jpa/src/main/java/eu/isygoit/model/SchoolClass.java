package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumClassStatus;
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

/**
 * A concrete class (group of students) for a given school level and school
 * year within a tenant.
 * <p>
 * Example: "6A" (Grade 6, section A) for the 2025-2026 school year.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(
        name = SchemaTableConstantName.T_SCHOOL_CLASS,
        uniqueConstraints = @UniqueConstraint(
                name = SchemaUcConstantName.UC_SCHOOL_CLASS_TENANT_NAME_YEAR,
                columnNames = {
                        SchemaColumnConstantName.C_TENANT,
                        SchemaColumnConstantName.C_NAME,
                        SchemaColumnConstantName.C_SCHOOL_YEAR
                }
        ),
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_SCHOOL_CLASS_TENANT,
                        columnList = SchemaColumnConstantName.C_TENANT),
                @Index(name = SchemaIndexConstantName.IDX_SCHOOL_CLASS_LEVEL,
                        columnList = SchemaColumnConstantName.C_LEVEL_ID),
                @Index(name = SchemaIndexConstantName.IDX_SCHOOL_CLASS_YEAR,
                        columnList = SchemaColumnConstantName.C_SCHOOL_YEAR)
        }
)
public class SchoolClass extends AuditableEntity<Long> implements ITenantAssignable {

    /* ==================================================================
     * Primary key / tenancy
     * ================================================================== */

    /** Surrogate identifier. Example: {@code 42L}. */
    @Id
    @SequenceGenerator(name = "school_class_seq",
            sequenceName = "school_class_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "school_class_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    /** Tenant owner. Immutable after creation. Example: {@code "greenwood-high"}. */
    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    /* ==================================================================
     * Identification
     * ================================================================== */

    /** Display name of the class. Example: {@code "6A"}, {@code "Seconde 1"}. */
    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 50)
    private String name;

    /** Section / track. Example: {@code "Générale"}, {@code "Technologique"}, {@code "Sportive"}. */
    @Column(name = SchemaColumnConstantName.C_SECTION, length = 50)
    private String section;

    /** Optional free-form description. */
    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION)
    private String description;

    /** Maximum capacity of the class. Example: {@code 30}. */
    @Column(name = SchemaColumnConstantName.C_MAX_STUDENTS)
    private Integer maxStudents;

    /* ==================================================================
     * Level — write side is a plain FK, read side is lazy navigation
     * ================================================================== */

    /**
     * Write-side of the {@code level} link: the foreign key id.
     * Example: the {@code SchoolLevel} row with id {@code 12L}.
     */
    @Column(name = SchemaColumnConstantName.C_LEVEL_ID)
    private Long levelId;

    /**
     * Read-only navigation to the full {@link SchoolLevel} entity, mapped to
     * the same column as {@link #levelId}.
     * <p>
     * Marked {@code insertable = false, updatable = false} so Hibernate does
     * not write the column twice — the write side is handled by
     * {@link #levelId}.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = SchemaColumnConstantName.C_LEVEL_ID,
            referencedColumnName = SchemaColumnConstantName.C_ID,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SCHOOL_CLASS_REF_LEVEL)
    )
    private SchoolLevel levelRef;

    /**
     * Read-only projection of the school-year link, mapped to the same FK
     * column as the write side. Enables JPQL/Criteria navigation (e.g.
     * {@code c.schoolYearRef.name}).
     * <p>
     * Marked {@code insertable = false, updatable = false} so Hibernate never
     * writes the column twice.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = SchemaColumnConstantName.C_SCHOOL_YEAR,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SCHOOL_CLASS_REF_YEAR)
    )
    private SchoolYear schoolYearRef;

    /* ==================================================================
     * Lifecycle status
     * ================================================================== */

    /** Class status. Example: {@code ACTIVE}, {@code ARCHIVED}. */
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS,
            length = IEnumClassStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumClassStatus.Types status;
}