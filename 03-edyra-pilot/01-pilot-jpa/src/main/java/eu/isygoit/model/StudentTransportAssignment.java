package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaTableConstantName;
import eu.isygoit.model.schema.SchemaUcConstantName;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_STUDENT_TRANSPORT_ASSIGNMENT,
        uniqueConstraints = {
                @UniqueConstraint(name = SchemaUcConstantName.UC_STUDENT_TRANSPORT_ASSIGNMENT_TENANT_CODE,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}),
                @UniqueConstraint(name = SchemaUcConstantName.UC_STUDENT_TRANSPORT_ASSIGNMENT_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        })
public class StudentTransportAssignment extends AuditableEntity<Long>
        implements ITenantAssignable, ICodeAssignable {

    @Id
    @SequenceGenerator(name = "student_transport_assignment_seq_generator",
            sequenceName = "student_transport_assignment_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "student_transport_assignment_seq_generator")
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
    @Column(name = SchemaColumnConstantName.C_ROUTE_CODE, length = SchemaConstantSize.CODE, nullable = false)
    private String routeCode;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_PICKUP_LOCATION, length = 255, nullable = false)
    private String pickupLocation;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_DROPOFF_LOCATION, length = 255, nullable = false)
    private String dropoffLocation;

    @Column(name = SchemaColumnConstantName.C_LATITUDE)
    private Double pickupLatitude;

    @Column(name = SchemaColumnConstantName.C_LONGITUDE)
    private Double pickupLongitude;

    @Column(name = SchemaColumnConstantName.C_ACTIVE, nullable = false)
    private boolean active;
}
