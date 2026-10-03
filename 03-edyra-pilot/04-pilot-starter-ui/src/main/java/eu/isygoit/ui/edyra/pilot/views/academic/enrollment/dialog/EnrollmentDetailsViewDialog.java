package eu.isygoit.ui.edyra.pilot.views.academic.enrollment.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.AssignmentDto;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.PaymentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

import java.time.format.DateTimeFormatter;

public class EnrollmentDetailsViewDialog extends DetailsViewDialog {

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
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        // ─── Identification ──────────────────────────────────────────────
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("enrollment.field.student"),
                dto.getStudentName() != null ? dto.getStudentName() : "N/A");
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR, I18n.t("enrollment.field.school.year"),
                dto.getSchoolYear() != null ? dto.getSchoolYear() : "N/A");
        if (dto.getRegistrationDate() != null) {
            addFieldToGrid(idGrid, VaadinIcon.CALENDAR, I18n.t("enrollment.field.registration.date"),
                    dto.getRegistrationDate().format(DATE_FORMATTER));
        }
        addFieldToGrid(idGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("enrollment.field.status"),
                dto.getStatus() != null
                        ? I18n.t("enrollment.status." + dto.getStatus().name()) : "N/A");
        content.add(createSection(I18n.t("enrollment.dialog.details.section.identification"), idGrid));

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
        content.add(createSection(I18n.t("enrollment.dialog.details.section.contact"), contactGrid));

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
        content.add(createSection(I18n.t("enrollment.dialog.details.section.previous"), previousGrid));

        // ─── Affectations ──────────────────────────────────────────────────
        if (dto.getAssignments() != null && !dto.getAssignments().isEmpty()) {
            Div assignGrid = createDetailGrid();
            for (AssignmentDto a : dto.getAssignments()) {
                String status = a.getStatus() != null
                        ? I18n.t("enrollment.assignment.status." + a.getStatus().name()) : "";

                // Prefer resolved name, fall back to the business code
                String className = a.getSchoolClassName() != null && !a.getSchoolClassName().isBlank()
                        ? a.getSchoolClassName()
                        : (a.getSchoolClass() != null ? a.getSchoolClass() : "N/A");

                String dates = a.getAssignmentDate() != null
                        ? a.getAssignmentDate().format(DATE_FORMATTER)
                        + (a.getEndDate() != null ? " → " + a.getEndDate().format(DATE_FORMATTER) : " (actif)")
                        : "N/A";

                addFieldToGrid(assignGrid, VaadinIcon.INSTITUTION, className,
                        dates + (status.isEmpty() ? "" : " (" + status + ")"));
            }
            content.add(createSection(I18n.t("enrollment.dialog.details.section.assignments"), assignGrid));
        }

        // ─── Paiements ──────────────────────────────────────────────────────
        if (dto.getPayments() != null && !dto.getPayments().isEmpty()) {
            Div paymentGrid = createDetailGrid();
            double total = 0;
            for (PaymentDto p : dto.getPayments()) {
                if (p.getAmount() != null) total += p.getAmount();
                String info = String.format("%.2f €%s (%s)",
                        p.getAmount() != null ? p.getAmount() : 0.0,
                        p.getPaymentDate() != null ? " le " + p.getPaymentDate().format(DATE_FORMATTER) : "",
                        p.getPaymentMethod() != null
                                ? I18n.t("enrollment.payment.method." + p.getPaymentMethod().name()) : "");
                addFieldToGrid(paymentGrid, VaadinIcon.CREDIT_CARD, info,
                        p.getReference() != null ? p.getReference() : "");
            }
            addFieldToGrid(paymentGrid, VaadinIcon.MONEY, I18n.t("enrollment.field.total.paid"),
                    String.format("%.2f €", total));
            content.add(createSection(I18n.t("enrollment.dialog.details.section.payments"), paymentGrid));
        }

        // ─── Notes ──────────────────────────────────────────────────────────
        if (dto.getNotes() != null && !dto.getNotes().isBlank()) {
            Div notesGrid = createDetailGrid();
            addFieldToGrid(notesGrid, VaadinIcon.FILE_TEXT, I18n.t("enrollment.field.notes"), dto.getNotes());
            content.add(createSection(I18n.t("enrollment.dialog.details.section.notes"), notesGrid));
        }

        add(content);
    }
}