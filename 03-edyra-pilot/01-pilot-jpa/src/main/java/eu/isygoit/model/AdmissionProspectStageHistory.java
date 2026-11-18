package eu.isygoit.model;

import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaIndexConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@Entity
@Table(
        name = SchemaTableConstantName.T_ADMISSION_PROSPECT_STAGE_HISTORY,
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_STAGE_HISTORY_PROSPECT_CHANGED_AT,
                        columnList = SchemaColumnConstantName.C_PROSPECT_ID + ","
                                + SchemaColumnConstantName.C_CHANGED_AT),
                @Index(name = SchemaIndexConstantName.IDX_STAGE_HISTORY_TENANT_TO_STAGE,
                        columnList = SchemaColumnConstantName.C_TENANT + ","
                                + SchemaColumnConstantName.C_TO_STAGE)
        })
public class AdmissionProspectStageHistory extends AuditableEntity<Long>  implements ITenantAssignable {

    @Id
    @EqualsAndHashCode.Include
    @SequenceGenerator(name = "admission_prospect_stage_history_seq_generator",
            sequenceName = "admission_prospect_stage_history_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE,
            generator = "admission_prospect_stage_history_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @Column(name = SchemaColumnConstantName.C_TENANT, length = 50,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_PROSPECT_ID,
            updatable = false, nullable = false)
    private Long prospectId;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_FROM_STAGE, length = 20)
    private IEnumAdmissionStage.Types fromStage;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_TO_STAGE, length = 20, nullable = false)
    private IEnumAdmissionStage.Types toStage;

    @Column(name = SchemaColumnConstantName.C_CHANGED_AT, nullable = false)
    private LocalDateTime changedAt;

    @Column(name = SchemaColumnConstantName.C_CHANGED_BY, length = 80)
    private String changedBy;

    @Column(name = SchemaColumnConstantName.C_REASON, length = 500)
    private String reason;
}