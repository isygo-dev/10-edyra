package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * A dated exception to a recurring timetable calendar.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_SCHOOL_CALENDAR_EXCEPTION,
        indexes = @Index(name = SchemaIndexConstantName.IDX_CAL_EXCEPTION_YEAR_DATE,
                columnList = SchemaColumnConstantName.C_TENANT + ","
                        + SchemaColumnConstantName.C_SCHOOL_YEAR + ","
                        + SchemaColumnConstantName.C_EXCEPTION_DATE))
public class SchoolCalendarException extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "school_calendar_exception_seq_generator",
            sequenceName = "school_calendar_exception_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "school_calendar_exception_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @NotBlank
    @Column(name = SchemaColumnConstantName.C_SCHOOL_YEAR,
            length = SchemaConstantSize.CODE, nullable = false)
    private String schoolYear;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SCHOOL_YEAR,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_CAL_EXCEPTION_REF_YEAR))
    private SchoolYear schoolYearRef;

    @Column(name = SchemaColumnConstantName.C_SITE, length = SchemaConstantSize.CODE)
    private String site;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SITE,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_CAL_EXCEPTION_REF_SITE))
    private SchoolSite siteRef;

    @NotNull
    @Column(name = SchemaColumnConstantName.C_EXCEPTION_DATE, nullable = false)
    private LocalDate exceptionDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CALENDAR_EXCEPTION_TYPE, nullable = false, length = 24)
    private Type type;

    @Column(name = SchemaColumnConstantName.C_START_TIME)
    private LocalTime startTime;

    @Column(name = SchemaColumnConstantName.C_END_TIME)
    private LocalTime endTime;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @AssertTrue(message = "timed calendar exceptions require a valid start and end time")
    public boolean isTimeRangeValid() {
        if (type == null) {
            return false;
        }
        if (type == Type.SPECIAL_HOURS || type == Type.PARTIAL_CLOSURE) {
            return startTime != null && endTime != null && startTime.isBefore(endTime);
        }
        return startTime == null && endTime == null;
    }

    public enum Type {
        HOLIDAY,
        SCHOOL_CLOSED,
        SPECIAL_HOURS,
        PARTIAL_CLOSURE
    }
}
