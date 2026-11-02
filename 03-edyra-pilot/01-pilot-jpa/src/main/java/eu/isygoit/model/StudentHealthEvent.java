package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumHealthEventCategory;
import eu.isygoit.enums.IEnumHealthEventStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaTableConstantName;
import eu.isygoit.model.schema.SchemaUcConstantName;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Minimal operational student health log. This intentionally stores no diagnoses,
 * medication, clinical notes, or medical attachments.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_STUDENT_HEALTH_EVENT,
        uniqueConstraints = {
                @UniqueConstraint(name = SchemaUcConstantName.UC_STUDENT_HEALTH_EVENT_TENANT_CODE,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}),
                @UniqueConstraint(name = SchemaUcConstantName.UC_STUDENT_HEALTH_EVENT_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        })
public class StudentHealthEvent extends AuditableEntity<Long>
        implements ITenantAssignable, ICodeAssignable, IStatusAssignable<IEnumHealthEventStatus.Types> {

    @Id
    @SequenceGenerator(name = "student_health_event_seq_generator",
            sequenceName = "student_health_event_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "student_health_event_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE, length = SchemaConstantSize.CODE,
            updatable = false, nullable = false)
    private String code;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_STUDENT_CODE, length = SchemaConstantSize.CODE, nullable = false)
    private String studentCode;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_HEALTH_EVENT_AT, nullable = false)
    private LocalDateTime eventAt;

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_HEALTH_EVENT_CATEGORY,
            length = IEnumHealthEventCategory.STR_ENUM_SIZE, nullable = false)
    private IEnumHealthEventCategory.Types category;

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_HEALTH_EVENT_STATUS,
            length = IEnumHealthEventStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumHealthEventStatus.Types status;

    @Builder.Default
    @ColumnDefault("'false'")
    @Column(name = SchemaColumnConstantName.C_GUARDIAN_NOTIFIED, nullable = false)
    private Boolean guardianNotified = false;

    @Column(name = SchemaColumnConstantName.C_GUARDIAN_NOTIFIED_AT)
    private LocalDateTime guardianNotifiedAt;

    @Column(name = SchemaColumnConstantName.C_FOLLOW_UP_DATE)
    private LocalDate followUpDate;

    @Column(name = SchemaColumnConstantName.C_HANDLED_BY, length = SchemaConstantSize.CODE)
    private String handledBy;
}
