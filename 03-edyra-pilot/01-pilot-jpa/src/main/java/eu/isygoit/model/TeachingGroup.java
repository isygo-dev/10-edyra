package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaFkConstantName;
import eu.isygoit.model.schema.SchemaIndexConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import eu.isygoit.model.schema.SchemaUcConstantName;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.util.HashSet;
import java.util.Set;

/**
 * A reusable cohort of students for an option or a split teaching group.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(
        name = SchemaTableConstantName.T_TEACHING_GROUP,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_TEACHING_GROUP_TENANT_CODE,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}),
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_TEACHING_GROUP_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        },
        indexes = @Index(
                name = SchemaIndexConstantName.IDX_TEACHING_GROUP_TENANT_YEAR,
                columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_SCHOOL_YEAR))
public class TeachingGroup extends AuditableEntity<Long> implements ITenantAssignable, ICodeAssignable {

    @Id
    @SequenceGenerator(name = "teaching_group_seq_generator",
            sequenceName = "teaching_group_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "teaching_group_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @NotBlank
    @Column(name = SchemaColumnConstantName.C_CODE,
            length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    @NotBlank
    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 100)
    private String name;

    @NotBlank
    @Column(name = SchemaColumnConstantName.C_SCHOOL_YEAR,
            length = SchemaConstantSize.CODE, nullable = false)
    private String schoolYear;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SCHOOL_YEAR,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TEACHING_GROUP_REF_YEAR))
    private SchoolYear schoolYearRef;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_TYPE, nullable = false, length = 20)
    private Type type;

    @NotEmpty
    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = SchemaTableConstantName.T_TEACHING_GROUP_CLASSES,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_TEACHING_GROUP,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_GROUP_CLASSES_REF_GROUP)),
            inverseJoinColumns = @JoinColumn(name = SchemaColumnConstantName.C_SCHOOL_CLASS,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_GROUP_CLASSES_REF_CLASS)),
            uniqueConstraints = @UniqueConstraint(
                    name = SchemaUcConstantName.UC_TEACHING_GROUP_CLASS,
                    columnNames = {SchemaColumnConstantName.C_TEACHING_GROUP, SchemaColumnConstantName.C_SCHOOL_CLASS}),
            indexes = {
                    @Index(name = SchemaIndexConstantName.IDX_TEACHING_GROUP_CLASS,
                            columnList = SchemaColumnConstantName.C_TEACHING_GROUP),
                    @Index(name = SchemaIndexConstantName.IDX_CLASS_TEACHING_GROUP,
                            columnList = SchemaColumnConstantName.C_SCHOOL_CLASS)
            })
    @ToString.Exclude
    private Set<SchoolClass> schoolClasses = new HashSet<>();

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = SchemaTableConstantName.T_TEACHING_GROUP_STUDENTS,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_TEACHING_GROUP,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_GROUP_STUDENTS_REF_GROUP)),
            inverseJoinColumns = @JoinColumn(name = SchemaColumnConstantName.C_STUDENT,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_GROUP_STUDENTS_REF_STUDENT)),
            uniqueConstraints = @UniqueConstraint(
                    name = SchemaUcConstantName.UC_TEACHING_GROUP_STUDENT,
                    columnNames = {SchemaColumnConstantName.C_TEACHING_GROUP, SchemaColumnConstantName.C_STUDENT}),
            indexes = {
                    @Index(name = SchemaIndexConstantName.IDX_TEACHING_GROUP_STUDENT,
                            columnList = SchemaColumnConstantName.C_TEACHING_GROUP),
                    @Index(name = SchemaIndexConstantName.IDX_STUDENT_TEACHING_GROUP,
                            columnList = SchemaColumnConstantName.C_STUDENT)
            })
    @ToString.Exclude
    private Set<Student> students = new HashSet<>();

    @AssertTrue(message = "teaching groups require a school year, a type, and at least one source class")
    public boolean isGroupDefinitionValid() {
        return schoolYear != null && !schoolYear.isBlank()
                && type != null
                && schoolClasses != null && !schoolClasses.isEmpty();
    }

    public enum Type {
        OPTION,
        SPLIT
    }
}
