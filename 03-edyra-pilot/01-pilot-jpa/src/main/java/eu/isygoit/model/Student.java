package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumStudentStatus;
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

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_STUDENT,
        indexes = @Index(name = SchemaIndexConstantName.IDX_STUDENT_TENANT, columnList = SchemaColumnConstantName.C_TENANT))
public class Student extends AuditableEntity<Long> implements ITenantAssignable, ICodeAssignable {

    @Id
    @SequenceGenerator(name = "student_seq", sequenceName = "student_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "student_seq")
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

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_BIRTH_DATE)
    private LocalDate birthDate;

    @Column(name = SchemaColumnConstantName.C_EMAIL, length = 100)
    private String email;

    @Column(name = SchemaColumnConstantName.C_PHONE, length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumStudentStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumStudentStatus.Types status;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_ENROLLMENT_DATE)
    private LocalDate enrollmentDate;
}