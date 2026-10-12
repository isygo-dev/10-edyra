package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumClassStatus;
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

/**
 * A concrete class (group of students) for a given school level and school
 * year within a tenant.
 * <p>
 * Example: "6A" (Grade 6, section A) for the 2025-2026 school year.
 * <p>
 * Server-side filterable fields (see {@code @Criteria}) are limited to the
 * 5 most useful for school administration: {@code code}, {@code name},
 * {@code schoolLevel}, {@code schoolYear}, {@code status}.
 * Free-text search over the remaining fields is handled client-side by
 * {@code SchoolClassView.matchesSearch(...)}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(
        name = SchemaTableConstantName.T_SCHOOL_CLASS,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_SCHOOL_CLASS_TENANT_NAME_YEAR,
                        columnNames = {
                                SchemaColumnConstantName.C_TENANT,
                                SchemaColumnConstantName.C_NAME,
                                SchemaColumnConstantName.C_SCHOOL_YEAR
                        }
                ),
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_SCHOOL_CLASS_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        },
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_SCHOOL_CLASS_TENANT,
                        columnList = SchemaColumnConstantName.C_TENANT),
                @Index(name = SchemaIndexConstantName.IDX_SCHOOL_CLASS_LEVEL,
                        columnList = SchemaColumnConstantName.C_SCHOOL_LEVEL),
                @Index(name = SchemaIndexConstantName.IDX_SCHOOL_CLASS_YEAR,
                        columnList = SchemaColumnConstantName.C_SCHOOL_YEAR)
        }
)
public class SchoolClass extends AuditableEntity<Long>
        implements ITenantAssignable,
        ICodeAssignable,
        IStatusAssignable<IEnumClassStatus.Types> {

    /* ==================================================================
     * Primary key / tenancy
     * ================================================================== */

    @Id
    @SequenceGenerator(name = "school_class_seq_generator",
            sequenceName = "school_class_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "school_class_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    /* ── Criteria #1 : unique identifier ─────────────────────── */

    //@Convert(converter = LowerCaseConverter.class)
    @Column(name = SchemaColumnConstantName.C_CODE,
            length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    /* ==================================================================
     * Identification
     * ================================================================== */

    @Criteria
    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 50)
    private String name;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_SECTION, length = 50)
    private String section;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION,
            length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Column(name = SchemaColumnConstantName.C_MAX_STUDENTS)
    private Integer maxStudents;

    /* ==================================================================
     * Level — write side holds the SchoolLevel business code
     * ================================================================== */

    @Column(name = SchemaColumnConstantName.C_SCHOOL_LEVEL, length = SchemaConstantSize.CODE)
    private String schoolLevel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = SchemaColumnConstantName.C_SCHOOL_LEVEL,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SCHOOL_CLASS_REF_LEVEL)
    )
    private SchoolLevel schoolLevelRef;

    /* ==================================================================
     * School year — write side holds the SchoolYear business code
     * ================================================================== */

    @Column(name = SchemaColumnConstantName.C_SCHOOL_YEAR,
            length = SchemaConstantSize.CODE, nullable = false)
    private String schoolYear;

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

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS,
            length = IEnumClassStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumClassStatus.Types status;
}