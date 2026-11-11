package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomAvailabilityPeriodDto {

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
