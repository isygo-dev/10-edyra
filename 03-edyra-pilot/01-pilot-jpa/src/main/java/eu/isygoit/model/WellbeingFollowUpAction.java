package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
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
@Table(name = SchemaTableConstantName.T_WELLBEING_FOLLOW_UP_ACTION,
        indexes = @Index(name = "IDX_WELLBEING_ACTION_TENANT_FOLLOW_UP",
                columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_FOLLOW_UP_ID))
public class WellbeingFollowUpAction extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "wellbeing_follow_up_action_seq_generator",
            sequenceName = "wellbeing_follow_up_action_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "wellbeing_follow_up_action_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = SchemaColumnConstantName.C_FOLLOW_UP_ID, nullable = false)
    private WellbeingFollowUp followUp;

    @Column(name = SchemaColumnConstantName.C_ACTION_AT, nullable = false)
    private LocalDateTime actionAt;

    @Column(name = SchemaColumnConstantName.C_PERFORMED_BY, length = 150, nullable = false)
    private String performedBy;

    @Column(name = SchemaColumnConstantName.C_ACTION_TEXT, length = 2000, nullable = false)
    private String actionText;
}
