package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_SCHOOL_CLASS,
        uniqueConstraints = @UniqueConstraint(name = SchemaUcConstantName.UC_SCHOOL_CLASS_TENANT_NAME_YEAR,
                columnNames = {SchemaColumnConstantName.C_TENANT,
                        SchemaColumnConstantName.C_NAME,
                        SchemaColumnConstantName.C_SCHOOL_YEAR}),
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_SCHOOL_CLASS_TENANT, columnList = SchemaColumnConstantName.C_TENANT),
                @Index(name = SchemaIndexConstantName.IDX_SCHOOL_CLASS_LEVEL, columnList = SchemaColumnConstantName.C_LEVEL_ID),
                @Index(name = SchemaIndexConstantName.IDX_SCHOOL_CLASS_YEAR, columnList = SchemaColumnConstantName.C_SCHOOL_YEAR)
        })
public class SchoolClass extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "school_class_seq", sequenceName = "school_class_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "school_class_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 50)
    private String name;

    // ------------------------------------------------------------------
    // Level link — unchanged
    // ------------------------------------------------------------------

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_LEVEL_ID,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SCHOOL_CLASS_REF_LEVEL))
    private SchoolLevel level;

    // ------------------------------------------------------------------
    // School-year link — code is the write side, @ManyToOne is read-only
    // ------------------------------------------------------------------

    /**
     * Write-side of the school year link: the school year code
     * (e.g. {@code "SY2026"}). Set directly by the application when
     * creating / updating a class.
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
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SCHOOL_CLASS_REF_YEAR))
    private SchoolYear schoolYearRef;

    // ------------------------------------------------------------------
    // Class details
    // ------------------------------------------------------------------

    @Column(name = SchemaColumnConstantName.C_SECTION, length = 50)
    private String section;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Column(name = SchemaColumnConstantName.C_MAX_STUDENTS)
    private Integer maxStudents;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumClassStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumClassStatus.Types status;
}