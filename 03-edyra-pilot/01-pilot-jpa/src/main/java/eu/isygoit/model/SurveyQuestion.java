package eu.isygoit.model;

import eu.isygoit.enums.IEnumQuestionType;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaFkConstantName;
import eu.isygoit.model.schema.SchemaIndexConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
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
@Table(name = SchemaTableConstantName.T_SURVEY_QUESTION,
        indexes = @Index(name = SchemaIndexConstantName.IDX_QUESTION_SURVEY, columnList = SchemaColumnConstantName.C_SURVEY))
public class SurveyQuestion extends AuditableEntity<Long> {

    @Id
    @SequenceGenerator(name = "question_seq_generator", sequenceName = "question_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "question_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    /**
     * Write-side of the {@code survey} link: the foreign key id.
     */
    @Column(name = SchemaColumnConstantName.C_SURVEY)
    private String survey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SURVEY,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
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
    @CollectionTable(name = SchemaTableConstantName.T_SURVEY_QUESTION_OPTIONS,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_QUESTION))
    @Column(name = SchemaColumnConstantName.C_OPTION, length = 200)
    private List<String> options;

    @Builder.Default
    @ColumnDefault("'true'")
    @Column(name = SchemaColumnConstantName.C_REQUIRED, nullable = false)
    private Boolean required = true;
}