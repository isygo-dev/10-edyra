package eu.isygoit.ui.edyra.pilot.views.schoollife.health;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.StudentHealthEventMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.common.PilotCardIcons;
import eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;

import java.util.List;

final class StudentHealthEventCard extends BaseCard<HealthView, Void> {

    private final StudentHealthEventMinDto item;
    private final VerticalLayout body = new VerticalLayout();

    StudentHealthEventCard(HealthView parent, StudentHealthEventMinDto item) {
        super(parent, null);
        this.item = item;
        body.setPadding(false);
        body.setSpacing(true);
        body.setWidthFull();
        body.addClassName("card__body");
        add(body);
        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card school-life-record-card";
    }

    @Override
    protected Component buildTitle() {
        return new Span(item.getStudentCode() == null ? "" : item.getStudentCode());
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button details = PilotCardIcons.eye(createDetailsButton(
                I18n.t("health.details"), () -> parentView.viewDetails(item)));
        Button edit = createEditButton(I18n.t("health.edit"), () -> parentView.edit(item));
        Button delete = createIconButton(VaadinIcon.TRASH, I18n.t("health.delete"));
        delete.addClickListener(event -> parentView.delete(item));
        return List.of(details, edit, delete);
    }

    @Override
    protected void buildBodyRows() {
        body.removeAll();
        body.add(row(VaadinIcon.CALENDAR, item.getEventAt() == null ? "" : item.getEventAt().toString()));
        if (item.getCategory() != null) {
            body.add(PilotEnumTag.of(item.getCategory(), "health.category"));
        }
        if (item.getStatus() != null) {
            body.add(PilotEnumTag.of(item.getStatus(), "health.status"));
        }
        body.add(row(VaadinIcon.PHONE, Boolean.TRUE.equals(item.getGuardianNotified())
                ? I18n.t("common.yes") : I18n.t("common.no")));
        if (item.getFollowUpDate() != null) {
            body.add(row(VaadinIcon.CLOCK, item.getFollowUpDate().toString()));
        }
    }

    private Component row(VaadinIcon icon, String value) {
        HorizontalLayout row = new HorizontalLayout(icon.create(), new Span(value == null ? "" : value));
        row.setPadding(false);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("school-life-record-card__row");
        return row;
    }

    @Override
    protected void buildHeader() {
        super.buildHeader();
        PilotCodeBadge.prepend(headerLeft, item.getCode());
    }
}
