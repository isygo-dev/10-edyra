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

    /**
     * Write-side of the {@code schoolClass} link: the foreign key id.
     */
    @Column(name = SchemaColumnConstantName.C_CLASS_ID)
    private Long classId;

    /**
     * Read-only navigation to the full {@link SchoolClass} entity, mapped to
     * the same column as {@link #classId}.
     * <p>
     * Marked {@code insertable = false, updatable = false} so Hibernate does
     * not write the column twice — the write side is handled by
     * {@link #classId}.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_CLASS_ID,
            referencedColumnName = SchemaColumnConstantName.C_ID,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TIMETABLE_REF_CLASS))
    private SchoolClass classRef;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_START_DATE)
    private LocalDate startDate;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_END_DATE)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumTimetableStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumTimetableStatus.Types status;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = SchemaColumnConstantName.C_TIMETABLE_ID,
            referencedColumnName = SchemaColumnConstantName.C_ID,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TIMETABLE_SLOT_REF_TIMETABLE))
    private List<TimetableSlot> slots = new ArrayList<>();
}