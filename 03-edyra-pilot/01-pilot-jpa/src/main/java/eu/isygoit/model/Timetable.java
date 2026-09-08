package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumTimetableStatus;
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
import java.util.ArrayList;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_TIMETABLE,
        indexes = @Index(name = SchemaIndexConstantName.IDX_TIMETABLE_CLASS, columnList = SchemaColumnConstantName.C_CLASS_ID))
public class Timetable extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "timetable_seq", sequenceName = "timetable_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "timetable_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 100)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_CLASS_ID,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TIMETABLE_REF_CLASS))
    private SchoolClass schoolClass;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_START_DATE)
    private LocalDate startDate;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_END_DATE)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumTimetableStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumTimetableStatus.Types status;

    @OneToMany(mappedBy = "timetable", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TimetableSlot> slots = new ArrayList<>();
}