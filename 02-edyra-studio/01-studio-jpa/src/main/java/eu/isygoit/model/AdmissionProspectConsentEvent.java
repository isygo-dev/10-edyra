package eu.isygoit.model;

import eu.isygoit.enums.IEnumProspectConsentType;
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
        name = SchemaTableConstantName.T_ADMISSION_PROSPECT_CONSENT_EVENT,
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_CONSENT_EVENT_PROSPECT_TYPE_OCCURRED,
                        columnList = SchemaColumnConstantName.C_PROSPECT_ID + ","
                                + SchemaColumnConstantName.C_CONSENT_TYPE + ","
                                + SchemaColumnConstantName.C_OCCURRED_AT)
        })
public class AdmissionProspectConsentEvent extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @EqualsAndHashCode.Include
    @SequenceGenerator(name = "admission_prospect_consent_event_seq_generator",
            sequenceName = "admission_prospect_consent_event_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE,
            generator = "admission_prospect_consent_event_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @Column(name = SchemaColumnConstantName.C_TENANT, length = 50,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_PROSPECT_ID,
            updatable = false, nullable = false)
    private Long prospectId;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CONSENT_TYPE, length = 30, nullable = false)
    private IEnumProspectConsentType.Types consentType;

    @Column(name = SchemaColumnConstantName.C_GRANTED, nullable = false)
    private Boolean granted;

    @Column(name = SchemaColumnConstantName.C_CHANNEL, length = 30)
    private String channel;

    @Column(name = SchemaColumnConstantName.C_SOURCE_IP, length = 45)
    private String sourceIp;

    @Column(name = SchemaColumnConstantName.C_OCCURRED_AT, nullable = false)
    private LocalDateTime occurredAt;
}