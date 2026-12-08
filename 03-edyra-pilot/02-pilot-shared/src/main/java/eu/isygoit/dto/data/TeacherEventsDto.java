package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Calendar events owned by a teacher over {@code [from, to]} (both included), earliest first.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherEventsDto {

    private LocalDate from;
    private LocalDate to;
    private List<TeacherEventDto> events;
    private LocalDateTime generatedAt;
}
