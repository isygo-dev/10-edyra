package eu.isygoit.ui.edyra.pilot.views.academic.enrollment.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import eu.isygoit.dto.data.AssignmentDto;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.PaymentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Read-only view of an {@link EnrollmentDto}: every DTO field except {@code id}
 * (never displayed) is shown, grouped in tabs. The enrollment has no {@code code}.
 * Payments and assignments are listed when present.
 */
public class EnrollmentDetailsViewDialog extends PilotDetailsDialog {

    private final EnrollmentDto dto;

    public EnrollmentDetailsViewDialog(EnrollmentDto dto) {
        super(I18n.t("enrollment.dialog.details.title", dash(dto.getStudentName())));
        this.dto = dto;
        applyWidth(PilotDialogLayout.WIDTH_L);
        buildContent();
    }

    private static String amount(double value) {
        return I18n.t("enrollment.details.amount.format", String.format("%.2f", value));
    }

    /* ══════════════════════════════════════════════════════════════
     * Enrollment tabs
     * ══════════════════════════════════════════════════════════════ */

    private static String date(LocalDate value) {
        return value == null ? "-" : BidiLtr.wrap(LocaleAwareDateFormat.format(value));
    }

    private static String dateTime(LocalDateTime value) {
        return value == null ? "-" : BidiLtr.wrap(LocaleAwareDateFormat.format(value));
    }

    private static String yesNo(Boolean value) {
        if (value == null) return "-";
        return value ? I18n.t("common.yes") : I18n.t("common.no");
    }

    /* ══════════════════════════════════════════════════════════════
     * Assignments
     * ══════════════════════════════════════════════════════════════ */

    private void buildContent() {
        addIdentificationTab();
        addContactTab();
        addPreviousTab();
        if (dto.getAssignments() != null && !dto.getAssignments().isEmpty()) {
            addAssignmentsTab();
        }
        if (dto.getPayments() != null && !dto.getPayments().isEmpty()) {
            addPaymentsTab();
        }
        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }

    /* ══════════════════════════════════════════════════════════════
     * Payments
     * ══════════════════════════════════════════════════════════════ */

    private void addIdentificationTab() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("enrollment.field.student"), dash(dto.getStudentName()));
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("enrollment.field.student.code"), dash(dto.getStudent()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("enrollment.field.school.year"),
                dash(dto.getSchoolYear()));
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("enrollment.field.registration.number"),
                dash(dto.getRegistrationNumber()), true);
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("enrollment.field.registration.date"),
                date(dto.getRegistrationDate()));
        PilotEnumTag.addDetailField(grid, VaadinIcon.CHECK_CIRCLE, I18n.t("enrollment.field.status"),
                dto.getStatus(), "enrollment.status");
        addFieldToGrid(grid, VaadinIcon.FILE_TEXT, I18n.t("enrollment.field.notes"), dash(dto.getNotes()));
        addTab(I18n.t("enrollment.dialog.details.section.identification"),
                createSection(I18n.t("enrollment.dialog.details.section.identification"), grid));
    }

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    private void addContactTab() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.PHONE, I18n.t("enrollment.field.contact.phone"),
                dash(PhoneField.forDisplay(dto.getContactPhone())));
        addFieldToGrid(grid, VaadinIcon.ENVELOPE, I18n.t("enrollment.field.contact.email"),
                dash(dto.getContactEmail()));
        addFieldToGrid(grid, VaadinIcon.HOME, I18n.t("enrollment.field.address"), dash(dto.getAddress()));
        addFieldToGrid(grid, VaadinIcon.WARNING, I18n.t("enrollment.field.emergency.contact"),
                dash(dto.getEmergencyContact()));
        addFieldToGrid(grid, VaadinIcon.HEART, I18n.t("enrollment.field.medical.info"),
                dash(dto.getMedicalInfo()));
        addTab(I18n.t("enrollment.dialog.details.section.contact"),
                createSection(I18n.t("enrollment.dialog.details.section.contact"), grid));
    }

    private void addPreviousTab() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.INSTITUTION, I18n.t("enrollment.field.previous.school"),
                dash(dto.getPreviousSchool()));
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("enrollment.field.previous.class"),
                dash(dto.getPreviousClass()));
        addFieldToGrid(grid, VaadinIcon.REFRESH, I18n.t("enrollment.field.is.repeating"),
                yesNo(dto.getIsRepeating()));
        addTab(I18n.t("enrollment.dialog.details.section.previous"),
                createSection(I18n.t("enrollment.dialog.details.section.previous"), grid));
    }

    private void addAssignmentsTab() {
        Div grid = createDetailGrid();
        for (AssignmentDto a : dto.getAssignments()) {
            // Prefer the resolved name, fall back to the business code
            String className = a.getSchoolClassName() != null && !a.getSchoolClassName().isBlank()
                    ? a.getSchoolClassName()
                    : dash(a.getSchoolClass());

            String period = a.getAssignmentDate() == null
                    ? "-"
                    : a.getEndDate() != null
                    ? BidiLtr.wrap(LocaleAwareDateFormat.format(a.getAssignmentDate())) + " → " + BidiLtr.wrap(LocaleAwareDateFormat.format(a.getEndDate()))
                    : I18n.t("enrollment.details.assignment.active", BidiLtr.wrap(LocaleAwareDateFormat.format(a.getAssignmentDate())));

            HorizontalLayout value = new HorizontalLayout();
            value.setAlignItems(FlexComponent.Alignment.CENTER);
            value.setSpacing(true);
            value.add(new Span(period));
            if (a.getStatus() != null) {
                value.add(PilotEnumTag.of(a.getStatus(), "enrollment.assignment.status"));
            }
            grid.add(PilotEnumTag.detailField(VaadinIcon.INSTITUTION, className, value));

            addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("enrollment.field.class.code"), dash(a.getSchoolClass()));
            addFieldToGrid(grid, VaadinIcon.USER, I18n.t("enrollment.field.class"), dash(a.getSchoolClassName()));
            addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("enrollment.field.assignment.date"),
                    date(a.getAssignmentDate()));
            addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("enrollment.field.assignment.end.date"),
                    date(a.getEndDate()));
            addItemAudit(grid, a.getCreatedBy(), a.getCreateDate(), a.getUpdatedBy(), a.getUpdateDate());
        }
        addTab(I18n.t("enrollment.dialog.details.section.assignments"),
                createSection(I18n.t("enrollment.dialog.details.section.assignments"), grid));
    }

    private void addPaymentsTab() {
        Div grid = createDetailGrid();
        double total = 0;
        for (PaymentDto p : dto.getPayments()) {
            if (p.getAmount() != null) total += p.getAmount();

            String amount = amount(p.getAmount() != null ? p.getAmount() : 0.0);
            String info = p.getPaymentDate() != null
                    ? I18n.t("enrollment.details.payment.on", amount, BidiLtr.wrap(LocaleAwareDateFormat.format(p.getPaymentDate())))
                    : amount;

            HorizontalLayout value = new HorizontalLayout();
            value.setAlignItems(FlexComponent.Alignment.CENTER);
            value.setSpacing(true);
            value.add(new Span(p.getReference() != null ? p.getReference() : ""));
            if (p.getPaymentMethod() != null) {
                value.add(PilotEnumTag.of(p.getPaymentMethod(), "enrollment.payment.method"));
            }
            grid.add(PilotEnumTag.detailField(VaadinIcon.CREDIT_CARD, info, value));

            addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("enrollment.field.payment.code"), dash(p.getCode()));
            addFieldToGrid(grid, VaadinIcon.MONEY, I18n.t("enrollment.field.amount"),
                    p.getAmount() == null ? "-" : amount(p.getAmount()));
            addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("enrollment.field.payment.date"),
                    date(p.getPaymentDate()));
            addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("enrollment.field.payment.reference"),
                    dash(p.getReference()));
            addFieldToGrid(grid, VaadinIcon.FILE_TEXT, I18n.t("enrollment.field.notes"), dash(p.getNotes()));
            addItemAudit(grid, p.getCreatedBy(), p.getCreateDate(), p.getUpdatedBy(), p.getUpdateDate());
        }
        addFieldToGrid(grid, VaadinIcon.MONEY, I18n.t("enrollment.field.total.paid"), amount(total));
        addTab(I18n.t("enrollment.dialog.details.section.payments"),
                createSection(I18n.t("enrollment.dialog.details.section.payments"), grid));
    }

    /**
     * Audit lines of a nested item (assignment / payment), shown under the item.
     */
    private void addItemAudit(Div grid, String createdBy, LocalDateTime createDate,
                              String updatedBy, LocalDateTime updateDate) {
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("common.audit.createdBy"), dash(createdBy));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("common.audit.createdAt"), dateTime(createDate));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("common.audit.updatedBy"), dash(updatedBy));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("common.audit.updatedAt"), dateTime(updateDate));
    }
}
