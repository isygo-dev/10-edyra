package eu.isygoit.dto.data;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Projection « détail » de {@link eu.isygoit.model.CalendarEvent}.
 *
 * <p>Étend {@link CalendarEventMinDto} avec les champs utilisés par la vue
 * détaillée et par les formulaires Create / Update :
 * description, récurrence, lien de visioconférence, motif d'annulation et
 * liste des participants.</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class CalendarEventDto extends CalendarEventMinDto {

    // ── Récurrence ───────────────────────────────────────────────────────
    private String recurrenceRule;
    private LocalDateTime recurrenceEnd;

    // ── Visioconférence ──────────────────────────────────────────────────
    private String videoConferenceUrl;

    // ── Annulation (portée par status = CANCELLED) ───────────────────────
    private String cancellationReason;

    // ── Participants ─────────────────────────────────────────────────────
    private List<String> participants;

    // ── Pièces jointes (aligné sur IMultiFileEntity côté modèle) ─────────
    private List<CalendarEventLinkedFileDto> additionalFiles;
}