package eu.isygoit.ui.edyra.studio.views.schoollife.health;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.StudentHealthEventMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCodeAssignableCard;
import eu.isygoit.ui.edyra.studio.views.common.StudioCardIcons;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.util.List;

final class StudentHealthEventCard extends BaseCodeAssignableCard<HealthView, Void, StudentHealthEventMinDto> {

    private final StudentHealthEventMinDto item;
    private final VerticalLayout body = new VerticalLayout();

    StudentHealthEventCard(HealthView parent, StudentHealthEventMinDto item) {
        super(parent, null, item);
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
        return "school-life-record-card";
    }

    @Override
    protected Component buildTitle() {
        return new Span(item.getStudentCode() == null ? "" : item.getStudentCode());
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button details = StudioCardIcons.eye(createDetailsButton(
                I18n.t("health.details"), () -> parentView.viewDetails(item)));
        Button edit = createEditButton(I18n.t("health.edit"), () -> parentView.edit(item));
        Button delete = createDeleteButton(I18n.t("health.delete"),
                () -> parentView.delete(item));
        return List.of(details, edit, delete);
    }

    @Override
    protected void buildBodyRows() {
        body.removeAll();
        body.add(row(VaadinIcon.CALENDAR, item.getEventAt() == null ? "" : item.getEventAt().toString()));
        if (item.getCategory() != null) {
            body.add(StudioEnumTag.of(item.getCategory(), "health.category"));
        }
        if (item.getStatus() != null) {
            footerStatusTag = StudioEnumTag.of(item.getStatus(), "health.status");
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
    protected String codeOf(StudentHealthEventMinDto object) {
        return object.getCode();
    }
}
