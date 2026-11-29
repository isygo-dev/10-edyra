package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumLanguage;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Parent / legal guardian general information.
 * <p>
 * Server-side filterable fields (see {@code @Criteria}) are limited to the
 * 5 most useful for school administration: {@code code}, {@code lastName},
 * {@code email}, {@code status}, {@code preferredLanguage}.
 * Free-text search over the remaining fields is handled client-side by
 * {@code ParentView.matchesSearch(...)}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(
        name = SchemaTableConstantName.T_PARENT,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_PARENT_TENANT_CODE,
                        columnNames = {
                                SchemaColumnConstantName.C_TENANT,
                                SchemaColumnConstantName.C_CODE
                        }
                ),
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_PARENT_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        },
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_PARENT_TENANT,
                        columnList = SchemaColumnConstantName.C_TENANT),
                @Index(name = SchemaIndexConstantName.IDX_PARENT_STATUS,
                        columnList = SchemaColumnConstantName.C_STATUS)
        }
)
@SecondaryTable(
        name = SchemaTableConstantName.T_PARENT_FILE,
        pkJoinColumns = @PrimaryKeyJoinColumn(
                name = SchemaColumnConstantName.C_ID,
                referencedColumnName = SchemaColumnConstantName.C_ID,
                foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_PARENT_FILE_REF_FILE)
        )
)
public class Parent extends AuditableEntity<Long>
        implements ITenantAssignable,
        ICodeAssignable,
        IImageEntity,
        ISingleFileEntity,
        IMultiFileEntity<ParentLinkedFile>,
        IStatusAssignable<IEnumEnabledBinaryStatus.Types> {

    /* ── identity ────────────────────────────────────────────── */

    @Id
    @SequenceGenerator(name = "parent_seq_generator", sequenceName = "parent_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "parent_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    /* ── Criteria #1 : unique identifier ─────────────────────── */

    //@Convert(converter = LowerCaseConverter.class)
    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE, length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    /* ── Criteria #4 : lifecycle (enum) ──────────────────────── */

    @Criteria
    @Builder.Default
    @ColumnDefault("'ENABLED'")
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, nullable = false)
    private IEnumEnabledBinaryStatus.Types status = IEnumEnabledBinaryStatus.Types.ENABLED;

    /* ==================================================================
     * Identity
     * ================================================================== */

    @Column(name = SchemaColumnConstantName.C_TITLE, length = 20)
    private String title;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_FIRST_NAME, nullable = false, length = 50)
    private String firstName;

    /* ── Criteria #2 : roster lookup ─────────────────────────── */

    @Criteria
    @Column(name = SchemaColumnConstantName.C_LAST_NAME, nullable = false, length = 50)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_GENDER, length = IEnumGender.STR_ENUM_SIZE)
    private IEnumGender.Types gender;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_BIRTH_DATE)
    private LocalDate birthDate;

    @Column(name = SchemaColumnConstantName.C_NATIONAL_IDENTIFIER, length = 50)
    private String nationalId;

    @Column(name = SchemaColumnConstantName.C_NATIONALITY, length = 100)
    private String nationality;

    /* ==================================================================
     * Contact
     * ================================================================== */

    /* ── Criteria #3 : primary contact ───────────────────────── */

    @Criteria
    @Column(name = SchemaColumnConstantName.C_EMAIL, length = 100)
    private String email;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_PHONE, length = 20)
    private String phone;

    @Column(name = SchemaColumnConstantName.C_PHONE_ALT, length = 20)
    private String phoneAlt;

    @Column(name = SchemaColumnConstantName.C_ADDRESS, length = 255)
    private String address;

    @Column(name = SchemaColumnConstantName.C_CITY, length = 100)
    private String city;

    @Column(name = SchemaColumnConstantName.C_POSTAL_CODE, length = 20)
    private String postalCode;

    @Column(name = SchemaColumnConstantName.C_COUNTRY, length = 100)
    private String country;

    /* ==================================================================
     * Professional / personal
     * ================================================================== */

    @Column(name = SchemaColumnConstantName.C_OCCUPATION, length = 100)
    private String occupation;

    @Column(name = SchemaColumnConstantName.C_EMPLOYER, length = 100)
    private String employer;

    /* ==================================================================
     * Platform / messaging preferences
     * ================================================================== */

    @Column(name = SchemaColumnConstantName.C_ACCOUNT_CODE, length = 50)
    private String accountCode;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_PREFERRED_LANGUAGE,
            length = IEnumLanguage.STR_ENUM_SIZE)
    private IEnumLanguage.Types preferredLanguage;

    @Builder.Default
    @ColumnDefault("'true'")
    @Column(name = SchemaColumnConstantName.C_RECEIVE_EMAIL_NOTIFICATIONS)
    private Boolean receiveEmailNotifications = true;

    @Builder.Default
    @ColumnDefault("'true'")
    @Column(name = SchemaColumnConstantName.C_RECEIVE_SMS_NOTIFICATIONS)
    private Boolean receiveSmsNotifications = true;

    @Builder.Default
    @ColumnDefault("'true'")
    @Column(name = SchemaColumnConstantName.C_RECEIVE_PUSH_NOTIFICATIONS)
    private Boolean receivePushNotifications = true;

    /* ==================================================================
     * IImageEntity
     * ================================================================== */

    @Column(name = SchemaColumnConstantName.C_IMAGE_PATH)
    private String imagePath;

    /* ==================================================================
     * IFileEntity : SecondaryTable / T_PARENT_FILE
     * ================================================================== */

    @Column(name = SchemaColumnConstantName.C_FILE_NAME, table = SchemaTableConstantName.T_PARENT_FILE)
    private String fileName;

    @Column(name = SchemaColumnConstantName.C_ORIGINAL_FILE_NAME, table = SchemaTableConstantName.T_PARENT_FILE)
    private String originalFileName;

    @ColumnDefault("'NA'")
    @Column(name = SchemaColumnConstantName.C_PATH, table = SchemaTableConstantName.T_PARENT_FILE)
    private String path;

    @Column(name = SchemaColumnConstantName.C_EXTENSION, table = SchemaTableConstantName.T_PARENT_FILE)
    private String extension;

    @Column(name = SchemaColumnConstantName.C_TYPE, table = SchemaTableConstantName.T_PARENT_FILE)
    private String mimetype;

    @Column(name = ComSchemaColumnConstantName.C_CRC_16, table = SchemaTableConstantName.T_PARENT_FILE)
    private Long crc16;

    @Column(name = ComSchemaColumnConstantName.C_CRC_32, table = SchemaTableConstantName.T_PARENT_FILE)
    private Long crc32;

    @Column(name = ComSchemaColumnConstantName.C_SIZE, table = SchemaTableConstantName.T_PARENT_FILE)
    private Long size;

    @OrderBy(ComSchemaColumnConstantName.C_VERSION + " ASC")
    @Column(name = ComSchemaColumnConstantName.C_VERSION, table = SchemaTableConstantName.T_PARENT_FILE)
    private Long version;

    /**
     * Stored as a single JSON column (e.g. {"mimetype":"…","category":"…","extension":"…"}).
     * Keeps the existing C_TAG column — no join table required.
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = ComSchemaColumnConstantName.C_TAG, table = SchemaTableConstantName.T_PARENT_FILE)
    private Map<String, String> tags;

    @Criteria(1)
    @Column(name = ComSchemaColumnConstantName.C_CATEGORY, table = SchemaTableConstantName.T_PARENT_FILE)
    private String fileCategory;

    /**
     * When the stored file was first uploaded (file audit, in the file table).
     */
    @CreatedDate
    @Column(name = ComSchemaColumnConstantName.C_CREATE_DATE, table = SchemaTableConstantName.T_PARENT_FILE)
    private LocalDateTime fileCreateDate;

    /**
     * When the stored file was last uploaded or replaced (file audit, in the file table).
     */
    @LastModifiedDate
    @Column(name = ComSchemaColumnConstantName.C_UPDATE_DATE, table = SchemaTableConstantName.T_PARENT_FILE)
    private LocalDateTime fileUpdateDate;

    /* ==================================================================
     * IMultiFileEntity
     * ================================================================== */

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(
            name = SchemaColumnConstantName.C_PARENT,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ADD_FILES_REF_PARENT)
    )
    private List<ParentLinkedFile> additionalFiles;
}