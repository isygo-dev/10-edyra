package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumAudienceScope;
import eu.isygoit.enums.IEnumRecipientKind;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.util.ArrayList;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_RECIPIENT_GROUP,
        uniqueConstraints = {
                @UniqueConstraint(name = SchemaUcConstantName.UC_RECIPIENT_GROUP_TENANT_CODE,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}),
                @UniqueConstraint(name = SchemaUcConstantName.UC_RECIPIENT_GROUP_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        })
public class RecipientGroup extends AuditableEntity<Long>
        implements ITenantAssignable, ICodeAssignable {

    @Id
    @SequenceGenerator(name = "recipient_group_seq_generator",
            sequenceName = "recipient_group_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "recipient_group_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @Criteria(1)
    @Column(name = SchemaColumnConstantName.C_CODE,
            length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    @Criteria(2)
    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 100)
    private String name;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION,
            length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Criteria(3)
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_KIND,
            nullable = false, length = IEnumRecipientKind.STR_ENUM_SIZE)
    private IEnumRecipientKind.Types kind;

    @Criteria(4)
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_SCOPE,
            nullable = false, length = IEnumAudienceScope.STR_ENUM_SIZE)
    private IEnumAudienceScope.Types scope;

    @Column(name = SchemaColumnConstantName.C_SCHOOL_YEAR, length = SchemaConstantSize.CODE)
    private String schoolYear;

    @Builder.Default
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = SchemaTableConstantName.T_RECIPIENT_GROUP_SCHOOL_LEVELS,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_RECIPIENT_GROUP,
                    referencedColumnName = SchemaColumnConstantName.C_CODE,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SCHOOL_LEVELS_REF_RECIPIENT_GROUP)))
    @Column(name = SchemaColumnConstantName.C_SCHOOL_LEVEL, length = SchemaConstantSize.CODE)
    private List<String> schoolLevels = new ArrayList<>();

    @Builder.Default
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = SchemaTableConstantName.T_RECIPIENT_GROUP_SCHOOL_CLASSES,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_RECIPIENT_GROUP,
                    referencedColumnName = SchemaColumnConstantName.C_CODE,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SCHOOL_CLASSES_REF_RECIPIENT_GROUP)))
    @Column(name = SchemaColumnConstantName.C_SCHOOL_CLASS, length = SchemaConstantSize.CODE)
    private List<String> schoolClasses = new ArrayList<>();

    @Builder.Default
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = SchemaTableConstantName.T_RECIPIENT_GROUP_EMAILS,
            joinColumns = @JoinColumn(
                    name = SchemaColumnConstantName.C_RECIPIENT_GROUP,
                    referencedColumnName = SchemaColumnConstantName.C_CODE,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_EMAILS_REF_RECIPIENT_GROUP)))
    @Column(name = SchemaColumnConstantName.C_EMAIL, length = 200)
    private List<String> emails = new ArrayList<>();
}