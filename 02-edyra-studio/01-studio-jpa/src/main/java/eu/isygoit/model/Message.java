package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumMessagePriority;
import eu.isygoit.enums.IEnumMessageStatus;
import eu.isygoit.enums.IEnumMessageType;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaFkConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_MESSAGE)
public class Message extends AuditableEntity<Long> implements ITenantAssignable, ICodeAssignable,
        IStatusAssignable<IEnumMessageStatus.Types>, IMultiFileEntity<MessageLinkedFile> {

    @Id
    @SequenceGenerator(name = "message_seq_generator", sequenceName = "message_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "message_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    //@Convert(converter = LowerCaseConverter.class)
    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE, length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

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
    @CollectionTable(name = SchemaTableConstantName.T_MESSAGE_TARGET_GROUPS,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_MESSAGE))
    @Column(name = SchemaColumnConstantName.C_TARGET_GROUP, length = SchemaConstantSize.CODE)
    private List<String> targetGroups;

    /* ---- IMultiFileEntity ---- */

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(
            name = SchemaColumnConstantName.C_MESSAGE,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ADD_FILES_REF_MESSAGE)
    )
    private List<MessageLinkedFile> additionalFiles;
}