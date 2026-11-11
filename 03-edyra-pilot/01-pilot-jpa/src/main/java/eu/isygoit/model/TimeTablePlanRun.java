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
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.Instant;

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
        indexes = @Index(name = SchemaIndexConstantName.IDX_TIME_TABLE_PLAN_RUN_TENANT_YEAR,
                columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_SCHOOL_YEAR))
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

    @Column(name = SchemaColumnConstantName.C_PLAN_MESSAGE, length = 1000)
    private String message;

    @Column(name = SchemaColumnConstantName.C_GENERATED_TIMETABLE_COUNT, nullable = false)
    @Builder.Default
    private Integer generatedTimetableCount = 0;

    @Column(name = SchemaColumnConstantName.C_PLAN_APPLIED_AT)
    private Instant appliedAt;
}
