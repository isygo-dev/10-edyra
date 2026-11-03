package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumWellbeingFollowUpStatus;
import eu.isygoit.enums.IEnumWellbeingFollowUpType;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_WELLBEING_FOLLOW_UP,
        indexes = {
                @Index(name = "IDX_WELLBEING_FOLLOW_UP_TENANT_STUDENT",
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_STUDENT_CODE),
                @Index(name = "IDX_WELLBEING_FOLLOW_UP_TENANT_DUE",
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_DUE_DATE)
        })
public class WellbeingFollowUp extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "wellbeing_follow_up_seq_generator",
            sequenceName = "wellbeing_follow_up_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "wellbeing_follow_up_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_STUDENT_CODE, length = SchemaConstantSize.CODE, nullable = false)
    private String studentCode;

    @Column(name = SchemaColumnConstantName.C_CLASS_CODE, length = SchemaConstantSize.CODE)
    private String classCode;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_FOLLOW_UP_TYPE, length = 16, nullable = false)
    private IEnumWellbeingFollowUpType.Types type;

    @Column(name = SchemaColumnConstantName.C_PERIOD_START, nullable = false)
    private LocalDate periodStart;

    @Column(name = SchemaColumnConstantName.C_PERIOD_END, nullable = false)
    private LocalDate periodEnd;

    @Column(name = SchemaColumnConstantName.C_OCCURRENCE_COUNT, nullable = false)
    private Integer occurrenceCount;

    @Column(name = SchemaColumnConstantName.C_RESPONSIBLE, length = 150, nullable = false)
    private String responsible;

    @Column(name = SchemaColumnConstantName.C_DUE_DATE, nullable = false)
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_FOLLOW_UP_STATUS, length = 16, nullable = false)
    @Builder.Default
    private IEnumWellbeingFollowUpStatus.Types status = IEnumWellbeingFollowUpStatus.Types.OPEN;

    @Column(name = SchemaColumnConstantName.C_RESOLUTION_NOTES, length = 1000)
    private String resolutionNotes;

    @Column(name = SchemaColumnConstantName.C_RESOLVED_AT)
    private LocalDateTime resolvedAt;
}
