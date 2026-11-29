package eu.isygoit.ui.edyra.studio.views.schoollife.canteen.card;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.CanteenReservationMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCodeAssignableCard;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;
import eu.isygoit.ui.edyra.studio.views.schoollife.canteen.CanteenReservationsView;

import java.util.List;

public class CanteenReservationCard
        extends BaseCodeAssignableCard<CanteenReservationsView, Void, CanteenReservationMinDto> {

    private final CanteenReservationMinDto reservation;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public CanteenReservationCard(CanteenReservationsView parentView, CanteenReservationMinDto reservation) {
        super(parentView, null, reservation);
        this.reservation = reservation;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(true);
        bodyContainer.setWidthFull();
        bodyContainer.addClassName("card__body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout left = new HorizontalLayout();
        left.setAlignItems(FlexComponent.Alignment.CENTER);
        left.setSpacing(true);
        left.addClassName("card__title-row");

        String student = reservation.getStudentCode() != null ? reservation.getStudentCode() : "—";
        left.add(buildTitleSpan(student, student));
        return left;
    }

    @Override
    protected String codeOf(CanteenReservationMinDto object) {
        return object.getCode();
    }

    @Override
    protected Span buildStatusTag() {
        return reservation.getStatus() != null
                ? StudioEnumTag.of(reservation.getStatus(), "canteen.reservation.status")
                : StudioEnumTag.ofLabel("-", "UNKNOWN");
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("canteen.reservation.details"));
        detailsBtn.addClickListener(e -> parentView.viewDetails(reservation));

        Button editBtn = createEditButton(I18n.t("canteen.reservation.edit"),
                () -> parentView.edit(reservation));

        Button deleteBtn = createDeleteButton(I18n.t("canteen.reservation.delete"),
                () -> parentView.delete(reservation));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();
        if (reservation.getMealDate() != null) {
            bodyContainer.add(createIconRow(VaadinIcon.CALENDAR,
                    I18n.t("canteen.reservation.field.date"),
                    reservation.getMealDate().toString()));
        }
        if (reservation.getMenuCode() != null) {
            bodyContainer.add(createIconRow(VaadinIcon.MENU,
                    I18n.t("canteen.reservation.field.menu"),
                    reservation.getMenuCode()));
        }
        bodyContainer.add(createIconRow(VaadinIcon.CALC,
                I18n.t("canteen.reservation.field.quantity"),
                String.valueOf(reservation.getQuantity())));
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.setSize("16px");
        iconComponent.addClassName("card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName(LumoUtility.FontWeight.SEMIBOLD);
        labelSpan.addClassName(LumoUtility.FontSize.XSMALL);
        labelSpan.addClassName("card__row-label");

        Span valueSpan = new Span(value != null ? value : "");
        valueSpan.addClassName(LumoUtility.FontSize.XSMALL);
        valueSpan.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // No specific behaviour
    }
}