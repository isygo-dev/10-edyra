package eu.isygoit.ui.edyra.pilot.views.academic.student.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

import java.time.format.DateTimeFormatter;

public class StudentDetailsViewDialog extends DetailsViewDialog {

    private final StudentDto dto;

    public StudentDetailsViewDialog(StudentDto dto) {
        super(I18n.t("student.dialog.details.title", dto.getFirstName() + " " + dto.getLastName()));
        this.dto = dto;
        setWidth("600px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        // ─── Section Identité ──────────────────────────────────────────────
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.USER_CARD, I18n.t("student.field.id"), String.valueOf(dto.getId()));
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("student.field.first.name"), dto.getFirstName());
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("student.field.last.name"), dto.getLastName());
        if (dto.getBirthDate() != null) {
            addFieldToGrid(idGrid, VaadinIcon.CALENDAR, I18n.t("student.field.birth.date"),
                    dto.getBirthDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }
        content.add(createSection(I18n.t("student.dialog.details.section.identity"), idGrid));

        // ─── Section Contact ──────────────────────────────────────────────
        Div contactGrid = createDetailGrid();
        addFieldToGrid(contactGrid, VaadinIcon.ENVELOPE, I18n.t("student.field.email"), dto.getEmail());
        addFieldToGrid(contactGrid, VaadinIcon.PHONE, I18n.t("student.field.phone"), dto.getPhone());
        content.add(createSection(I18n.t("student.dialog.details.section.contact"), contactGrid));

        // ─── Section Scolarité ────────────────────────────────────────────
        Div schoolGrid = createDetailGrid();
        addFieldToGrid(schoolGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("student.field.status"), dto.getStatus().name());
        if (dto.getEnrollmentDate() != null) {
            addFieldToGrid(schoolGrid, VaadinIcon.DATE_INPUT, I18n.t("student.field.enrollment.date"),
                    dto.getEnrollmentDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }
        content.add(createSection(I18n.t("student.dialog.details.section.school"), schoolGrid));

        add(content);
    }
}