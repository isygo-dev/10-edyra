package eu.isygoit.ui.edyra.pilot.views.schoollife.attendance;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.StudentAttendanceMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.common.PilotCardIcons;
import eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;

import java.util.List;

final class StudentAttendanceCard extends BaseCard<AttendanceView, Void> {

    private final StudentAttendanceMinDto item;
    private final VerticalLayout body = new VerticalLayout();

    StudentAttendanceCard(AttendanceView parent, StudentAttendanceMinDto item) {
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
                I18n.t("attendance.details"), () -> parentView.viewDetails(item)));
        Button edit = createEditButton(I18n.t("attendance.edit"), () -> parentView.edit(item));
        Button delete = createIconButton(VaadinIcon.TRASH, I18n.t("attendance.delete"));
        delete.addClickListener(event -> parentView.delete(item));
        return List.of(details, edit, delete);
    }

    @Override
    protected void buildBodyRows() {
        body.removeAll();
        body.add(row(VaadinIcon.CALENDAR, item.getAttendanceDate() == null ? "" : item.getAttendanceDate().toString()));
        body.add(row(VaadinIcon.USERS, item.getClassCode()));
        body.add(row(VaadinIcon.CLOCK, item.getArrivalTime() == null ? "" : item.getArrivalTime().toString()));
        if (item.getStatus() != null) {
            body.add(PilotEnumTag.of(item.getStatus(), "attendance.status"));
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
