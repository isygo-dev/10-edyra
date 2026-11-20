package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaTableConstantName;
import eu.isygoit.model.schema.SchemaUcConstantName;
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
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_RETENTION_POLICY,
        uniqueConstraints = {
                @UniqueConstraint(name = SchemaUcConstantName.UC_RETENTION_POLICY_TENANT_CODE,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}),
                @UniqueConstraint(name = SchemaUcConstantName.UC_RETENTION_POLICY_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        })
public class RetentionPolicy extends AuditableEntity<Long>
        implements ITenantAssignable,
        ICodeAssignable,
        IStatusAssignable<IEnumEnabledBinaryStatus.Types> {

    @Id
    @SequenceGenerator(name = "retention_policy_seq_generator", sequenceName = "retention_policy_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "retention_policy_seq_generator")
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

    @Column(name = SchemaColumnConstantName.C_DATA_CATEGORY, length = 50)
    private String dataCategory;

    @Column(name = SchemaColumnConstantName.C_RETENTION_YEARS)
    private Integer retentionYears;

    @Builder.Default
    @ColumnDefault("'false'")
    @Column(name = SchemaColumnConstantName.C_AUTO_PURGE, nullable = false)
    private Boolean autoPurge = false;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = SchemaColumnConstantName.C_NOTES)
    private String notes;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_EFFECTIVE_DATE)
    private LocalDate effectiveDate;

    @Builder.Default
    @ColumnDefault("'ENABLED'")
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, nullable = false)
    private IEnumEnabledBinaryStatus.Types status = IEnumEnabledBinaryStatus.Types.ENABLED;
}