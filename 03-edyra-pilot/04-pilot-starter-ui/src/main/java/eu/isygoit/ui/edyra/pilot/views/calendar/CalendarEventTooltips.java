package eu.isygoit.ui.edyra.pilot.views.calendar;

import eu.isygoit.dto.data.CalendarEventMinDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Builds the multi-line tooltip shared by every calendar grid slot
 * ({@code WeeklyView}, {@code MonthlyView}, {@code DailyView}) and by
 * {@code EventCard}. Centralised so the four places cannot drift apart.
 *
 * <p>The output is plain text with {@code \n} separators, matching the
 * existing {@code Tooltip.forComponent(...).setText(...)} usage in
 * {@code EventCard}.
 *
 * <p><b>Owner display.</b> The owner line uses
 * {@link CalendarEventMinDto#getOwnerRef()} (the linked {@code Staff}
 * projection) so the tooltip shows the person's <b>full name</b> — the same
 * string rendered on {@code StaffCard} / {@code StaffView} (honorific +
 * first + last). It falls back to the raw {@link CalendarEventMinDto#getOwner()}
 * string only when {@code ownerRef} is absent (legacy events).
 */
public final class CalendarEventTooltips {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final int MAX_DESCRIPTION_CHARS = 140;

    private CalendarEventTooltips() {
    }

    public static String build(CalendarEventMinDto event) {
        if (event == null) return "";
        List<String> lines = new ArrayList<>();

        // ── Title ────────────────────────────────────────────────────
        lines.add(hasText(event.getTitle()) ? event.getTitle() : "-");

        // ── Time range ───────────────────────────────────────────────
        String time = timeRange(event);
        if (time != null) {
            lines.add(I18n.t("calendar.tooltip.time", time));
        }

        // ── All-day / recurrence markers ─────────────────────────────
        if (Boolean.TRUE.equals(event.getAllDay())) {
            lines.add(I18n.t("calendar.tooltip.allDay"));
        }
        if (Boolean.TRUE.equals(event.getRecurring())) {
            lines.add(I18n.t("calendar.tooltip.recurring"));
        }

        // ── Location / owner ────────────────────────────────────────
        if (hasText(event.getLocation())) {
            lines.add(I18n.t("calendar.tooltip.location", event.getLocation()));
        }
        if (hasText(event.getClassCode())) {
            lines.add(I18n.t("calendar.field.classCode") + ": " + event.getClassCode());
        }
        if (hasText(event.getRoomCode())) {
            lines.add(I18n.t("calendar.field.roomCode") + ": " + event.getRoomCode());
        }
        String ownerDisplay = ownerDisplayName(event);
        if (hasText(ownerDisplay)) {
            lines.add(I18n.t("calendar.tooltip.owner", ownerDisplay));
        }

        // ── Enums ────────────────────────────────────────────────────
        if (event.getCategory() != null) {
            lines.add(I18n.t("calendar.tooltip.category",
                    I18n.t("calendar.category." + event.getCategory().name())));
        }
        if (event.getStatus() != null) {
            lines.add(I18n.t("calendar.tooltip.status",
                    I18n.t("calendar.status." + event.getStatus().name())));
        }
        if (event.getPriority() != null) {
            lines.add(I18n.t("calendar.tooltip.priority",
                    I18n.t("calendar.priority." + event.getPriority().name())));
        }

        // ── Description (truncated) ──────────────────────────────────
        if (hasText(event.getDescription())) {
            lines.add(I18n.t("calendar.tooltip.description", truncate(event.getDescription())));
        }

        return String.join("\n", lines);
    }

    /**
     * Full owner display name for the tooltip.
     *
     * <p>Prefers {@link CalendarEventMinDto#getOwnerRef()} — the projection of
     * the linked {@code Staff} record — so the tooltip shows the person's
     * <b>full name</b> (honorific + first + last), matching
     * {@code StaffView.fullName(...)}. Falls back to the raw
     * {@code owner} string (legacy events / backend that did not populate
     * {@code ownerRef}). Never returns a bare code unless nothing else is
     * available, so the tooltip does not expose internal identifiers.
     */
    public static String ownerDisplayName(CalendarEventMinDto event) {
        StaffDto ref = event.getOwnerRef();
        if (ref != null) {
            String first = ref.getFirstName() == null ? "" : ref.getFirstName().trim();
            String last = ref.getLastName() == null ? "" : ref.getLastName().trim();
            String base = (first + " " + last).trim();
            if (!base.isEmpty()) {
                String title = ref.getTitle();
                return (title != null && !title.isBlank())
                        ? title.trim() + " " + base : base;
            }
        }
        return event.getOwner();
    }

    private static String timeRange(CalendarEventMinDto event) {
        LocalDateTime start = event.getStartTime();
        LocalDateTime end = event.getEndTime();
        if (start == null && end == null) return null;
        if (start != null && end != null) {
            if (start.toLocalDate().equals(end.toLocalDate())) {
                return BidiLtr.wrap(LocaleAwareDateFormat.format(start.toLocalDate())) + " · "
                        + start.format(TIME_FMT) + " – " + end.format(TIME_FMT);
            }
            return BidiLtr.wrap(LocaleAwareDateFormat.format(start.toLocalDate())) + " " + start.format(TIME_FMT)
                    + " → " + BidiLtr.wrap(LocaleAwareDateFormat.format(end.toLocalDate())) + " " + end.format(TIME_FMT);
        }
        LocalDateTime only = start != null ? start : end;
        return BidiLtr.wrap(LocaleAwareDateFormat.format(only.toLocalDate())) + " · " + only.format(TIME_FMT);
    }

    private static String truncate(String s) {
        if (s.length() <= MAX_DESCRIPTION_CHARS) return s;
        return s.substring(0, MAX_DESCRIPTION_CHARS - 1) + "…";
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }
}