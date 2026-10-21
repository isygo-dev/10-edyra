package eu.isygoit.ui.edyra.pilot.views.calendar;

import eu.isygoit.dto.data.CalendarEventMinDto;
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
        if (hasText(event.getOwner())) {
            lines.add(I18n.t("calendar.tooltip.owner", event.getOwner()));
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