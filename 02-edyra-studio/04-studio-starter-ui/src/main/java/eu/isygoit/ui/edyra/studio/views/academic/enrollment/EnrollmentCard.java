package eu.isygoit.ui.edyra.studio.views.academic.enrollment;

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
import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCodeAssignableCard;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;

import java.util.List;

public class EnrollmentCard extends BaseCodeAssignableCard<EnrollmentView, Void, EnrollmentMinDto> {

    private final EnrollmentMinDto enrollment;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();
    private Span titleSpan;

    public EnrollmentCard(EnrollmentView parentView, EnrollmentMinDto enrollment, Runnable onRefresh) {
        super(parentView, null, enrollment);
        this.enrollment = enrollment;
        this.onRefresh = onRefresh;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(true);
        bodyContainer.setWidthFull();
        bodyContainer.addClassName("card__body");
        add(bodyContainer);

        initCard();
        if (enrollment.getStatus() != null) {
            addClassName("status-card--" + IEnumEnrollmentStatus.tone(enrollment.getStatus()).name().toLowerCase());
        }
    }

    /**
     * Class assignment only makes sense once the place is reserved and until the enrollment is closed.
     */
    private boolean canAssignClass() {
        return enrollment.getStatus() != null && (IEnumEnrollmentStatus.CAPACITY_COMMITTED.contains(enrollment.getStatus())
                || enrollment.getStatus() == IEnumEnrollmentStatus.Types.PRE_ENROLLED);
    }

    private boolean isClosed() {
        return enrollment.getStatus() != null && IEnumEnrollmentStatus.isFinal(enrollment.getStatus());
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
        String studentCode = enrollment.getStudent() != null ? enrollment.getStudent() : "—";
        String displayName = studentName + " (" + studentCode + ")";
        titleSpan = buildTitleSpan(displayName, displayName);


        left.add(titleSpan);
        return left;
    }

    @Override
    protected String codeOf(EnrollmentMinDto object) {
        return object.getCode();
    }

    /**
     * Status shown at the left of the footer.
     */
    @Override
    protected Span buildStatusTag() {
        return enrollment.getStatus() != null
                ? eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag.of(enrollment.getStatus(), "enrollment.status")
                : eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag.ofLabel("-", "UNKNOWN");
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

        Button deleteBtn = createDeleteButton(I18n.t("enrollment.card.delete.tooltip"),
                () -> parentView.deleteEnrollment(enrollment));

        // Contextual actions: a closed enrollment is read-only and takes no class or payment.
        List<Button> actions = new java.util.ArrayList<>(List.of(detailsBtn));
        if (!isClosed()) {
            actions.add(editBtn);
        }
        if (enrollment.getStatus() == null || !IEnumEnrollmentStatus.nextStatuses(enrollment.getStatus()).isEmpty()) {
            actions.add(statusBtn);
        }
        if (canAssignClass()) {
            actions.add(assignBtn);
        }
        if (!isClosed()) {
            actions.add(paymentBtn);
        }
        Button historyBtn = createIconButton(VaadinIcon.TIME_BACKWARD, I18n.t("status.history.tooltip"));
        historyBtn.addClickListener(e -> parentView.openHistoryDialog(enrollment));
        actions.add(historyBtn);
        actions.add(deleteBtn);
        return actions;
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
                    BidiLtr.wrap(LocaleAwareDateFormat.format(enrollment.getRegistrationDate()))));
        }

        // Current class, "name (code)"; a hint when the student is not assigned yet
        String classLabel = enrollment.getSchoolClass() == null
                ? I18n.t("enrollment.card.class.none")
                : eu.isygoit.ui.edyra.studio.views.common.ClassLabel.of(enrollment.getSchoolLevelName(),
                enrollment.getSchoolClassName(), enrollment.getSchoolClass());
        bodyContainer.add(createIconRow(VaadinIcon.USERS, I18n.t("enrollment.card.class"), classLabel));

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