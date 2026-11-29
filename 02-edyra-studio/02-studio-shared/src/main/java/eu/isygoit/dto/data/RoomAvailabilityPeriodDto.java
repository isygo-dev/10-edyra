package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class RoomAvailabilityPeriodDto extends AuditableDto {

    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private LocalDate validFrom;
    private LocalDate validUntil;
    private String schoolYear;

    public RoomAvailabilityPeriodDto(DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime,
                                     LocalDate validFrom, LocalDate validUntil) {
        this(dayOfWeek, startTime, endTime, validFrom, validUntil, null);
    }
}
