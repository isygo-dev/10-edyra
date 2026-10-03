package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumProjectStatus;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaFkConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_PROJECT)
public class Project extends AuditableEntity<Long> implements ITenantAssignable, ICodeAssignable ,
        IStatusAssignable<IEnumProjectStatus.Types> {

    @Id
    @SequenceGenerator(name = "project_seq_generator", sequenceName = "project_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "project_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    //@Convert(converter = LowerCaseConverter.class)
    @Column(name = SchemaColumnConstantName.C_CODE, length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 200)
    private String name;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_START_DATE)
    private LocalDate startDate;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_END_DATE)
    private LocalDate endDate;

    @Column(name = SchemaColumnConstantName.C_BUDGET)
    private Double budget;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumProjectStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumProjectStatus.Types status;

    @Builder.Default
    @ColumnDefault("0")
    @Column(name = SchemaColumnConstantName.C_PROGRESS, nullable = false)
    private Integer progress = 0;

    @Column(name = SchemaColumnConstantName.C_RESPONSIBLE, length = 100)
    private String responsible;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = SchemaColumnConstantName.C_PROJECT,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_MILESTONE_REF_PROJECT))
    private List<Milestone> milestones = new ArrayList<>();
}