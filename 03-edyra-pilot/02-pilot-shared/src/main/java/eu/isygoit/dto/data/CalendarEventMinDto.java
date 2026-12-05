package eu.isygoit.dto.data;

import eu.isygoit.dto.common.DayTimeSlot;
import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.enums.IEnumEventPriority;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.DayOfWeek;
import java.time.LocalDateTime;

/**
 * Projection « liste » de {@link eu.isygoit.model.CalendarEvent}.
 *
 * <p>Ne contient que les champs nécessaires à l'affichage d'une carte ou
 * d'une ligne dans la grille du calendrier : titre, plage horaire, catégorie
 * (icône), statut (badge), priorité, couleur, lieu et organisateur.</p>
 *
 * <p>Les champs de détail (description, récurrence, visio, motif
 * d'annulation, participants) sont portés par {@link CalendarEventDto}.</p>
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class CalendarEventMinDto extends AuditableIdAssignableDto<Long>
        implements DayTimeSlot<LocalDateTime, IEnumTimeSlotStatus.Types> {

    // ── Affichage principal ──────────────────────────────────────────────
    private String code;
    private String title;
    private String description;
    private IEnumEventCategory.Types category;   // icône / couleur de fond
    private IEnumTimeSlotStatus.Types status;    // badge (SCHEDULED / CANCELLED / POSTPONED)
    private IEnumEventPriority.Types priority;   // badge optionnel / tri

    // ── Plage horaire ────────────────────────────────────────────────────
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Boolean allDay;
    private Boolean recurring;

    // ── Contexte court ───────────────────────────────────────────────────
    private String location;                     // affiché en sous-titre (tronqué)
    private String classCode;
    private String roomCode;

    private String owner;

    private StaffDto ownerRef;      // « organisé par … »

    // ── Présentation ─────────────────────────────────────────────────────
    private String color;                        // couleur de la carte / bordure

    @Override
    public DayOfWeek getDayOfWeek() {
        return getStartTime().getDayOfWeek();
    }
}