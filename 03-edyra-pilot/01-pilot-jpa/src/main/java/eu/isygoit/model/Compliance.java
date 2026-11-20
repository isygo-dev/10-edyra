package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumComplianceStatus;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_COMPLIANCE,
        uniqueConstraints = {
                @UniqueConstraint(name = SchemaUcConstantName.UC_COMPLIANCE_TENANT_CODE,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}),
                @UniqueConstraint(name = SchemaUcConstantName.UC_COMPLIANCE_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        })
public class Compliance extends AuditableEntity<Long> implements ITenantAssignable, ICodeAssignable,
        IStatusAssignable<IEnumComplianceStatus.Types> {

    @Id
    @SequenceGenerator(name = "compliance_seq_generator", sequenceName = "compliance_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "compliance_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    //@Convert(converter = LowerCaseConverter.class)
    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE, length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 200)
    private String name;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumComplianceStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumComplianceStatus.Types status;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_ASSESSMENT_DATE)
    private LocalDate assessmentDate;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_NEXT_ASSESSMENT_DATE)
    private LocalDate nextAssessmentDate;

    @Column(name = SchemaColumnConstantName.C_RESPONSIBLE, length = 100)
    private String responsible;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = SchemaColumnConstantName.C_NOTES)
    private String notes;
}