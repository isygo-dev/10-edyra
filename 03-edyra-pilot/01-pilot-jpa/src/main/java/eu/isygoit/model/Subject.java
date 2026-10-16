package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumSubjectCategory;
import eu.isygoit.enums.IEnumSubjectStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaTableConstantName;
import eu.isygoit.model.schema.SchemaUcConstantName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import eu.isygoit.annotation.Criteria;
import org.hibernate.annotations.DynamicUpdate;

/**
 * A subject taught in the school (e.g. Mathematics, History).
 * <p>
 * Server-side filterable fields (see {@code @Criteria}) are limited to the
 * 5 most useful for school administration: {@code code}, {@code name},
 * {@code category}, {@code coefficient}, {@code status}.
 * Free-text search over the remaining fields is handled client-side by
 * {@code SubjectView.matchesSearch(...)}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_SUBJECT,
        uniqueConstraints = {
                @UniqueConstraint(name = SchemaUcConstantName.UC_SUBJECT_TENANT_CODE,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}),
                @UniqueConstraint(name = SchemaUcConstantName.UC_SUBJECT_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        })
public class Subject extends AuditableEntity<Long>
        implements ITenantAssignable, ICodeAssignable,
        IStatusAssignable<IEnumSubjectStatus.Types> {

    @Id
    @SequenceGenerator(name = "subject_seq_generator", sequenceName = "subject_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "subject_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 100)
    private String name;

    //@Convert(converter = LowerCaseConverter.class)
    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE,
            length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION,
            length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Column(name = SchemaColumnConstantName.C_WEEKLY_HOURS)
    private Integer weeklyHours;

    @Column(name = SchemaColumnConstantName.C_COEFFICIENT)
    private Integer coefficient;

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CATEGORY,
            length = IEnumSubjectCategory.STR_ENUM_SIZE)
    private IEnumSubjectCategory.Types category;

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS,
            length = IEnumSubjectStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumSubjectStatus.Types status;
}