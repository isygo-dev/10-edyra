package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumGroupStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaIndexConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDate;

/**
 * A group of prospects approached together (a school, an association, a company...), e.g. for a visit day.
 * Its members are the {@link AdmissionProspect} rows pointing to it through {@code groupId}.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@DynamicUpdate
@Entity
@Table(
        name = SchemaTableConstantName.T_ADMISSION_PROSPECT_GROUP,
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_ADMISSION_PROSPECT_GROUP_TENANT_STATUS,
                        columnList = SchemaColumnConstantName.C_TENANT + ","
                                + SchemaColumnConstantName.C_STATUS),
                @Index(name = SchemaIndexConstantName.IDX_ADMISSION_PROSPECT_GROUP_TENANT_SOURCE_CAMPAIGN,
                        columnList = SchemaColumnConstantName.C_TENANT + ","
                                + SchemaColumnConstantName.C_SOURCE + ","
                                + SchemaColumnConstantName.C_CAMPAIGN)
        })
public class AdmissionProspectGroup extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @EqualsAndHashCode.Include
    @SequenceGenerator(name = "admission_prospect_group_seq_generator",
            sequenceName = "admission_prospect_group_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE,
            generator = "admission_prospect_group_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Criteria(1)
    @Column(name = SchemaColumnConstantName.C_GROUP_NAME, length = 150, nullable = false)
    private String groupName;

    @Criteria(2)
    @Column(name = SchemaColumnConstantName.C_ORGANIZATION_NAME, length = 150)
    private String organizationName;

    @Criteria(3)
    @Column(name = SchemaColumnConstantName.C_COHORT, length = 50, nullable = false)
    private String cohort;

    @Criteria(4)
    @Column(name = SchemaColumnConstantName.C_SOURCE, length = 100, nullable = false)
    private String source;

    @Criteria(5)
    @Column(name = SchemaColumnConstantName.C_CAMPAIGN, length = 100, nullable = false)
    private String campaign;

    @Criteria(7)
    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_INQUIRY_DATE, nullable = false)
    private LocalDate inquiryDate;

    @Criteria(8)
    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_VISIT_DATE)
    private LocalDate visitDate;

    @Criteria(9)
    @Column(name = SchemaColumnConstantName.C_EXPECTED_SIZE)
    private Integer expectedSize;

    @Criteria(10)
    @Column(name = SchemaColumnConstantName.C_COORDINATOR_NAME, length = 120)
    private String coordinatorName;

    @Column(name = SchemaColumnConstantName.C_COORDINATOR_EMAIL, length = 160)
    private String coordinatorEmail;

    @Column(name = SchemaColumnConstantName.C_COORDINATOR_PHONE, length = 30)
    private String coordinatorPhone;

    /**
     * Business code of the {@link Staff} member in charge of the group.
     */
    @Criteria(11)
    @Column(name = SchemaColumnConstantName.C_OWNER, length = SchemaConstantSize.CODE)
    private String owner;

    @Criteria(6)
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = 20, nullable = false)
    @Builder.Default
    private IEnumGroupStatus.Types status = IEnumGroupStatus.Types.NEW;

    @Column(name = SchemaColumnConstantName.C_NOTES, length = 2000)
    private String notes;
}
