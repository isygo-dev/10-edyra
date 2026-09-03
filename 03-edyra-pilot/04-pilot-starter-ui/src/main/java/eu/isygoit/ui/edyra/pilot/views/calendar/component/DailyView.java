package eu.isygoit.ui.edyra.pilot.views.calendar.component;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.CalendarService;
import eu.isygoit.ui.edyra.pilot.views.calendar.EventCard;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Daily view showing a list of events for a selected day.
 */
public class DailyView extends VerticalLayout {

    private final CalendarService service;
    private final Runnable onRefresh;
    private final VerticalLayout eventsContainer = new VerticalLayout();
    private final Div emptyState = new Div();

    public DailyView(CalendarService service, Runnable onRefresh) {
        this.service = service;
        this.onRefresh = onRefresh;
        setPadding(false);
        setSpacing(true);
        setWidthFull();

        emptyState.setText(I18n.t("calendar.day.no.events"));
        emptyState.addClassName("calendar-day-no-events");
        emptyState.setVisible(false);

        eventsContainer.setPadding(false);
        eventsContainer.setSpacing(true);
        eventsContainer.setWidthFull();

        add(eventsContainer, emptyState);
    }

    public void setDay(LocalDate date) {
        List<CalendarEventDto> events = service.findAll().stream()
                .filter(e -> e.getStartTime().toLocalDate().equals(date))
                .sorted((e1, e2) -> e1.getStartTime().compareTo(e2.getStartTime()))
                .collect(Collectors.toList());

        eventsContainer.removeAll();
        if (events.isEmpty()) {
            emptyState.setVisible(true);
            return;
        }
        emptyState.setVisible(false);

        // Header
        String header = date.format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy"));
        H3 title = new H3(header);
        title.addClassName("daily-view-header");
        eventsContainer.add(title);

        for (CalendarEventDto evt : events) {
            EventCard card = new EventCard(evt, service, onRefresh);
            eventsContainer.add(card);
        }
    }
}