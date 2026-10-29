package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.enums.IEnumSectionStatus;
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
 * A section within a school (e.g. "A", "B", "C") used to split the students of
 * a given level/year into manageable groups.
 * <p>
 * Example: for grade 6 in 2025-2026, "6A" and "6B" are two
 * {@link SchoolClass} rows that reference two distinct
 * {@code SchoolSection} rows through their business {@code code}.
 * <p>
 * Referenced by {@link SchoolClass#getSectionRef()} via the business code;
 * the write side on {@link SchoolClass} still stores the code as a
 * {@code String}, exactly like {@code schoolLevel} and {@code schoolYear}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(
        name = SchemaTableConstantName.T_SCHOOL_SECTION,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_SCHOOL_SECTION_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE
                ),
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_SCHOOL_SECTION_TENANT_NAME,
                        columnNames = {
                                SchemaColumnConstantName.C_TENANT,
                                SchemaColumnConstantName.C_NAME
                        }
                )
        },
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_SCHOOL_SECTION_TENANT,
                        columnList = SchemaColumnConstantName.C_TENANT)
        }
)
public class SchoolSection extends AuditableEntity<Long>
        implements ITenantAssignable,
        ICodeAssignable,
        IStatusAssignable<IEnumSectionStatus.Types> {

    /* ==================================================================
     * Primary key / tenancy
     * ================================================================== */

    @Id
    @SequenceGenerator(name = "school_section_seq_generator",
            sequenceName = "school_section_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "school_section_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    /* ==================================================================
     * Business identifier — this is what SchoolClass.section stores
     * ================================================================== */

    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE,
            length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 50)
    private String name;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION,
            length = SchemaConstantSize.DESCRIPTION)
    private String description;

    /* ==================================================================
     * Lifecycle status — same "active / inactive" semantics as a class.
     * If a dedicated IEnumSectionStatus is introduced later, swap here.
     * ================================================================== */

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS,
            length = IEnumSectionStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumSectionStatus.Types status;
}