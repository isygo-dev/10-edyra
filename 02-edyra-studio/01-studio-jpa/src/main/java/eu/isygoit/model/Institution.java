package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Institution general information.
 * <p>
 * Single source of truth for the institution's identity, address, contact,
 * leadership, academic capacity, and branding. Scoped per tenant — one row
 * per tenant.
 * <p>
 * Out of scope: platform behaviour configuration (notifications, security,
 * integrations, reports, UI theme) — see {@link Settings}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_INSTITUTION,
        uniqueConstraints = {
                @UniqueConstraint(name = SchemaUcConstantName.UC_INSTITUTION_TENANT,
                        columnNames = {SchemaColumnConstantName.C_TENANT}),
                @UniqueConstraint(name = SchemaUcConstantName.UC_INSTITUTION_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        })
@SecondaryTable(name = SchemaTableConstantName.T_INSTITUTION_FILE,
        pkJoinColumns = @PrimaryKeyJoinColumn(name = SchemaColumnConstantName.C_ID,
                referencedColumnName = SchemaColumnConstantName.C_ID
                , foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_INSTITUTION_FILE_REF_FILE))
)
public class Institution extends AuditableEntity<Long>
        implements ITenantAssignable,
        ICodeAssignable,
        IImageEntity,
        ISingleFileEntity,
        IMultiFileEntity<InstitutionLinkedFile>,
        IStatusAssignable<IEnumEnabledBinaryStatus.Types> {

    @Id
    @SequenceGenerator(name = "institution_seq_generator",
            sequenceName = "institution_sequence",
            allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "institution_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    //@Convert(converter = LowerCaseConverter.class)
    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE, length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    @Builder.Default
    @ColumnDefault("'ENABLED'")
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, nullable = false)
    private IEnumEnabledBinaryStatus.Types status = IEnumEnabledBinaryStatus.Types.ENABLED;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL /* CASCADE only for OneToOne*/)
    @JoinColumn(name = SchemaColumnConstantName.C_INSTITUTION_PROFILE,
            referencedColumnName = SchemaColumnConstantName.C_ID
            , foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_INSTITUTION_REF_PROFILE))
    private InstitutionProfile institutionProfile;

    /*
    IImageEntity
     */
    @Column(name = SchemaColumnConstantName.C_IMAGE_PATH)
    private String imagePath;

    /*
    IFileEntity : SecondaryTable / MsgTemplateFile
     */
    @Column(name = SchemaColumnConstantName.C_FILE_NAME, table = SchemaTableConstantName.T_INSTITUTION_FILE)
    private String fileName;
    @Column(name = SchemaColumnConstantName.C_ORIGINAL_FILE_NAME, table = SchemaTableConstantName.T_INSTITUTION_FILE)
    private String originalFileName;
    @ColumnDefault("'NA'")
    @Column(name = SchemaColumnConstantName.C_PATH, table = SchemaTableConstantName.T_INSTITUTION_FILE)
    private String path;
    @Column(name = SchemaColumnConstantName.C_EXTENSION, table = SchemaTableConstantName.T_INSTITUTION_FILE)
    private String extension;
    @Column(name = SchemaColumnConstantName.C_TYPE, table = SchemaTableConstantName.T_INSTITUTION_FILE)
    private String mimetype;

    @Column(name = ComSchemaColumnConstantName.C_CRC_16, table = SchemaTableConstantName.T_INSTITUTION_FILE)
    private Long crc16;

    @Column(name = ComSchemaColumnConstantName.C_CRC_32, table = SchemaTableConstantName.T_INSTITUTION_FILE)
    private Long crc32;

    @Column(name = ComSchemaColumnConstantName.C_SIZE, table = SchemaTableConstantName.T_INSTITUTION_FILE)
    private Long size;

    @OrderBy(ComSchemaColumnConstantName.C_VERSION + " ASC")
    @Column(name = ComSchemaColumnConstantName.C_VERSION, table = SchemaTableConstantName.T_INSTITUTION_FILE)
    private Long version;

    /**
     * Stored as a single JSON column (e.g. {"mimetype":"…","category":"…","extension":"…"}).
     * Keeps the existing C_TAG column — no join table required.
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = ComSchemaColumnConstantName.C_TAG, table = SchemaTableConstantName.T_INSTITUTION_FILE)
    private Map<String, String> tags;

    @Criteria(1)
    @Column(name = ComSchemaColumnConstantName.C_CATEGORY, table = SchemaTableConstantName.T_INSTITUTION_FILE)
    private String fileCategory;

    /**
     * When the stored file was first uploaded (file audit, in the file table).
     */
    @CreatedDate
    @Column(name = ComSchemaColumnConstantName.C_CREATE_DATE, table = SchemaTableConstantName.T_INSTITUTION_FILE)
    private LocalDateTime fileCreateDate;

    /**
     * When the stored file was last uploaded or replaced (file audit, in the file table).
     */
    @LastModifiedDate
    @Column(name = ComSchemaColumnConstantName.C_UPDATE_DATE, table = SchemaTableConstantName.T_INSTITUTION_FILE)
    private LocalDateTime fileUpdateDate;

    /*
    IMultiFileEntity
     */
    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = SchemaColumnConstantName.C_INSTITUTION,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ADD_FILES_REF_INSTITUTION))
    private List<InstitutionLinkedFile> additionalFiles;
}