package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumMessagePriority;
import eu.isygoit.enums.IEnumMessageStatus;
import eu.isygoit.enums.IEnumMessageType;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaFkConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_MESSAGE)
public class Message extends AuditableEntity<Long> implements ITenantAssignable ,
        IStatusAssignable<IEnumMessageStatus.Types> {

    @Id
    @SequenceGenerator(name = "message_seq_generator", sequenceName = "message_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "message_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_TITLE, nullable = false, length = 200)
    private String title;

    @Lob
    @Column(name = SchemaColumnConstantName.C_CONTENT, nullable = false)
    private String content;

    @Column(name = SchemaColumnConstantName.C_SENDER, length = 100)
    private String sender;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = SchemaColumnConstantName.C_SEND_DATE)
    private LocalDateTime sendDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = SchemaColumnConstantName.C_EXPIRY_DATE)
    private LocalDateTime expiryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_PRIORITY, length = IEnumMessagePriority.STR_ENUM_SIZE, nullable = false)
    private IEnumMessagePriority.Types priority;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_TYPE, length = IEnumMessageType.STR_ENUM_SIZE, nullable = false)
    private IEnumMessageType.Types type;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumMessageStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumMessageStatus.Types status;

    @ElementCollection
    @CollectionTable(name = SchemaTableConstantName.T_MESSAGE_TARGET_PROFILES,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_MESSAGE))
    @Column(name = SchemaColumnConstantName.C_TARGET_PROFILE, length = 20)
    private List<String> targetProfiles;

    @ElementCollection
    @CollectionTable(name = SchemaTableConstantName.T_MESSAGE_TARGET_LEVELS,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_MESSAGE))
    @Column(name = SchemaColumnConstantName.C_TARGET_LEVEL, length = 20)
    private List<String> targetLevels;

    @ElementCollection
    @CollectionTable(name = SchemaTableConstantName.T_MESSAGE_TARGET_CLASSES,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_MESSAGE))
    @Column(name = SchemaColumnConstantName.C_TARGET_CLASS, length = 20)
    private List<String> targetClasses;

    @Builder.Default
    @ColumnDefault("'0'")
    @Column(name = SchemaColumnConstantName.C_TOTAL_RECIPIENTS, nullable = false)
    private Integer totalRecipients = 0;

    @Builder.Default
    @ColumnDefault("'0'")
    @Column(name = SchemaColumnConstantName.C_READ_COUNT, nullable = false)
    private Integer readCount = 0;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = SchemaColumnConstantName.C_MESSAGE,
            referencedColumnName = SchemaColumnConstantName.C_ID,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_RECEIPT_REF_MESSAGE))
    private List<Receipt> receipts = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = SchemaTableConstantName.T_MESSAGE_ATTACHMENTS,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_MESSAGE))
    @Column(name = SchemaColumnConstantName.C_ATTACHMENT_URL, length = 500)
    private List<String> attachments;
}