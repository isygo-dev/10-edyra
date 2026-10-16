package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumAuditResult;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaIndexConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import eu.isygoit.annotation.Criteria;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_AUDIT_LOG,
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_AUDIT_LOG_TENANT, columnList = SchemaColumnConstantName.C_TENANT),
                @Index(name = SchemaIndexConstantName.IDX_AUDIT_LOG_USER, columnList = SchemaColumnConstantName.C_USER_ID),
                @Index(name = SchemaIndexConstantName.IDX_AUDIT_LOG_ACTION, columnList = SchemaColumnConstantName.C_ACTION),
                @Index(name = SchemaIndexConstantName.IDX_AUDIT_LOG_TIMESTAMP, columnList = SchemaColumnConstantName.C_TIMESTAMP)
        })
public class AuditLog extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "audit_log_seq_generator", sequenceName = "audit_log_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "audit_log_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_USER_ID, length = 50)
    private String userId;

    @Column(name = SchemaColumnConstantName.C_USER_NAME, length = 100)
    private String userName;

    @Column(name = SchemaColumnConstantName.C_ACTION, nullable = false, length = 100)
    private String action;

    @Column(name = SchemaColumnConstantName.C_TARGET, length = 255)
    private String target;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = SchemaColumnConstantName.C_TIMESTAMP, nullable = false)
    private LocalDateTime timestamp;

    @Column(name = SchemaColumnConstantName.C_IP_ADDRESS, length = 45)
    private String ipAddress;

    @Column(name = SchemaColumnConstantName.C_USER_AGENT, length = 255)
    private String userAgent;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_RESULT, length = IEnumAuditResult.STR_ENUM_SIZE, nullable = false)
    private IEnumAuditResult.Types result;

    @Lob
    @Column(name = SchemaColumnConstantName.C_DETAILS)
    private String details;
}