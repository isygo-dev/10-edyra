package eu.isygoit.model;

import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class RoomAvailabilityPeriod {

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_DAY_OF_WEEK, nullable = false)
    private DayOfWeek dayOfWeek;

    @Column(name = SchemaColumnConstantName.C_START_TIME, nullable = false)
    private LocalTime startTime;

    @Column(name = SchemaColumnConstantName.C_END_TIME, nullable = false)
    private LocalTime endTime;

    @Column(name = SchemaColumnConstantName.C_START_DATE)
    private LocalDate validFrom;

    @Column(name = SchemaColumnConstantName.C_END_DATE)
    private LocalDate validUntil;

    @Column(name = SchemaColumnConstantName.C_SCHOOL_YEAR, length = SchemaConstantSize.CODE)
    private String schoolYear;

    public RoomAvailabilityPeriod(DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime,
                                  LocalDate validFrom, LocalDate validUntil) {
        this(dayOfWeek, startTime, endTime, validFrom, validUntil, null);
    }
}
