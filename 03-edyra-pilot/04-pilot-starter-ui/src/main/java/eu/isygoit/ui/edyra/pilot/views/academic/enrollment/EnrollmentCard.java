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
import eu.isygoit.dto.data.AssignmentDto;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.PaymentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class EnrollmentCard extends BaseCard<EnrollmentView, Void> {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final EnrollmentDto enrollment;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();
    private Span titleSpan;
    private Span statusChip;

    public EnrollmentCard(EnrollmentView parentView, EnrollmentDto enrollment, Runnable onRefresh) {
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

        String statusName = enrollment.getStatus() != null ? enrollment.getStatus().name() : "UNKNOWN";
        String statusLabel = enrollment.getStatus() != null
                ? I18n.t("enrollment.status." + enrollment.getStatus().name().toLowerCase())
                : "-";
        statusChip = buildStatusChip(statusLabel, statusName);

        left.add(titleSpan, statusChip);
        return left;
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

        // Date d'inscription
        if (enrollment.getRegistrationDate() != null) {
            bodyContainer.add(createIconRow(VaadinIcon.CALENDAR, I18n.t("enrollment.card.registration.date"),
                    enrollment.getRegistrationDate().format(DATE_FORMATTER)));
        }

        // Année scolaire
        bodyContainer.add(createIconRow(VaadinIcon.CALENDAR_CLOCK, I18n.t("enrollment.card.school.year"),
                enrollment.getSchoolYear() != null ? enrollment.getSchoolYear() : "N/A"));

        // Affectation active — uses schoolClassName (refactored from className)
        String currentClass = I18n.t("enrollment.card.not.assigned");
        if (enrollment.getAssignments() != null) {
            Optional<AssignmentDto> activeAssignment = enrollment.getAssignments().stream()
                    .filter(a -> a.getEndDate() == null)
                    .findFirst();
            if (activeAssignment.isPresent()) {
                String className = activeAssignment.get().getSchoolClassName();
                if (className == null || className.isBlank()) {
                    className = activeAssignment.get().getSchoolClass();
                }
                currentClass = className != null ? className : currentClass;
            }
        }
        bodyContainer.add(createIconRow(VaadinIcon.INSTITUTION, I18n.t("enrollment.card.current.class"), currentClass));

        // Total payé
        double totalPaid = 0.0;
        if (enrollment.getPayments() != null) {
            totalPaid = enrollment.getPayments().stream()
                    .filter(p -> p.getAmount() != null)
                    .mapToDouble(PaymentDto::getAmount)
                    .sum();
        }
        bodyContainer.add(createIconRow(VaadinIcon.CREDIT_CARD, I18n.t("enrollment.card.total.paid"),
                String.format("%.2f €", totalPaid)));

        // Contact (si présent)
        if (enrollment.getContactPhone() != null && !enrollment.getContactPhone().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.PHONE, I18n.t("enrollment.card.contact.phone"),
                    enrollment.getContactPhone()));
        }

        // Notes (si présentes)
        if (enrollment.getNotes() != null && !enrollment.getNotes().isBlank()) {
            bodyContainer.add(createIconRow(VaadinIcon.FILE_TEXT, I18n.t("enrollment.card.notes"),
                    enrollment.getNotes()));
        }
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
        valueSpan.getStyle().set("color", "var(--lumo-primary-text-color)");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // No specific behaviour
    }
}