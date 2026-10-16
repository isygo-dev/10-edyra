package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumParentSelection;
import eu.isygoit.enums.IEnumParentSituation;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import eu.isygoit.annotation.Criteria;
import org.hibernate.annotations.DynamicUpdate;

/**
 * Family unit attached to a {@link Student}.
 * <p>
 * References the two reference parents (father and mother), the parental
 * situation, and the responsibility selections used for billing, messaging,
 * and legal contacts.
 * <p>
 * The association with {@link Student} is <b>unidirectional</b>: the foreign
 * key {@code STUDENT_ID} is declared on {@link Student#getParents()} via
 * {@code @JoinColumn}. This class therefore has no back-reference to
 * {@code Student}.
 * <p>
 * A {@link Parent} is a first-class entity so it can receive messages and be
 * granted platform access via {@link Parent#getAccountCode()}.
 * <p>
 * Responsibility flags use {@link IEnumParentSelection} so a single column
 * expresses "which of father / mother / both / none" for each concern.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(
        name = SchemaTableConstantName.T_STUDENT_PARENT_LINK,
        uniqueConstraints = @UniqueConstraint(
                name = SchemaUcConstantName.UC_STUDENT_PARENT_LINK,
                columnNames = {
                        SchemaColumnConstantName.C_STUDENT,
                        SchemaColumnConstantName.C_FATHER,
                        SchemaColumnConstantName.C_MOTHER
                }
        ),
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_SPL_STUDENT,
                        columnList = SchemaColumnConstantName.C_STUDENT),
                @Index(name = SchemaIndexConstantName.IDX_SPL_FATHER,
                        columnList = SchemaColumnConstantName.C_FATHER),
                @Index(name = SchemaIndexConstantName.IDX_SPL_MOTHER,
                        columnList = SchemaColumnConstantName.C_MOTHER)
        }
)
public class StudentParentLink extends AuditableEntity<Long>
        implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "student_parent_link_seq_generator",
            sequenceName = "student_parent_link_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "student_parent_link_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    /* ==================================================================
     * Father — write side holds the Parent business code
     * ================================================================== */

    /**
     * Write-side of the {@code father} link: the business code of the
     * {@link Parent}. {@code Parent} implements {@code ICodeAssignable}, so
     * the FK targets its {@code C_CODE} column.
     * <p>
     * {@code null} in single-mother cases.
     * <p>
     * Example: {@code "PRT-2024-00012"}.
     */
    @Column(name = SchemaColumnConstantName.C_FATHER, length = SchemaConstantSize.CODE)
    private String father;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = SchemaColumnConstantName.C_FATHER,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_LINK_REF_FATHER)
    )
    private Parent fatherRef;

    /* ==================================================================
     * Mother — write side holds the Parent business code
     * ================================================================== */

    /**
     * Write-side of the {@code mother} link: the business code of the
     * {@link Parent}.
     * <p>
     * {@code null} in single-father cases.
     * <p>
     * Example: {@code "PRT-2024-00013"}.
     */
    @Column(name = SchemaColumnConstantName.C_MOTHER, length = SchemaConstantSize.CODE)
    private String mother;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = SchemaColumnConstantName.C_MOTHER,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_LINK_REF_MOTHER)
    )
    private Parent motherRef;

    /* ==================================================================
     * Family situation
     * ================================================================== */

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_PARENT_SITUATION,
            length = IEnumParentSituation.STR_ENUM_SIZE)
    private IEnumParentSituation.Types situation;

    /* ==================================================================
     * Responsibility selections — one enum per concern
     * ================================================================== */

    @ColumnDefault("'NONE'")
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_PARENT_PRIMARY_CONTACT, length = IEnumParentSelection.STR_ENUM_SIZE)
    private IEnumParentSelection.Types primaryContact;

    @ColumnDefault("'NONE'")
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_PARENT_FINANCIAL_RESPONSIBLE,
            length = IEnumParentSelection.STR_ENUM_SIZE)
    private IEnumParentSelection.Types financialResponsible;

    @ColumnDefault("'NONE'")
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_PARENT_LEGAL_GUARDIAN,
            length = IEnumParentSelection.STR_ENUM_SIZE)
    private IEnumParentSelection.Types legalGuardian;

    @ColumnDefault("'NONE'")
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_PARENT_EMERGENCY_CONTACT,
            length = IEnumParentSelection.STR_ENUM_SIZE)
    private IEnumParentSelection.Types emergencyContact;

    /* ==================================================================
     * Notes
     * ================================================================== */

    @Column(name = SchemaColumnConstantName.C_NOTES, length = 1000)
    private String notes;
}