package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_ANSWER,
        indexes = @Index(name = SchemaIndexConstantName.IDX_ANSWER_QUESTION, columnList = SchemaColumnConstantName.C_QUESTION_ID))
public class Answer extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "answer_seq", sequenceName = "answer_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "answer_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    /**
     * Write-side of the {@code question} link: the foreign key id.
     * Set directly by the application; Hibernate includes this column in
     * INSERT and UPDATE statements.
     */
    @Column(name = SchemaColumnConstantName.C_QUESTION_ID)
    private Long questionId;

    /**
     * Read-only navigation to the full {@link Question} entity, mapped to the
     * same column as {@link #questionId}.
     * <p>
     * Marked {@code insertable = false, updatable = false} so Hibernate does
     * not write the column twice — the write side is handled by
     * {@link #questionId}.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_QUESTION_ID,
            referencedColumnName = SchemaColumnConstantName.C_ID,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ANSWER_REF_QUESTION))
    private Question questionRef;

    @Column(name = SchemaColumnConstantName.C_RESPONDENT_PROFILE, length = 20)
    private String respondentProfile;

    @Column(name = SchemaColumnConstantName.C_RESPONDENT_ID, length = 50)
    private String respondentId;

    @Lob
    @Column(name = SchemaColumnConstantName.C_VALUE)
    private String value;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = SchemaColumnConstantName.C_SUBMITTED_AT)
    private LocalDateTime submittedAt;
}