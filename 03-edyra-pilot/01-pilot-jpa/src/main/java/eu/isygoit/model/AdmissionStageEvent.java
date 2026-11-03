package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaIndexConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = SchemaTableConstantName.T_ADMISSION_STAGE_EVENT,
        indexes = @Index(name = SchemaIndexConstantName.IDX_ADMISSION_EVENT_PROSPECT_DATE,
                columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_PROSPECT_ID
                        + "," + SchemaColumnConstantName.C_CHANGED_AT))
public class AdmissionStageEvent extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "admission_stage_event_seq_generator",
            sequenceName = "admission_stage_event_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "admission_stage_event_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = 100, updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_PROSPECT_ID, nullable = false, updatable = false)
    private Long prospectId;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_FROM_STAGE, length = 20, updatable = false)
    private IEnumAdmissionStage fromStage;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_TO_STAGE, length = 20, nullable = false, updatable = false)
    private IEnumAdmissionStage toStage;

    @Column(name = SchemaColumnConstantName.C_CHANGED_AT, nullable = false, updatable = false)
    private LocalDateTime changedAt;

    @Column(name = SchemaColumnConstantName.C_CHANGED_BY, length = 120, updatable = false)
    private String changedBy;
}
