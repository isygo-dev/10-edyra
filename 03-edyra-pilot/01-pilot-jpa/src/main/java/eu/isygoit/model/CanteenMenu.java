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

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_CANTEEN_MENU,
        uniqueConstraints = {
                @UniqueConstraint(name = SchemaUcConstantName.UC_CANTEEN_MENU_TENANT_CODE,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}),
                @UniqueConstraint(name = SchemaUcConstantName.UC_CANTEEN_MENU_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        })
public class CanteenMenu extends AuditableEntity<Long> implements ITenantAssignable, ICodeAssignable {

    @Id
    @SequenceGenerator(name = "canteen_menu_seq_generator", sequenceName = "canteen_menu_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "canteen_menu_seq_generator")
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
    @Column(name = SchemaColumnConstantName.C_TITLE, length = 150, nullable = false)
    private String title;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_MEAL_DATE, nullable = false)
    private LocalDate mealDate;

    @Column(name = SchemaColumnConstantName.C_MENU_DESCRIPTION, length = 2000, nullable = false)
    private String description;

    @Column(name = SchemaColumnConstantName.C_ALLERGENS, length = 500)
    private String allergens;

    @Column(name = SchemaColumnConstantName.C_PRICE, precision = 10, scale = 2, nullable = false)
    private BigDecimal price;

    @Column(name = SchemaColumnConstantName.C_CURRENCY, length = 3, nullable = false)
    private String currency;

    @Column(name = SchemaColumnConstantName.C_PUBLISHED, nullable = false)
    private boolean published;
}
