package eu.isygoit.ui.edyra.pilot.views.schoollife.events;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.calendar.dialog.EventDetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge;
import eu.isygoit.ui.edyra.pilot.views.common.PilotCardIcons;

import java.util.List;

final class SchoolEventCard extends BaseCard<SchoolEventView, Void> {

    private final CalendarEventDto event;
    private final VerticalLayout body = new VerticalLayout();

    SchoolEventCard(SchoolEventView parent, CalendarEventDto event) {
        super(parent, null);
        this.event = event;
        body.setPadding(false);
        body.setSpacing(true);
        body.setWidthFull();
        body.addClassName("card__body");
        add(body);
        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card school-life-event-card";
    }

    @Override
    protected Component buildTitle() {
        return new Span(event.getTitle() == null ? "" : event.getTitle());
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button details = PilotCardIcons.eye(createDetailsButton(
                I18n.t("calendar.details.tooltip"), () -> new EventDetailsViewDialog(event).open()));
        Button edit = createEditButton(I18n.t("calendar.edit.tooltip"), () -> parentView.edit(event));
        Button delete = createIconButton(VaadinIcon.TRASH, I18n.t("calendar.delete.tooltip"));
        delete.addClickListener(click -> parentView.delete(event));
        return List.of(details, edit, delete);
    }

    @Override
    protected void buildBodyRows() {
        body.removeAll();
        body.add(row(VaadinIcon.CALENDAR, event.getStartTime() == null ? "" : event.getStartTime().toString()));
        body.add(row(VaadinIcon.MAP_MARKER, event.getLocation()));
        if (event.getOwner() != null && !event.getOwner().isBlank()) {
            body.add(row(VaadinIcon.USER, event.getOwner()));
        }
    }

    private Component row(VaadinIcon icon, String value) {
        HorizontalLayout row = new HorizontalLayout(icon.create(), new Span(value == null ? "" : value));
        row.setPadding(false);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("school-life-event-card__row");
        return row;
    }

    @Override
    protected void buildHeader() {
        super.buildHeader();
        PilotCodeBadge.prepend(headerLeft, event.getCode());
    }
}
