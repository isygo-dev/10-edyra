package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumTimetableStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_TIME_TABLE,
        uniqueConstraints = @UniqueConstraint(name = SchemaUcConstantName.UC_TIME_TABLE_CODE,
                columnNames = SchemaColumnConstantName.C_CODE),
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_TIME_TABLE_CLASS,
                        columnList = SchemaColumnConstantName.C_SCHOOL_CLASS),
                @Index(name = SchemaIndexConstantName.IDX_TIME_TABLE_PLAN_RUN_ID,
                        columnList = SchemaColumnConstantName.C_TIMETABLE_PLAN_RUN)
        })
public class TimeTable extends AuditableEntity<Long> implements ITenantAssignable, ICodeAssignable,
        IStatusAssignable<IEnumTimetableStatus.Types> {

    @Id
    @SequenceGenerator(name = "timetable_seq_generator", sequenceName = "timetable_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "timetable_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    //@Convert(converter = LowerCaseConverter.class)
    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE, length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 100)
    private String name;

    /**
     * Write-side of the {@code schoolClass} link: the foreign key id.
     */
    @Column(name = SchemaColumnConstantName.C_SCHOOL_CLASS)
    private String schoolClass;

    @Column(name = SchemaColumnConstantName.C_TIMETABLE_PLAN_RUN)
    private Long planningRunId;

    @Column(name = SchemaColumnConstantName.C_PLAN_SCENARIO_ID, length = 128)
    private String scenarioId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = SchemaColumnConstantName.C_QUALITY_JSON, columnDefinition = "jsonb")
    private Map<String, Object> qualityJson;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_TIMETABLE_PLAN_RUN,
            referencedColumnName = SchemaColumnConstantName.C_ID,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TIME_TABLE_REF_PLAN_RUN))
    private TimeTablePlanRun planningRunRef;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SCHOOL_CLASS,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TIME_TABLE_REF_CLASS))
    private SchoolClass schoolClassRef;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_START_DATE)
    private LocalDate startDate;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_END_DATE)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumTimetableStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumTimetableStatus.Types status;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = SchemaColumnConstantName.C_TIME_TABLE,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TIME_TABLE_SLOT_REF_TIME_TABLE))
    private List<TimeTableSlot> slots = new ArrayList<>();
}