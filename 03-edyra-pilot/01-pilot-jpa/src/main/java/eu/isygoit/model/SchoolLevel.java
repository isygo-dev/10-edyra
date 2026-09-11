package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumSchoolCycle;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.ComSchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaFkConstantName;
import eu.isygoit.model.schema.SchemaIndexConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import eu.isygoit.model.schema.SchemaUcConstantName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_SCHOOL_LEVEL,
        uniqueConstraints = @UniqueConstraint(name = SchemaUcConstantName.UC_SCHOOL_LEVEL_TENANT_CODE,
                columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}),
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_SCHOOL_LEVEL_TENANT,
                        columnList = SchemaColumnConstantName.C_TENANT),
                @Index(name = SchemaIndexConstantName.IDX_SCHOOL_LEVEL_CYCLE,
                        columnList = SchemaColumnConstantName.C_CYCLE)
        })
public class SchoolLevel extends AuditableEntity<Long>
        implements ITenantAssignable, ICodeAssignable, IMultiFileEntity<SchoolLevelLinkedFile> {

    // ---------------------------------------------------------------------
    // Primary key / tenancy
    // ---------------------------------------------------------------------

    @Id
    @SequenceGenerator(name = "school_level_seq", sequenceName = "school_level_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "school_level_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    // ---------------------------------------------------------------------
    // Identification
    // ---------------------------------------------------------------------

    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 100)
    private String name;

    @Column(name = SchemaColumnConstantName.C_CODE, nullable = false, length = 20)
    private String code;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = 500)
    private String description;

    // ---------------------------------------------------------------------
    // Classification
    // ---------------------------------------------------------------------

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CYCLE, length = 20)
    private IEnumSchoolCycle.Types cycle;

    @Column(name = SchemaColumnConstantName.C_ORDER_INDEX)
    private Integer orderIndex;

    // ---------------------------------------------------------------------
    // Age / grade range
    // ---------------------------------------------------------------------

    @Column(name = SchemaColumnConstantName.C_MIN_AGE)
    private Integer minAge;

    @Column(name = SchemaColumnConstantName.C_MAX_AGE)
    private Integer maxAge;

    @Column(name = SchemaColumnConstantName.C_START_GRADE, length = 20)
    private String startGrade;

    @Column(name = SchemaColumnConstantName.C_END_GRADE, length = 20)
    private String endGrade;

    // ---------------------------------------------------------------------
    // Capacity & metadata
    // ---------------------------------------------------------------------

    @Column(name = SchemaColumnConstantName.C_CAPACITY)
    private Integer capacity;

    @Column(name = SchemaColumnConstantName.C_COLOR_CODE, length = 10)
    private String colorCode;      // e.g. "#3B82F6"

    @Column(name = SchemaColumnConstantName.C_ICON, length = 50)
    private String icon;           // e.g. "school", "backpack"

    // ---------------------------------------------------------------------
    // Status
    // ---------------------------------------------------------------------

    @Builder.Default
    @ColumnDefault("true")
    @Column(name = SchemaColumnConstantName.C_ACTIVE, nullable = false)
    private Boolean active = true;

    // ---------------------------------------------------------------------
    // Multi-file join (same pattern as SchoolYear)
    // ---------------------------------------------------------------------

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = SchemaColumnConstantName.C_SCHOOL_LEVEL,
            referencedColumnName = ComSchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ADD_FILES_REF_SCHOOL_LEVEL))
    private List<SchoolLevelLinkedFile> additionalFiles;
}