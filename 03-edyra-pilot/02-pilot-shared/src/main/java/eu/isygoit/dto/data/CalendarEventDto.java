package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class CalendarEventDto extends CalendarEventMinDto {

    private String color;
    private List<String> participants;
    private List<String> reminders;
    private List<String> documents;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}