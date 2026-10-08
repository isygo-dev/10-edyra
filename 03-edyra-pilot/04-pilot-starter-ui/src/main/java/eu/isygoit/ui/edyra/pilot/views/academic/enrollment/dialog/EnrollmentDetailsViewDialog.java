package eu.isygoit.ui.edyra.pilot.views.academic.enrollment.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.AssignmentDto;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.PaymentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;

import java.time.format.DateTimeFormatter;

public class EnrollmentDetailsViewDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final EnrollmentDto dto;

    public EnrollmentDetailsViewDialog(EnrollmentDto dto) {
        super(I18n.t("enrollment.dialog.details.title",
                dto.getStudentName() != null ? dto.getStudentName() : "N/A"));
        this.dto = dto;
        setWidth("700px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private void buildContent() {
        // ─── Identification ──────────────────────────────────────────────
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("enrollment.field.student"),
                dto.getStudentName() != null ? dto.getStudentName() : "N/A");
        addFieldToGrid(idGrid, VaadinIcon.CODE, "Student code",
                dto.getStudent() == null ? "-" : dto.getStudent());
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR, I18n.t("enrollment.field.school.year"),
                dto.getSchoolYear() != null ? dto.getSchoolYear() : "N/A");
        if (dto.getRegistrationDate() != null) {
            addFieldToGrid(idGrid, VaadinIcon.CALENDAR, I18n.t("enrollment.field.registration.date"),
                    dto.getRegistrationDate().format(DATE_FORMATTER));
        }
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(idGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("enrollment.field.status"),
                dto.getStatus(), "enrollment.status");
        addTab(I18n.t("enrollment.dialog.details.section.identification"),
                createSection(I18n.t("enrollment.dialog.details.section.identification"), idGrid));

        // ─── Coordonnées ──────────────────────────────────────────────────
        Div contactGrid = createDetailGrid();
        if (dto.getContactPhone() != null && !dto.getContactPhone().isBlank()) {
            addFieldToGrid(contactGrid, VaadinIcon.PHONE, I18n.t("enrollment.field.contact.phone"), dto.getContactPhone());
        }
        if (dto.getContactEmail() != null && !dto.getContactEmail().isBlank()) {
            addFieldToGrid(contactGrid, VaadinIcon.ENVELOPE, I18n.t("enrollment.field.contact.email"), dto.getContactEmail());
        }
        if (dto.getAddress() != null && !dto.getAddress().isBlank()) {
            addFieldToGrid(contactGrid, VaadinIcon.HOME, I18n.t("enrollment.field.address"), dto.getAddress());
        }
        if (dto.getEmergencyContact() != null && !dto.getEmergencyContact().isBlank()) {
            addFieldToGrid(contactGrid, VaadinIcon.WARNING, I18n.t("enrollment.field.emergency.contact"), dto.getEmergencyContact());
        }
        if (dto.getMedicalInfo() != null && !dto.getMedicalInfo().isBlank()) {
            addFieldToGrid(contactGrid, VaadinIcon.HEART, I18n.t("enrollment.field.medical.info"), dto.getMedicalInfo());
        }
        if (contactGrid.getChildren().findAny().isEmpty()) {
            Div empty = new Div();
            empty.setText(I18n.t("enrollment.dialog.details.no.contact"));
            empty.addClassName("empty-state-description");
            contactGrid.add(empty);
        }
        addTab(I18n.t("enrollment.dialog.details.section.contact"),
                createSection(I18n.t("enrollment.dialog.details.section.contact"), contactGrid));

        // ─── Informations scolaires antérieures ──────────────────────────
        Div previousGrid = createDetailGrid();
        if (dto.getPreviousSchool() != null && !dto.getPreviousSchool().isBlank()) {
            addFieldToGrid(previousGrid, VaadinIcon.INSTITUTION, I18n.t("enrollment.field.previous.school"), dto.getPreviousSchool());
        }
        if (dto.getPreviousClass() != null && !dto.getPreviousClass().isBlank()) {
            addFieldToGrid(previousGrid, VaadinIcon.BOOK, I18n.t("enrollment.field.previous.class"), dto.getPreviousClass());
        }
        if (dto.getIsRepeating() != null) {
            addFieldToGrid(previousGrid, VaadinIcon.REFRESH, I18n.t("enrollment.field.is.repeating"),
                    dto.getIsRepeating() ? I18n.t("enrollment.card.yes") : I18n.t("enrollment.card.no"));
        }
        if (previousGrid.getChildren().findAny().isEmpty()) {
            Div empty = new Div();
            empty.setText(I18n.t("enrollment.dialog.details.no.previous"));
            empty.addClassName("empty-state-description");
            previousGrid.add(empty);
        }
        addTab(I18n.t("enrollment.dialog.details.section.previous"),
                createSection(I18n.t("enrollment.dialog.details.section.previous"), previousGrid));

        // ─── Affectations ──────────────────────────────────────────────────
        if (dto.getAssignments() != null && !dto.getAssignments().isEmpty()) {
            Div assignGrid = createDetailGrid();
            for (AssignmentDto a : dto.getAssignments()) {
                // Prefer resolved name, fall back to the business code
                String className = a.getSchoolClassName() != null && !a.getSchoolClassName().isBlank()
                        ? a.getSchoolClassName()
                        : (a.getSchoolClass() != null ? a.getSchoolClass() : "N/A");

                String dates = a.getAssignmentDate() != null
                        ? a.getAssignmentDate().format(DATE_FORMATTER)
                        + (a.getEndDate() != null ? " → " + a.getEndDate().format(DATE_FORMATTER) : " (actif)")
                        : "N/A";

                HorizontalLayout assignmentValue = new HorizontalLayout();
                assignmentValue.setAlignItems(FlexComponent.Alignment.CENTER);
                assignmentValue.setSpacing(true);
                assignmentValue.add(new Span(dates));
                if (a.getStatus() != null) {
                    assignmentValue.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                            a.getStatus(), "enrollment.assignment.status"));
                }
                assignGrid.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.detailField(
                        VaadinIcon.INSTITUTION, className, assignmentValue));
                addFieldToGrid(assignGrid, VaadinIcon.TAG, "Enrollment",
                        a.getEnrollment() == null ? "-" : String.valueOf(a.getEnrollment()));
                addFieldToGrid(assignGrid, VaadinIcon.CODE, "School class code",
                        a.getSchoolClass() == null ? "-" : a.getSchoolClass());
                addFieldToGrid(assignGrid, VaadinIcon.USER, "School class name",
                        a.getSchoolClassName() == null ? "-" : a.getSchoolClassName());
                addFieldToGrid(assignGrid, VaadinIcon.CALENDAR, "Assignment date",
                        a.getAssignmentDate() == null ? "-" : a.getAssignmentDate().format(DATE_FORMATTER));
                addFieldToGrid(assignGrid, VaadinIcon.CALENDAR, "End date",
                        a.getEndDate() == null ? "-" : a.getEndDate().format(DATE_FORMATTER));
                addFieldToGrid(assignGrid, VaadinIcon.USER, "Created by",
                        a.getCreatedBy() == null ? "-" : a.getCreatedBy());
                addFieldToGrid(assignGrid, VaadinIcon.CALENDAR, "Created at",
                        a.getCreateDate() == null ? "-" : a.getCreateDate().format(
                                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
                addFieldToGrid(assignGrid, VaadinIcon.USER, "Updated by",
                        a.getUpdatedBy() == null ? "-" : a.getUpdatedBy());
                addFieldToGrid(assignGrid, VaadinIcon.CALENDAR, "Updated at",
                        a.getUpdateDate() == null ? "-" : a.getUpdateDate().format(
                                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            }
            addTab(I18n.t("enrollment.dialog.details.section.assignments"),
                    createSection(I18n.t("enrollment.dialog.details.section.assignments"), assignGrid));
        }

        // ─── Paiements ──────────────────────────────────────────────────────
        if (dto.getPayments() != null && !dto.getPayments().isEmpty()) {
            Div paymentGrid = createDetailGrid();
            double total = 0;
            for (PaymentDto p : dto.getPayments()) {
                if (p.getAmount() != null) total += p.getAmount();
                String info = String.format("%.2f €%s",
                        p.getAmount() != null ? p.getAmount() : 0.0,
                        p.getPaymentDate() != null ? " le " + p.getPaymentDate().format(DATE_FORMATTER) : "");
                HorizontalLayout paymentValue = new HorizontalLayout();
                paymentValue.setAlignItems(FlexComponent.Alignment.CENTER);
                paymentValue.setSpacing(true);
                paymentValue.add(new Span(p.getReference() != null ? p.getReference() : ""));
                if (p.getPaymentMethod() != null) {
                    paymentValue.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                            p.getPaymentMethod(), "enrollment.payment.method"));
                }
                paymentGrid.add(eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.detailField(
                        VaadinIcon.CREDIT_CARD, info, paymentValue));
                addFieldToGrid(paymentGrid, VaadinIcon.CODE, "Payment code",
                        p.getCode() == null ? "-" : p.getCode());
                addFieldToGrid(paymentGrid, VaadinIcon.TAG, "Enrollment",
                        p.getEnrollment() == null ? "-" : String.valueOf(p.getEnrollment()));
                addFieldToGrid(paymentGrid, VaadinIcon.MONEY, "Amount",
                        p.getAmount() == null ? "-" : String.format("%.2f €", p.getAmount()));
                addFieldToGrid(paymentGrid, VaadinIcon.CALENDAR, "Payment date",
                        p.getPaymentDate() == null ? "-" : p.getPaymentDate().format(DATE_FORMATTER));
                addFieldToGrid(paymentGrid, VaadinIcon.TAG, "Reference",
                        p.getReference() == null ? "-" : p.getReference());
                addFieldToGrid(paymentGrid, VaadinIcon.FILE_TEXT, "Notes",
                        p.getNotes() == null ? "-" : p.getNotes());
                addFieldToGrid(paymentGrid, VaadinIcon.USER, "Created by",
                        p.getCreatedBy() == null ? "-" : p.getCreatedBy());
                addFieldToGrid(paymentGrid, VaadinIcon.CALENDAR, "Created at",
                        p.getCreateDate() == null ? "-" : p.getCreateDate().format(
                                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
                addFieldToGrid(paymentGrid, VaadinIcon.USER, "Updated by",
                        p.getUpdatedBy() == null ? "-" : p.getUpdatedBy());
                addFieldToGrid(paymentGrid, VaadinIcon.CALENDAR, "Updated at",
                        p.getUpdateDate() == null ? "-" : p.getUpdateDate().format(
                                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            }
            addFieldToGrid(paymentGrid, VaadinIcon.MONEY, I18n.t("enrollment.field.total.paid"),
                    String.format("%.2f €", total));
            addTab(I18n.t("enrollment.dialog.details.section.payments"),
                    createSection(I18n.t("enrollment.dialog.details.section.payments"), paymentGrid));
        }

        // ─── Notes ──────────────────────────────────────────────────────────
        if (dto.getNotes() != null && !dto.getNotes().isBlank()) {
            Div notesGrid = createDetailGrid();
            addFieldToGrid(notesGrid, VaadinIcon.FILE_TEXT, I18n.t("enrollment.field.notes"), dto.getNotes());
            addTab(I18n.t("enrollment.dialog.details.section.notes"),
                    createSection(I18n.t("enrollment.dialog.details.section.notes"), notesGrid));
        }

        Div auditGrid = createDetailGrid();
        addFieldToGrid(auditGrid, VaadinIcon.USER, "Created by",
                dto.getCreatedBy() == null ? "-" : dto.getCreatedBy());
        addFieldToGrid(auditGrid, VaadinIcon.CALENDAR, "Created at",
                dto.getCreateDate() == null ? "-" : dto.getCreateDate().format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        addFieldToGrid(auditGrid, VaadinIcon.USER, "Updated by",
                dto.getUpdatedBy() == null ? "-" : dto.getUpdatedBy());
        addFieldToGrid(auditGrid, VaadinIcon.CALENDAR, "Updated at",
                dto.getUpdateDate() == null ? "-" : dto.getUpdateDate().format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        addTab("Audit", createSection("Audit", auditGrid));
    }
}