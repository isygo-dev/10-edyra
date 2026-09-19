package eu.isygoit.dto.data;

import eu.isygoit.dto.common.DayTimeSlot;
import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.experimental.SuperBuilder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TimetableSlotDto extends AuditableIdAssignableDto<Long>
        implements DayTimeSlot<LocalTime, IEnumTimeSlotStatus.Types> {

    private Long id;
    private String title;
    private String description;
    private String owner;
    private String location;

    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;

    private IEnumTimeSlotStatus.Types status;

    /* ==================================================================
     * Parent refs — all codifiable → business codes (String)
     * ================================================================== */

    /**
     * Write-side of the {@code timetable} link — business code of the
     * {@link eu.isygoit.model.TimeTable} (codifiable).
     * <p>
     * Example: {@code "TT-2026-6A"}.
     */
    private String timetable;

    /**
     * Write-side of the {@code subject} link — business code of the
     * {@link eu.isygoit.model.Subject} (codifiable).
     * <p>
     * Example: {@code "MATH-G10"}.
     */
    private String subject;

    /**
     * Write-side of the {@code teacher} link — business code of the
     * {@link eu.isygoit.model.Teacher} (codifiable).
     * <p>
     * Example: {@code "TCH-2024-00087"}.
     */
    private String teacher;

    /**
     * Write-side of the {@code room} link — business code of the
     * {@link eu.isygoit.model.Room} (codifiable).
     * <p>
     * Example: {@code "ROOM-A101"}.
     */
    private String room;

    // Calculé pour l'affichage
    public int getDurationMinutes() {
        if (startTime == null || endTime == null) return 0;
        return (int) java.time.Duration.between(startTime, endTime).toMinutes();
    }
}