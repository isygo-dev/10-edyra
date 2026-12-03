package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_TIME_TABLE_PLAN_RUN,
        uniqueConstraints = {
                @UniqueConstraint(name = SchemaUcConstantName.UC_TIME_TABLE_PLAN_RUN_TENANT_CLIENT_REF,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_PLAN_CLIENT_REF}),
                @UniqueConstraint(name = SchemaUcConstantName.UC_TIME_TABLE_PLAN_RUN_TENANT_JOB_ID,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_PLAN_JOB_ID})
        },
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_TIME_TABLE_PLAN_RUN_TENANT_YEAR,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_SCHOOL_YEAR),
                @Index(name = SchemaIndexConstantName.IDX_TIME_TABLE_PLAN_RUN_STATUS_UPDATED,
                        columnList = SchemaColumnConstantName.C_PLAN_STATUS + ","
                                + SchemaColumnConstantName.C_UPDATE_DATE)
        })
public class TimeTablePlanRun extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "timetable_plan_run_seq_generator",
            sequenceName = "timetable_plan_run_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "timetable_plan_run_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_SCHOOL_YEAR, length = SchemaConstantSize.CODE, nullable = false)
    private String schoolYear;

    @ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SCHOOL_YEAR,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TIME_TABLE_PLAN_RUN_REF_YEAR))
    private SchoolYear schoolYearRef;

    @Column(name = SchemaColumnConstantName.C_PLAN_CLIENT_REF, length = 128, nullable = false)
    private String clientRef;

    @Column(name = SchemaColumnConstantName.C_PLAN_JOB_ID, nullable = false)
    private Long planJobId;

    @Column(name = SchemaColumnConstantName.C_PLAN_STATUS, length = 24, nullable = false)
    private String status;

    @Column(name = SchemaColumnConstantName.C_PLAN_RESULT_STATUS, length = 24)
    private String resultStatus;

    // the explanation of a Plan answer (what is in conflict and how to fix it) is longer than a sentence
    @Column(name = SchemaColumnConstantName.C_PLAN_MESSAGE, columnDefinition = "text")
    private String message;

    @Column(name = SchemaColumnConstantName.C_GENERATED_TIMETABLE_COUNT, nullable = false)
    @Builder.Default
    private Integer generatedTimetableCount = 0;

    @Column(name = SchemaColumnConstantName.C_PLAN_APPLIED_AT)
    private Instant appliedAt;

    @Column(name = SchemaColumnConstantName.C_PLAN_STARTED_AT)
    private Instant startedAt;

    @Column(name = SchemaColumnConstantName.C_PLAN_FINISHED_AT)
    private Instant finishedAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = SchemaColumnConstantName.C_PLAN_PROGRESS_JSON, columnDefinition = "jsonb")
    private Map<String, Object> progressJson;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = SchemaColumnConstantName.C_PLAN_METRICS_JSON, columnDefinition = "jsonb")
    private Map<String, Object> planMetricsJson;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = SchemaColumnConstantName.C_PLAN_UNPLANNED_JSON, columnDefinition = "jsonb")
    private List<Map<String, Object>> unplannedJson;

    @Column(name = SchemaColumnConstantName.C_PLAN_OBJECTIVE)
    private Double objective;

    @ColumnDefault("false")
    @Column(name = SchemaColumnConstantName.C_PLAN_RESULT_AVAILABLE, nullable = false)
    @Builder.Default
    private boolean resultAvailable = false;

    @Column(name = SchemaColumnConstantName.C_PLAN_PROFILE, length = 64)
    private String profile;

    @ColumnDefault("'FULL'")
    @Column(name = SchemaColumnConstantName.C_PLAN_MODE, length = 16, nullable = false)
    private String mode;

    @Column(name = SchemaColumnConstantName.C_PLAN_SCENARIO_ID, length = 128)
    private String scenarioId;

    @Column(name = SchemaColumnConstantName.C_PLAN_PARENT_RUN_ID)
    private Long parentRunId;

    /**
     * Parameters the school chose for this run, kept so the screen and the messages sent after the calculation can
     * repeat exactly what was submitted (null on runs created before they were recorded).
     */
    @Column(name = SchemaColumnConstantName.C_PLAN_MAX_TIME_SECONDS)
    private Integer maxTimeSeconds;

    @Column(name = SchemaColumnConstantName.C_PLAN_GENERATION_LEVEL)
    private Integer generationLevel;

    @Column(name = SchemaColumnConstantName.C_PLAN_UNLIMITED_TIME)
    private Boolean unlimitedTime;

    @Column(name = SchemaColumnConstantName.C_PLAN_REPRODUCIBLE)
    private Boolean reproducible;
}
