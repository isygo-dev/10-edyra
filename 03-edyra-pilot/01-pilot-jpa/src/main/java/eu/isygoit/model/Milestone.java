package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import eu.isygoit.annotation.Criteria;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_MILESTONE,
        indexes = @Index(name = SchemaIndexConstantName.IDX_MILESTONE_PROJECT, columnList = SchemaColumnConstantName.C_PROJECT))
public class Milestone extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "milestone_seq_generator", sequenceName = "milestone_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "milestone_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    /**
     * Write-side of the {@code project} link: the foreign key id.
     */
    @Column(name = SchemaColumnConstantName.C_PROJECT)
    private String project;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_PROJECT,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_MILESTONE_REF_PROJECT))
    private Project projectRef;

    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 200)
    private String name;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_DUE_DATE)
    private LocalDate dueDate;

    @Builder.Default
    @ColumnDefault("'false'")
    @Column(name = SchemaColumnConstantName.C_COMPLETED, nullable = false)
    private Boolean completed = false;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION)
    private String description;
}