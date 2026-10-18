package eu.isygoit.ui.edyra.pilot.views.academic.enrollment;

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
import eu.isygoit.dto.data.EnrollmentMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class EnrollmentCard extends BaseCard<EnrollmentView, Void> {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final EnrollmentMinDto enrollment;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();
    private Span titleSpan;
    private Span statusChip;

    public EnrollmentCard(EnrollmentView parentView, EnrollmentMinDto enrollment, Runnable onRefresh) {
        super(parentView, null);
        this.enrollment = enrollment;
        this.onRefresh = onRefresh;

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

        String studentName = enrollment.getStudentName() != null ? enrollment.getStudentName() : "N/A";
        String schoolYear = enrollment.getSchoolYear() != null ? enrollment.getSchoolYear() : "—";
        String displayName = studentName + " (" + schoolYear + ")";
        titleSpan = buildTitleSpan(displayName, displayName);

        statusChip = enrollment.getStatus() != null
                ? eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                enrollment.getStatus(), "enrollment.status")
                : eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel("-", "UNKNOWN");

        left.add(titleSpan, statusChip);
        return left;
    }

    /**
     * Code (registration number) as the primary line of the card, with a copy button.
     */
    @Override
    protected void buildHeader() {
        super.buildHeader();
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, enrollment.getCode());
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("enrollment.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(enrollment));

        Button editBtn = createEditButton(I18n.t("enrollment.card.edit.tooltip"), () -> parentView.openUpdateDialog(enrollment));

        Button statusBtn = createIconButton(VaadinIcon.EXCHANGE, I18n.t("enrollment.card.change.status.tooltip"));
        statusBtn.addClickListener(e -> parentView.openChangeStatusDialog(enrollment));

        Button assignBtn = createIconButton(VaadinIcon.USERS, I18n.t("enrollment.card.assign.class.tooltip"));
        assignBtn.addClickListener(e -> parentView.openAssignClassDialog(enrollment));

        Button paymentBtn = createIconButton(VaadinIcon.CREDIT_CARD, I18n.t("enrollment.card.add.payment.tooltip"));
        paymentBtn.addClickListener(e -> parentView.openAddPaymentDialog(enrollment));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("enrollment.card.delete.tooltip"));
        deleteBtn.addClickListener(e -> parentView.deleteEnrollment(enrollment));

        return List.of(detailsBtn, editBtn, statusBtn, assignBtn, paymentBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // registration number: the enrollment's own code, assigned by the backend
        if (enrollment.getRegistrationNumber() != null) {
            bodyContainer.add(createIconRow(VaadinIcon.TAG, I18n.t("enrollment.card.registration.number"),
                    enrollment.getRegistrationNumber()));
        }

        // Date d'inscription
        if (enrollment.getRegistrationDate() != null) {
            bodyContainer.add(createIconRow(VaadinIcon.CALENDAR, I18n.t("enrollment.card.registration.date"),
                    enrollment.getRegistrationDate().format(DATE_FORMATTER)));
        }

        // Année scolaire
        bodyContainer.add(createIconRow(VaadinIcon.CALENDAR_CLOCK, I18n.t("enrollment.card.school.year"),
                enrollment.getSchoolYear() != null ? enrollment.getSchoolYear() : "N/A"));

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
        valueSpan.addClassName("edyra-academic-enrollment-enrollment-card-value-span-35f8f43");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // No specific behaviour
    }
}