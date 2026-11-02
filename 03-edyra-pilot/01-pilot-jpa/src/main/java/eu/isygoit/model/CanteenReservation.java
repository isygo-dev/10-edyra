package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumCanteenReservationStatus;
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
@Table(name = SchemaTableConstantName.T_CANTEEN_RESERVATION,
        uniqueConstraints = {
                @UniqueConstraint(name = SchemaUcConstantName.UC_CANTEEN_RESERVATION_TENANT_CODE,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}),
                @UniqueConstraint(name = SchemaUcConstantName.UC_CANTEEN_RESERVATION_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        })
public class CanteenReservation extends AuditableEntity<Long>
        implements ITenantAssignable, ICodeAssignable, IStatusAssignable<IEnumCanteenReservationStatus.Types> {

    @Id
    @SequenceGenerator(name = "canteen_reservation_seq_generator",
            sequenceName = "canteen_reservation_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "canteen_reservation_seq_generator")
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
    @Column(name = SchemaColumnConstantName.C_MENU_CODE, length = SchemaConstantSize.CODE, nullable = false)
    private String menuCode;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_MEAL_DATE, nullable = false)
    private LocalDate mealDate;

    @Column(name = SchemaColumnConstantName.C_QUANTITY, nullable = false)
    private int quantity;

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_RESERVATION_STATUS,
            length = IEnumCanteenReservationStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumCanteenReservationStatus.Types status;
}
