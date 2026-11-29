package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumIncidentSeverity;
import eu.isygoit.enums.IEnumIncidentStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaTableConstantName;
import eu.isygoit.model.schema.SchemaUcConstantName;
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
@Table(name = SchemaTableConstantName.T_INCIDENT,
        uniqueConstraints = {
                @UniqueConstraint(name = SchemaUcConstantName.UC_INCIDENT_TENANT_CODE,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}),
                @UniqueConstraint(name = SchemaUcConstantName.UC_INCIDENT_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        })
public class Incident extends AuditableEntity<Long> implements ITenantAssignable, ICodeAssignable,
        IStatusAssignable<IEnumIncidentStatus.Types> {

    @Id
    @SequenceGenerator(name = "incident_seq_generator", sequenceName = "incident_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "incident_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    //@Convert(converter = LowerCaseConverter.class)
    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE, length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    @Column(name = SchemaColumnConstantName.C_TITLE, nullable = false, length = 200)
    private String title;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_ISSUER, length = 100)
    private String issuer;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_SEVERITY, length = IEnumIncidentSeverity.STR_ENUM_SIZE, nullable = false)
    private IEnumIncidentSeverity.Types severity;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumIncidentStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumIncidentStatus.Types status;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = SchemaColumnConstantName.C_REPORTED_DATE, nullable = false)
    private LocalDateTime reportedDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = SchemaColumnConstantName.C_RESOLVED_DATE)
    private LocalDateTime resolvedDate;

    @Column(name = SchemaColumnConstantName.C_REPORTED_BY, length = 100)
    private String reportedBy;

    @Column(name = SchemaColumnConstantName.C_ASSIGNED_TO, length = 100)
    private String assignedTo;

    @Lob
    @Column(name = SchemaColumnConstantName.C_RESOLUTION_NOTES)
    private String resolutionNotes;
}