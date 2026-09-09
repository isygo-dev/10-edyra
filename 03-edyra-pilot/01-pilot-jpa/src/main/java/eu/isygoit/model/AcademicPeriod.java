package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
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

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_ACADEMIC_PERIOD,
        uniqueConstraints = @UniqueConstraint(name = SchemaUcConstantName.UC_ACADEMIC_PERIOD_TENANT_NAME_YEAR,
                columnNames = {SchemaColumnConstantName.C_TENANT,
                        SchemaColumnConstantName.C_NAME,
                        SchemaColumnConstantName.C_SCHOOL_YEAR_ID}))
public class AcademicPeriod extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "academic_period_seq", sequenceName = "academic_period_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "academic_period_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 50)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_TYPE, length = IEnumAcademicPeriodType.STR_ENUM_SIZE, nullable = false)
    private IEnumAcademicPeriodType.Types type;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_START_DATE)
    private LocalDate startDate;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_END_DATE)
    private LocalDate endDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SCHOOL_YEAR_ID, referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ACADEMIC_PERIOD_REF_YEAR))
    private SchoolYear schoolYear;

    @Builder.Default
    @ColumnDefault("true")
    @Column(name = SchemaColumnConstantName.C_ACTIVE, nullable = false)
    private Boolean active = true;
}