package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumDepartmentType;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Organizational department (pedagogical or administrative unit).
 * <p>
 * Contains services (one-to-many, unidirectional, like Student.parents).
 * Single file, image and multi-file support mirror {@link Student}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(
        name = SchemaTableConstantName.T_DEPARTMENT,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_DEPARTMENT_TENANT_CODE,
                        columnNames = {
                                SchemaColumnConstantName.C_TENANT,
                                SchemaColumnConstantName.C_CODE
                        }
                ),
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_DEPARTMENT_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        },
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_DEPARTMENT_TENANT,
                        columnList = SchemaColumnConstantName.C_TENANT),
                @Index(name = SchemaIndexConstantName.IDX_DEPARTMENT_STATUS,
                        columnList = SchemaColumnConstantName.C_STATUS),
                @Index(name = SchemaIndexConstantName.IDX_DEPARTMENT_TYPE,
                        columnList = SchemaColumnConstantName.C_DEPARTMENT_TYPE)
        }
)
@SecondaryTable(
        name = SchemaTableConstantName.T_DEPARTMENT_FILE,
        pkJoinColumns = @PrimaryKeyJoinColumn(
                name = SchemaColumnConstantName.C_ID,
                referencedColumnName = SchemaColumnConstantName.C_ID,
                foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_DEPARTMENT_FILE_REF_FILE)
        )
)
public class Department extends AuditableEntity<Long>
        implements ITenantAssignable, ICodeAssignable,
        IImageEntity, IFileEntity,
        IMultiFileEntity<DepartmentLinkedFile>,
        IStatusAssignable<IEnumEnabledBinaryStatus.Types> {

    @Id
    @SequenceGenerator(name = "department_seq_generator",
            sequenceName = "department_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "department_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE,
            length = SchemaConstantSize.CODE,
            updatable = false, nullable = false)
    private String code;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_NAME,
            length = SchemaConstantSize.S_NAME, nullable = false)
    private String name;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION,
            length = SchemaConstantSize.DESCRIPTION_LONG)
    private String description;

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_DEPARTMENT_TYPE,
            length = IEnumDepartmentType.STR_ENUM_SIZE, nullable = false)
    private IEnumDepartmentType.Types departmentType;

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS,
            length = 20, nullable = false)
    private IEnumEnabledBinaryStatus.Types status;

    /**
     * Business code of the staff member heading this department (nullable).
     */
    @Column(name = SchemaColumnConstantName.C_RESPONSIBLE_STAFF_CODE,
            length = SchemaConstantSize.CODE)
    private String responsibleStaffCode;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_SITE,
            length = SchemaConstantSize.SITE)
    private String site;

    /* ---- Services (unidirectional, join column on T_SERVICE) ---- */
    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(
            name = SchemaColumnConstantName.C_DEPARTMENT,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SERVICE_REF_DEPARTMENT)
    )
    private List<Service> services;

    /* ---- Multi-file ---- */
    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(
            name = SchemaColumnConstantName.C_DEPARTMENT,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ADD_FILES_REF_DEPARTMENT)
    )
    private List<DepartmentLinkedFile> additionalFiles;

    /* ---- IImageEntity ---- */
    @Column(name = SchemaColumnConstantName.C_IMAGE_PATH)
    private String imagePath;

    /* ---- IFileEntity (SecondaryTable) ---- */
    @Column(name = SchemaColumnConstantName.C_FILE_NAME,
            table = SchemaTableConstantName.T_DEPARTMENT_FILE)
    private String fileName;

    @Column(name = SchemaColumnConstantName.C_ORIGINAL_FILE_NAME,
            table = SchemaTableConstantName.T_DEPARTMENT_FILE)
    private String originalFileName;

    @ColumnDefault("'NA'")
    @Column(name = SchemaColumnConstantName.C_PATH,
            table = SchemaTableConstantName.T_DEPARTMENT_FILE)
    private String path;

    @Column(name = SchemaColumnConstantName.C_EXTENSION,
            table = SchemaTableConstantName.T_DEPARTMENT_FILE)
    private String extension;

    @Column(name = SchemaColumnConstantName.C_TYPE,
            table = SchemaTableConstantName.T_DEPARTMENT_FILE)
    private String mimetype;

    @Column(name = ComSchemaColumnConstantName.C_CRC_16, table = SchemaTableConstantName.T_DEPARTMENT_FILE)
    private Long crc16;

    @Column(name = ComSchemaColumnConstantName.C_CRC_32, table = SchemaTableConstantName.T_DEPARTMENT_FILE)
    private Long crc32;

    @Column(name = ComSchemaColumnConstantName.C_SIZE, table = SchemaTableConstantName.T_DEPARTMENT_FILE)
    private Long size;

    @OrderBy(ComSchemaColumnConstantName.C_VERSION + " ASC")
    @Column(name = ComSchemaColumnConstantName.C_VERSION, table = SchemaTableConstantName.T_DEPARTMENT_FILE)
    private Long version;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = ComSchemaColumnConstantName.C_TAG,
            table = SchemaTableConstantName.T_DEPARTMENT_FILE)
    private Map<String, String> tags;

    @Criteria(1)
    @Column(name = ComSchemaColumnConstantName.C_CATEGORY,
            table = SchemaTableConstantName.T_DEPARTMENT_FILE)
    private String category;

    /** When the stored file was first uploaded (file audit, in the file table). */
    @CreatedDate
    @Column(name = ComSchemaColumnConstantName.C_CREATE_DATE, table = SchemaTableConstantName.T_DEPARTMENT_FILE)
    private LocalDateTime fileCreateDate;

    /** When the stored file was last uploaded or replaced (file audit, in the file table). */
    @LastModifiedDate
    @Column(name = ComSchemaColumnConstantName.C_UPDATE_DATE, table = SchemaTableConstantName.T_DEPARTMENT_FILE)
    private LocalDateTime fileUpdateDate;
}