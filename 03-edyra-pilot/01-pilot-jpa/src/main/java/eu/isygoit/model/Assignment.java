package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumAssignmentStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_ASSIGNMENT,
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_ASSIGNMENT_ENROLLMENT, columnList = SchemaColumnConstantName.C_ENROLLMENT_ID),
                @Index(name = SchemaIndexConstantName.IDX_ASSIGNMENT_CLASS, columnList = SchemaColumnConstantName.C_CLASS_ID)
        })
public class Assignment extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "assignment_seq", sequenceName = "assignment_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "assignment_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_ENROLLMENT_ID,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ASSIGNMENT_REF_ENROLLMENT))
    private Enrollment enrollment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_CLASS_ID,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ASSIGNMENT_REF_CLASS))
    private SchoolClass schoolClass;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_ASSIGNMENT_DATE)
    private LocalDate assignmentDate;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_END_DATE)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumAssignmentStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumAssignmentStatus.Types status;
}