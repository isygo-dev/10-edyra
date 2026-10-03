package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumSurveyStatus;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaFkConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_SURVEY)
public class Survey extends AuditableEntity<Long> implements ITenantAssignable, ICodeAssignable ,
        IStatusAssignable<IEnumSurveyStatus.Types> {

    @Id
    @SequenceGenerator(name = "survey_seq_generator", sequenceName = "survey_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "survey_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    //@Convert(converter = LowerCaseConverter.class)
    @Column(name = SchemaColumnConstantName.C_CODE, length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    @Column(name = SchemaColumnConstantName.C_TITLE, nullable = false, length = 200)
    private String title;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumSurveyStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumSurveyStatus.Types status;

    @ElementCollection
    @CollectionTable(name = SchemaTableConstantName.T_SURVEY_TARGET_PROFILES,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_SURVEY))
    @Column(name = SchemaColumnConstantName.C_TARGET_PROFILE, length = 20)
    private List<String> targetProfiles;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = SchemaColumnConstantName.C_START_DATE)
    private LocalDateTime startDate;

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