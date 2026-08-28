package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimetableDto {

    private Long id;
    private String name;
    private Long classId;
    private String className;
    private LocalDate startDate;
    private LocalDate endDate; // null si actif
    @Builder.Default
    private List<TimetableSlotDto> slots = new ArrayList<>();
    private TimetableStatus status;

    public enum TimetableStatus {
        DRAFT, ACTIVE, CLOSED, ARCHIVED
    }
}