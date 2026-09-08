package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumKpiCategory;
import eu.isygoit.enums.IEnumKpiFrequency;
import eu.isygoit.enums.IEnumKpiStatus;
import eu.isygoit.enums.IEnumKpiWidgetType;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaTableConstantName;
import eu.isygoit.model.schema.SchemaUcConstantName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_KPI,
        uniqueConstraints = @UniqueConstraint(name = SchemaUcConstantName.UC_KPI_TENANT_NAME,
                columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_NAME}))
public class Kpi extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "kpi_seq", sequenceName = "kpi_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "kpi_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 100)
    private String name;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CATEGORY, length = IEnumKpiCategory.STR_ENUM_SIZE, nullable = false)
    private IEnumKpiCategory.Types category;

    @Column(name = SchemaColumnConstantName.C_UNIT, length = 20)
    private String unit;

    @Column(name = SchemaColumnConstantName.C_CURRENT_VALUE)
    private Double currentValue;

    @Column(name = SchemaColumnConstantName.C_TARGET_VALUE)
    private Double targetValue;

    @Column(name = SchemaColumnConstantName.C_ALERT_THRESHOLD)
    private Double alertThreshold;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumKpiStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumKpiStatus.Types status;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CALCULATION_FREQUENCY, length = IEnumKpiFrequency.STR_ENUM_SIZE)
    private IEnumKpiFrequency.Types calculationFrequency;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = SchemaColumnConstantName.C_LAST_CALCULATED)
    private LocalDateTime lastCalculated;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_WIDGET_TYPE, length = IEnumKpiWidgetType.STR_ENUM_SIZE)
    private IEnumKpiWidgetType.Types widgetType;

    @Builder.Default
    @ColumnDefault("true")
    @Column(name = SchemaColumnConstantName.C_ACTIVE, nullable = false)
    private Boolean active = true;
}