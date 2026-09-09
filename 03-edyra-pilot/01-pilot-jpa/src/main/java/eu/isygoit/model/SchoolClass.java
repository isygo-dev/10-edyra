package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_SCHOOL_CLASS,
        uniqueConstraints = @UniqueConstraint(name = SchemaUcConstantName.UC_SCHOOL_CLASS_TENANT_NAME_YEAR,
                columnNames = {SchemaColumnConstantName.C_TENANT,
                        SchemaColumnConstantName.C_NAME,
                        SchemaColumnConstantName.C_SCHOOL_YEAR_ID}),
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_SCHOOL_CLASS_TENANT, columnList = SchemaColumnConstantName.C_TENANT),
                @Index(name = SchemaIndexConstantName.IDX_SCHOOL_CLASS_LEVEL, columnList = SchemaColumnConstantName.C_LEVEL_ID),
                @Index(name = SchemaIndexConstantName.IDX_SCHOOL_CLASS_YEAR, columnList = SchemaColumnConstantName.C_SCHOOL_YEAR_ID)
        })
public class SchoolClass extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "school_class_seq", sequenceName = "school_class_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "school_class_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 50)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_LEVEL_ID,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SCHOOL_CLASS_REF_LEVEL))
    private SchoolLevel level;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SCHOOL_YEAR_ID, referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SCHOOL_CLASS_REF_YEAR))
    private SchoolYear schoolYear;

    @Column(name = SchemaColumnConstantName.C_SECTION, length = 50)
    private String section;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Column(name = SchemaColumnConstantName.C_MAX_STUDENTS)
    private Integer maxStudents;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumClassStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumClassStatus.Types status;
}