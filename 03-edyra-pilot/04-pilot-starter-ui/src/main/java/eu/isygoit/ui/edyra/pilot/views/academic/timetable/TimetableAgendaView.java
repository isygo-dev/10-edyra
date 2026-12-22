package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.i18n.I18n;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Mobile-first, single-day agenda rendering of a weekly timetable.
 *
 * <p>Shown by CSS (see {@code _calendar.scss}) instead of the weekly grid on narrow
 * viewports: a scrollable day selector on top, then the sessions of the selected day as
 * stacked cards sorted by start time. Overlapping sessions simply stack, so nothing is
 * squeezed into unreadable columns. Vaadin UI thread only.
 */
final class TimetableAgendaView extends Div {

    private final List<DayOfWeek> days;
    private final List<String[]> palette;
    private final Consumer<TimetableSlotDto> onOpen;
    private final Consumer<TimetableSlotDto> onDelete;
    private final Consumer<DayOfWeek> onAdd;

    private final Div dayTabs = new Div();
    private final Div dayContent = new Div();

    private List<TimetableSlotDto> slots = List.of();
    private boolean editable;
    private DayOfWeek selectedDay;

    TimetableAgendaView(List<DayOfWeek> days,
                        List<String[]> palette,
                        Consumer<TimetableSlotDto> onOpen,
                        Consumer<TimetableSlotDto> onDelete,
                        Consumer<DayOfWeek> onAdd) {
        this.days = days;
        this.palette = palette;
        this.onOpen = onOpen;
        this.onDelete = onDelete;
        this.onAdd = onAdd;

        addClassName("timetable-agenda");
        dayTabs.addClassName("timetable-agenda__days");
        dayTabs.getElement().setAttribute("role", "tablist");
        dayContent.addClassName("timetable-agenda__content");
        dayContent.getElement().setAttribute("role", "tabpanel");
        dayContent.getElement().setAttribute("aria-live", "polite");
        add(dayTabs, dayContent);
    }

    private static void addMeta(Div body, VaadinIcon icon, String text) {
        if (text == null || text.isBlank()) return;
        Icon i = icon.create();
        Span meta = new Span(i, new Span(text));
        meta.addClassName("timetable-agenda__meta");
        body.add(meta);
    }

    private static String fmt(LocalTime t) {
        return t != null ? t.toString() : "";
    }

    private static String firstNonBlank(String preferred, String fallback) {
        return preferred != null && !preferred.isBlank() ? preferred : Objects.toString(fallback, "");
    }

    void setItems(List<TimetableSlotDto> items, boolean editable) {
        this.slots = items != null ? items : List.of();
        this.editable = editable;
        if (selectedDay == null || !days.contains(selectedDay)) {
            selectedDay = defaultDay();
        }
        render();
    }

    /**
     * Today if it is a displayed day, otherwise the first day that has sessions.
     */
    private DayOfWeek defaultDay() {
        DayOfWeek today = LocalDate.now().getDayOfWeek();
        if (days.contains(today)) return today;
        return days.stream()
                .filter(d -> slots.stream().anyMatch(s -> s.getDayOfWeek() == d))
                .findFirst()
                .orElse(days.isEmpty() ? null : days.get(0));
    }

    private void render() {
        renderTabs();
        renderContent();
    }

    private void renderTabs() {
        dayTabs.removeAll();
        DayOfWeek today = LocalDate.now().getDayOfWeek();
        for (DayOfWeek day : days) {
            long count = slots.stream().filter(s -> s.getDayOfWeek() == day).count();
            boolean selected = day == selectedDay;

            Button tab = new Button(shortDayLabel(day));
            tab.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            tab.addClassName("timetable-agenda__day");
            tab.setClassName("is-selected", selected);
            tab.setClassName("is-today", day == today);
            tab.getElement().setAttribute("role", "tab");
            tab.getElement().setAttribute("aria-selected", String.valueOf(selected));
            tab.getElement().setAttribute("aria-label", I18n.t("timetable.day." + day.name())
                    + " — " + I18n.t("timetable.view.summary.slots", count));
            if (count > 0) {
                Span badge = new Span(Long.toString(count));
                badge.addClassName("timetable-agenda__day-count");
                tab.getElement().appendChild(badge.getElement());
            }
            tab.addClickListener(e -> {
                selectedDay = day;
                render();
            });
            dayTabs.add(tab);
        }
    }

    private String shortDayLabel(DayOfWeek day) {
        String full = I18n.t("timetable.day." + day.name());
        // Keep latin labels compact ("Mon", "Lun"); leave other scripts untouched.
        return full.length() > 3 && Character.isLetter(full.charAt(0))
                && Character.UnicodeBlock.of(full.charAt(0)) == Character.UnicodeBlock.BASIC_LATIN
                ? full.substring(0, 3) : full;
    }

    private void renderContent() {
        dayContent.removeAll();
        if (selectedDay == null) return;

        List<TimetableSlotDto> daySlots = slots.stream()
                .filter(s -> s.getDayOfWeek() == selectedDay)
                .sorted(Comparator
                        .comparing(TimetableSlotDto::getStartTime, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(TimetableSlotDto::getEndTime, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        Span heading = new Span(I18n.t("timetable.day." + selectedDay.name()));
        heading.addClassName("timetable-agenda__heading");
        dayContent.add(heading);

        if (daySlots.isEmpty()) {
            Div empty = new Div(new Icon(VaadinIcon.CALENDAR_O),
                    new Span(I18n.t("timetable.view.agenda.empty")));
            empty.addClassName("timetable-agenda__empty");
            dayContent.add(empty);
        } else {
            daySlots.forEach(slot -> dayContent.add(card(slot)));
        }

        if (editable && onAdd != null) {
            Button add = new Button(I18n.t("timetable.view.create.slot"), new Icon(VaadinIcon.PLUS));
            add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            add.addClassName("timetable-agenda__add");
            add.addClickListener(e -> onAdd.accept(selectedDay));
            dayContent.add(add);
        }
    }

    private Div card(TimetableSlotDto slot) {
        Div card = new Div();
        card.addClassName("timetable-agenda__card");

        Object key = slot.getSubject() != null ? slot.getSubject() : slot.getDescription();
        String[] colors = palette.get(key != null ? Math.floorMod(key.hashCode(), palette.size()) : 0);
        card.getStyle().set("--slot-bg", colors[0]);
        card.getStyle().set("--slot-accent", colors[1]);

        Div time = new Div(new Span(fmt(slot.getStartTime())), new Span(fmt(slot.getEndTime())));
        time.addClassName("timetable-agenda__time");

        Div body = new Div();
        body.addClassName("timetable-agenda__body");
        Span title = new Span(TimetableSlotDisplay.subjectTitle(slot));
        title.addClassName("timetable-agenda__title");
        body.add(title);

        addMeta(body, VaadinIcon.MAP_MARKER, firstNonBlank(slot.getLocation(), slot.getRoom()));
        addMeta(body, VaadinIcon.USER, firstNonBlank(slot.getOwner(), slot.getTeacher()));
        if (slot.getWeekPattern() != null && !"DEFAULT".equalsIgnoreCase(slot.getWeekPattern())) {
            addMeta(body, VaadinIcon.REFRESH,
                    I18n.t("timetable.planning.profile.weekPattern." + slot.getWeekPattern()));
        }
        card.add(time, body);

        if (editable) {
            if (onOpen != null) {
                card.addClassName("is-clickable");
                card.getElement().setAttribute("role", "button");
                card.getElement().setAttribute("tabindex", "0");
                card.addClickListener(e -> onOpen.accept(slot));
                card.getElement().addEventListener("keydown", e -> onOpen.accept(slot))
                        .setFilter("event.target === event.currentTarget && (event.key === 'Enter' || event.key === ' ')");
            }
            if (onDelete != null) {
                Button delete = new Button(new Icon(VaadinIcon.TRASH));
                delete.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR,
                        ButtonVariant.LUMO_ICON);
                delete.addClassName("timetable-agenda__delete");
                delete.getElement().setAttribute("aria-label", I18n.t("calendar.grid.delete"));
                delete.addClickListener(e -> onDelete.accept(slot));
                // Don't also trigger the card's own click (open/edit).
                delete.getElement().executeJs("this.addEventListener('click', e => e.stopPropagation())");
                card.add(delete);
            }
        }
        return card;
    }
}
