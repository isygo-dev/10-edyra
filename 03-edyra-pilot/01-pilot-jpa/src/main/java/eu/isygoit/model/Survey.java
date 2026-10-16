package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumSurveyStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import eu.isygoit.annotation.Criteria;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Survey general information.
 * <p>
 * Server-side filterable fields (see {@code @Criteria}) are limited to the
 * 5 most useful for survey administration: {@code code}, {@code title},
 * {@code status}, {@code startDate}, {@code endDate}.
 * Free-text search over the remaining fields is handled client-side by
 * {@code SurveyView.matchesSearch(...)}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_SURVEY,
        uniqueConstraints = @UniqueConstraint(name = SchemaUcConstantName.UC_SURVEY_CODE,
                columnNames = SchemaColumnConstantName.C_CODE))
public class Survey extends AuditableEntity<Long>
        implements ITenantAssignable, ICodeAssignable,
        IStatusAssignable<IEnumSurveyStatus.Types> {

    @Id
    @SequenceGenerator(name = "survey_seq_generator", sequenceName = "survey_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "survey_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    //@Convert(converter = LowerCaseConverter.class)
    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE,
            length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_TITLE, nullable = false, length = 200)
    private String title;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION,
            length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS,
            length = IEnumSurveyStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumSurveyStatus.Types status;

    @ElementCollection
    @CollectionTable(name = SchemaTableConstantName.T_SURVEY_TARGET_PROFILES,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_SURVEY))
    @Column(name = SchemaColumnConstantName.C_TARGET_PROFILE, length = 20)
    private List<String> targetProfiles;

    @Criteria
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = SchemaColumnConstantName.C_START_DATE)
    private LocalDateTime startDate;

    @Criteria
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = SchemaColumnConstantName.C_END_DATE)
    private LocalDateTime endDate;

    @Column(name = SchemaColumnConstantName.C_TOTAL_RESPONSES)
    private Integer totalResponses;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = SchemaColumnConstantName.C_SURVEY,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_QUESTION_REF_SURVEY))
    private List<Question> questions = new ArrayList<>();
}