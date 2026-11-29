package eu.isygoit.model;

import eu.isygoit.enums.IEnumProspectActivityType;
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
        name = SchemaTableConstantName.T_ADMISSION_PROSPECT_ACTIVITY,
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_PROSPECT_ACTIVITY_PROSPECT_OCCURRED,
                        columnList = SchemaColumnConstantName.C_PROSPECT_ID + ","
                                + SchemaColumnConstantName.C_OCCURRED_AT),
                @Index(name = SchemaIndexConstantName.IDX_PROSPECT_ACTIVITY_TENANT_TYPE_OCCURRED,
                        columnList = SchemaColumnConstantName.C_TENANT + ","
                                + SchemaColumnConstantName.C_ACTIVITY_TYPE + ","
                                + SchemaColumnConstantName.C_OCCURRED_AT)
        })
public class AdmissionProspectActivity extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @EqualsAndHashCode.Include
    @SequenceGenerator(name = "admission_prospect_activity_seq_generator",
            sequenceName = "admission_prospect_activity_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE,
            generator = "admission_prospect_activity_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @Column(name = SchemaColumnConstantName.C_TENANT, length = 50,
            updatable = false, nullable = false)
    private String tenant;

    /**
     * Exactly one of prospectId / groupId is set.
     */
    @Column(name = SchemaColumnConstantName.C_PROSPECT_ID)
    private Long prospectId;

    @Column(name = SchemaColumnConstantName.C_GROUP_ID)
    private Long groupId;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_ACTIVITY_TYPE, length = 30, nullable = false)
    private IEnumProspectActivityType.Types activityType;

    @Column(name = SchemaColumnConstantName.C_SUBJECT, length = 200)
    private String subject;

    @Column(name = SchemaColumnConstantName.C_CONTENT, length = 4000)
    private String content;

    @Column(name = SchemaColumnConstantName.C_OCCURRED_AT, nullable = false)
    private LocalDateTime occurredAt;
}