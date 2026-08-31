package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalTime;

public interface TimeSlot {

    public DayOfWeek getDayOfWeek();
    public LocalTime getStartTime();
    public LocalTime getEndTime() ;

    public String getDescription();
}