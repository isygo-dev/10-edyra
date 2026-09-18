package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumQuestionType;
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

import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_QUESTION,
        indexes = @Index(name = SchemaIndexConstantName.IDX_QUESTION_SURVEY, columnList = SchemaColumnConstantName.C_SURVEY_ID))
public class Question extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "question_seq", sequenceName = "question_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "question_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    /**
     * Write-side of the {@code survey} link: the foreign key id.
     */
    @Column(name = SchemaColumnConstantName.C_SURVEY_ID)
    private Long surveyId;

    /**
     * Read-only navigation to the full {@link Survey} entity, mapped to the
     * same column as {@link #surveyId}.
     * <p>
     * Marked {@code insertable = false, updatable = false} so Hibernate does
     * not write the column twice — the write side is handled by
     * {@link #surveyId}.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SURVEY_ID,
            referencedColumnName = SchemaColumnConstantName.C_ID,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_QUESTION_REF_SURVEY))
    private Survey surveyRef;

    @Column(name = SchemaColumnConstantName.C_TEXT, nullable = false, length = 500)
    private String text;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_TYPE, length = IEnumQuestionType.STR_ENUM_SIZE, nullable = false)
    private IEnumQuestionType.Types type;

    @ElementCollection
    @CollectionTable(name = SchemaTableConstantName.T_QUESTION_OPTIONS,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_QUESTION_ID))
    @Column(name = SchemaColumnConstantName.C_OPTION, length = 200)
    private List<String> options;

    @Builder.Default
    @ColumnDefault("true")
    @Column(name = SchemaColumnConstantName.C_REQUIRED, nullable = false)
    private Boolean required = true;
}