package eu.isygoit.ui.edyra.studio.views.calendar.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.CalendarEventFacadeServiceApi;
import eu.isygoit.api.ParentServiceApi;
import eu.isygoit.api.StaffServiceApi;
import eu.isygoit.dto.data.CalendarEventMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.studio.views.calendar.EventCard;
import eu.isygoit.ui.edyra.studio.views.common.StudioActionDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

public class DayEventsDialog extends StudioActionDialog {

    private final CalendarEventFacadeServiceApi service;
    private final StaffServiceApi staffService;
    private final ParentServiceApi parentService;
    private final LocalDate date;
    private final List<CalendarEventMinDto> events;
    private final Runnable onRefresh;

    private final VerticalLayout contentLayout = new VerticalLayout();

    public DayEventsDialog(CalendarEventFacadeServiceApi service,
                           StaffServiceApi staffService,
                           ParentServiceApi parentService,
                           LocalDate date,
                           List<CalendarEventMinDto> events,
                           Runnable onRefresh) {
        super(I18n.t("calendar.day.events.title",
                        BidiLtr.wrap(LocaleAwareDateFormat.format(date))),
                onRefresh);
        this.service = service;
        this.staffService = staffService;
        this.parentService = parentService;
        this.date = date;
        this.events = events != null ? events : Collections.emptyList();
        this.onRefresh = onRefresh;

        setOkButtonText(I18n.t("common.close"));
        enableOkButton(true);
        enableCancelButton(false);
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_M);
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
            for (CalendarEventMinDto evt : events) {
                contentLayout.add(new EventCard(evt, service, staffService, parentService,
                        this::refreshAndClose));
            }
        }

        Button addBtn = new Button(I18n.t("calendar.add.event.button"),
                VaadinIcon.PLUS_CIRCLE.create());
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addBtn.addClickListener(e -> {
            close();
            new CreateEventDialog(service, date, onRefresh, staffService, parentService).open();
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