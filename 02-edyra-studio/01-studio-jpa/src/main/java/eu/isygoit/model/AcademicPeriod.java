package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumAcademicPeriodStatus;
import eu.isygoit.enums.IEnumAcademicPeriodType;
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
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_ACADEMIC_PERIOD,
        uniqueConstraints = {
                @UniqueConstraint(name = SchemaUcConstantName.UC_ACADEMIC_PERIOD_TENANT_CODE_YEAR,
                        columnNames = {SchemaColumnConstantName.C_TENANT,
                                SchemaColumnConstantName.C_CODE,
                                SchemaColumnConstantName.C_SCHOOL_YEAR}),
                @UniqueConstraint(name = SchemaUcConstantName.UC_ACADEMIC_PERIOD_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        },
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_ACADEMIC_PERIOD_TENANT,
                        columnList = SchemaColumnConstantName.C_TENANT),
                @Index(name = SchemaIndexConstantName.IDX_ACADEMIC_PERIOD_SCHOOL_YEAR,
                        columnList = SchemaColumnConstantName.C_SCHOOL_YEAR)
        })
public class AcademicPeriod extends AuditableEntity<Long>
        implements ITenantAssignable,
        ICodeAssignable,
        IMultiFileEntity<AcademicPeriodLinkedFile>,
        IStatusAssignable<IEnumAcademicPeriodStatus.Types> {

    @Id
    @SequenceGenerator(name = "academic_period_seq_generator", sequenceName = "academic_period_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "academic_period_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    //@Convert(converter = LowerCaseConverter.class)
    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE, length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 50)
    private String name;

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_TYPE, length = IEnumAcademicPeriodType.STR_ENUM_SIZE, nullable = false)
    private IEnumAcademicPeriodType.Types type;

    @Criteria
    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_START_DATE)
    private LocalDate startDate;

    @Criteria
    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_END_DATE)
    private LocalDate endDate;

    // ------------------------------------------------------------------
    // School-year link
    // The column stores the school year CODE (e.g. "SY2026"), not the id.
    // ------------------------------------------------------------------

    /**
     * Write-side of the school year link: the business code of the school year.
     * The application sets this field directly (from the combo box on the dialog).
     * JPA treats it as a plain string column, so Hibernate will include it in
     * INSERT and UPDATE statements.
     */
    @Criteria
    @Column(name = SchemaColumnConstantName.C_SCHOOL_YEAR, nullable = false, length = SchemaConstantSize.CODE)
    private String schoolYear;

    /**
     * Read-only navigation to the full {@link SchoolYear} entity, mapped to the
     * same column as {@link #schoolYear}.
     * <p>
     * Marked {@code insertable = false, updatable = false} so Hibernate does not
     * try to write the column twice — the write side is handled by
     * {@link #schoolYear}. Use this field when you need access to the school
     * year's dates, name, or active status without an extra query.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SCHOOL_YEAR,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ACADEMIC_PERIOD_REF_YEAR))
    private SchoolYear schoolYearRef;

    @Criteria
    @Builder.Default
    @ColumnDefault("'OPEN'")
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumAcademicPeriodStatus.STR_ENUM_SIZE,
            nullable = false)
    private IEnumAcademicPeriodStatus.Types status = IEnumAcademicPeriodStatus.Types.OPEN;

    // ------------------------------------------------------------------
    // Multi-file join (same pattern as SchoolYear / SchoolLevel)
    // ------------------------------------------------------------------
    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = SchemaColumnConstantName.C_ACADEMIC_PERIOD,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ADD_FILES_REF_ACADEMICPERIOD))
    private List<AcademicPeriodLinkedFile> additionalFiles;
}