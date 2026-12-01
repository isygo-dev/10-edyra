package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaIndexConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = SchemaTableConstantName.T_TIME_TABLE_PUBLICATION,
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_TIME_TABLE_PUBLICATION_TENANT_CLASS,
                        columnList = SchemaColumnConstantName.C_TENANT + ","
                                + SchemaColumnConstantName.C_SCHOOL_YEAR + ","
                                + SchemaColumnConstantName.C_SCHOOL_CLASS_CODE + ","
                                + SchemaColumnConstantName.C_PUBLISHED_AT)
        })
public class TimetablePublicationRecord extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "timetable_publication_seq_generator",
            sequenceName = "timetable_publication_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "timetable_publication_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_TIMETABLE_ID, nullable = false)
    private Long timetableId;

    @Column(name = SchemaColumnConstantName.C_CODE, length = SchemaConstantSize.CODE, nullable = false)
    private String timetableCode;

    @Column(name = SchemaColumnConstantName.C_SCHOOL_CLASS_CODE, length = SchemaConstantSize.CODE, nullable = false)
    private String schoolClass;

    @Column(name = SchemaColumnConstantName.C_SCHOOL_YEAR, length = SchemaConstantSize.CODE, nullable = false)
    private String schoolYear;

    @Column(name = SchemaColumnConstantName.C_TIMETABLE_PLAN_RUN)
    private Long planRunId;

    @Column(name = SchemaColumnConstantName.C_PLAN_SCENARIO_ID, length = 128)
    private String scenarioId;

    @Column(name = SchemaColumnConstantName.C_PREVIOUS_PUBLICATION_ID)
    private Long previousPublicationId;

    @Column(name = SchemaColumnConstantName.C_PUBLISHED_AT, nullable = false)
    private Instant publishedAt;

    @Column(name = SchemaColumnConstantName.C_PUBLISHED_BY, length = 255, nullable = false)
    private String publishedBy;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = SchemaColumnConstantName.C_SNAPSHOT_JSON, columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> snapshotJson;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = SchemaColumnConstantName.C_DIFF_JSON, columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> diffJson;
}
