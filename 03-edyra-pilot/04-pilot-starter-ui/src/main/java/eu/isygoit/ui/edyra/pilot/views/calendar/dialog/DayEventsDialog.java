package eu.isygoit.ui.edyra.pilot.views.calendar.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.CalendarEventServiceApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.edyra.mock.CalendarMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.calendar.EventCard;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

public class DayEventsDialog extends BaseActionDialog {

    private final CalendarEventServiceApi service;
    private final LocalDate date;
    private final List<CalendarEventDto> events;
    private final Runnable onRefresh;

    private final VerticalLayout contentLayout = new VerticalLayout();

    public DayEventsDialog(CalendarEventServiceApi service,
                           LocalDate date,
                           List<CalendarEventDto> events,
                           Runnable onRefresh) {
        super(I18n.t("calendar.day.events.title",
                        date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))),
                onRefresh);
        this.service = service;
        this.date = date;
        this.events = events != null ? events : Collections.emptyList();
        this.onRefresh = onRefresh;

        setOkButtonText(I18n.t("common.close"));
        enableOkButton(true);
        enableCancelButton(false);
        setWidth("600px");
        setMaxWidth("95%");
        setResizable(true);
        buildContent();
    }

    private void buildContent() {
        contentLayout.setPadding(false);
        contentLayout.setSpacing(true);
        contentLayout.setWidthFull();

        if (events.isEmpty()) {
            Div empty = new Div();
            empty.setText(I18n.t("calendar.day.no.events"));
            empty.addClassName("calendar-day-no-events");
            contentLayout.add(empty);
        } else {
            for (CalendarEventDto evt : events) {
                EventCard card = new EventCard(evt, service, this::refreshAndClose);
                contentLayout.add(card);
            }
        }

        Button addBtn = new Button(I18n.t("calendar.add.event.button"), VaadinIcon.PLUS_CIRCLE.create());
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addBtn.addClickListener(e -> {
            close();
            new CreateEventDialog(service, date, onRefresh).open();
        });

        HorizontalLayout actions = new HorizontalLayout(addBtn);
        actions.setWidthFull();
        actions.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        contentLayout.add(actions);

        add(contentLayout);
    }

    private void refreshAndClose() {
        close();
        if (onRefresh != null) onRefresh.run();
    }

    @Override
    protected boolean onOk() {
        close();
        return true;
    }
}