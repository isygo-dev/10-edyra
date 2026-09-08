package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumContractType;
import eu.isygoit.enums.IEnumStaffRole;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaIndexConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDate;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_STAFF,
        indexes = @Index(name = SchemaIndexConstantName.IDX_STAFF_TENANT, columnList = SchemaColumnConstantName.C_TENANT))
public class Staff extends AuditableEntity<Long> implements ITenantAssignable, ICodeAssignable {

    @Id
    @SequenceGenerator(name = "staff_seq", sequenceName = "staff_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "staff_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_CODE, nullable = false, length = 20)
    private String code;

    @Column(name = SchemaColumnConstantName.C_FIRST_NAME, nullable = false, length = 50)
    private String firstName;

    @Column(name = SchemaColumnConstantName.C_LAST_NAME, nullable = false, length = 50)
    private String lastName;

    @Column(name = SchemaColumnConstantName.C_EMAIL, length = 100)
    private String email;

    @Column(name = SchemaColumnConstantName.C_PHONE, length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_ROLE, length = IEnumStaffRole.STR_ENUM_SIZE, nullable = false)
    private IEnumStaffRole.Types role;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumStaffStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumStaffStatus.Types status;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_HIRE_DATE)
    private LocalDate hireDate;

    @Column(name = SchemaColumnConstantName.C_DEPARTMENT, length = 100)
    private String department;

    @Lob
    @Column(name = SchemaColumnConstantName.C_QUALIFICATIONS)
    private String qualifications;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CONTRACT_TYPE, length = IEnumContractType.STR_ENUM_SIZE)
    private IEnumContractType.Types contractType;

    @Column(name = SchemaColumnConstantName.C_WORKLOAD)
    private Double workload;

    @Column(name = SchemaColumnConstantName.C_REMAINING_LEAVE_DAYS)
    private Integer remainingLeaveDays;

    @ElementCollection
    @CollectionTable(name = SchemaTableConstantName.T_STAFF_TRAININGS,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_STAFF_ID))
    @Column(name = SchemaColumnConstantName.C_TRAINING, length = 200)
    private List<String> trainings;

    @Lob
    @Column(name = SchemaColumnConstantName.C_NOTES)
    private String notes;
}