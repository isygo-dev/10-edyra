package eu.isygoit.ui.edyra.studio.dashboard;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.TeacherScheduleServiceApi;
import eu.isygoit.dto.data.TeacherEventDto;
import eu.isygoit.dto.data.TeacherEventsDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.AsyncCardPanel;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * The calendar events the teacher owns over the next 7 days (meetings, councils, deadlines). Read-only: the calendar
 * belongs to PILOT.
 */
class UpcomingEventsCard extends AsyncCardPanel<TeacherEventsDto> {

    static final int DAYS = 7;
    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm");

    private final TeacherScheduleServiceApi scheduleService;

    UpcomingEventsCard(TeacherScheduleServiceApi scheduleService) {
        super("edyra.studio.dashboard.events.title",
                "edyra.studio.dashboard.events.empty.title", "edyra.studio.dashboard.events.empty.message");
        this.scheduleService = scheduleService;
        addClassNames("dashboard-card", "studio-dashboard-card", "studio-dashboard-card--events");
    }

    @Override
    protected TeacherEventsDto fetch() {
        ResponseEntity<TeacherEventsDto> response = scheduleService.getMyEvents(LocalDate.now(), DAYS);
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null
                || response.getBody().getEvents() == null) {
            throw new IllegalStateException("Teacher events response was empty or unsuccessful");
        }
        return response.getBody();
    }

    @Override
    protected boolean isEmpty(TeacherEventsDto data) {
        return data.getEvents().isEmpty();
    }

    @Override
    protected LocalDateTime generatedAt(TeacherEventsDto data) {
        return data.getGeneratedAt();
    }

    @Override
    protected Component renderContent(TeacherEventsDto data) {
        VerticalLayout list = new VerticalLayout();
        list.setPadding(false);
        list.setSpacing(false);
        list.getElement().setAttribute("role", "list");
        data.getEvents().forEach(event -> list.add(row(event)));
        return list;
    }

    private Component row(TeacherEventDto event) {
        String when = LocaleAwareDateFormat.format(event.getStartTime().toLocalDate()) + " "
                + (event.isAllDay() ? I18n.t("edyra.studio.dashboard.events.allday") : event.getStartTime().format(HOUR));
        Span time = new Span(when);
        time.getStyle().set("font-weight", "600").set("min-width", "9em");

        Span title = new Span(event.getTitle());
        title.getStyle().set("font-weight", "500");
        VerticalLayout text = new VerticalLayout(title);
        text.setPadding(false);
        text.setSpacing(false);
        if (StringUtils.hasText(event.getLocation())) {
            Span location = new Span(event.getLocation());
            location.getStyle().set("color", "var(--lumo-secondary-text-color)").set("font-size", "var(--lumo-font-size-s)");
            text.add(location);
        }

        HorizontalLayout row = new HorizontalLayout(time, text);
        row.setWidthFull();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.addClassName("studio-event");
        row.getElement().setAttribute("role", "listitem");
        if (event.isRecurring()) {
            Span recurring = new Span(I18n.t("edyra.studio.dashboard.events.recurring"));
            recurring.getElement().getThemeList().add("badge contrast");
            row.add(recurring);
        }
        return row;
    }
}
