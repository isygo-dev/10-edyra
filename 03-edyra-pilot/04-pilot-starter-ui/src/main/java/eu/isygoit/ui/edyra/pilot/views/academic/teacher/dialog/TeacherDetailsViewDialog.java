package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

import java.time.format.DateTimeFormatter;

public class TeacherDetailsViewDialog extends DetailsViewDialog {

    private final TeacherDto dto;

    public TeacherDetailsViewDialog(TeacherDto dto) {
        super(I18n.t("teacher.dialog.details.title", dto.getFullName()));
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

        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.USER_CARD, I18n.t("teacher.field.id"), String.valueOf(dto.getId()));
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("teacher.field.first.name"), dto.getFirstName());
        addFieldToGrid(idGrid, VaadinIcon.USER, I18n.t("teacher.field.last.name"), dto.getLastName());
        content.add(createSection(I18n.t("teacher.dialog.details.section.identity"), idGrid));

        Div contactGrid = createDetailGrid();
        addFieldToGrid(contactGrid, VaadinIcon.ENVELOPE, I18n.t("teacher.field.email"), dto.getEmail());
        addFieldToGrid(contactGrid, VaadinIcon.PHONE, I18n.t("teacher.field.phone"), dto.getPhone());
        content.add(createSection(I18n.t("teacher.dialog.details.section.contact"), contactGrid));

        Div profGrid = createDetailGrid();
        addFieldToGrid(profGrid, VaadinIcon.SPECIALIST, I18n.t("teacher.field.specialization"), dto.getSpecialization());
        if (dto.getQualifications() != null && !dto.getQualifications().isEmpty()) {
            addFieldToGrid(profGrid, VaadinIcon.TASKS, I18n.t("teacher.field.qualifications"),
                    String.join(", ", dto.getQualifications()));
        }
        // ✅ enum → i18n label
        addFieldToGrid(profGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("teacher.field.status"),
                dto.getStatus() != null
                        ? I18n.t("teacher.status." + dto.getStatus().name().toLowerCase())
                        : "-");
        if (dto.getHireDate() != null) {
            addFieldToGrid(profGrid, VaadinIcon.CALENDAR, I18n.t("teacher.field.hire.date"),
                    dto.getHireDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        }
        content.add(createSection(I18n.t("teacher.dialog.details.section.professional"), profGrid));

        // ✅ Every teacher is backed by a staff record — show the link.
        Div staffGrid = createDetailGrid();
        String staffCode = dto.getStaff();
        addFieldToGrid(staffGrid, VaadinIcon.LINK, I18n.t("teacher.field.staff"),
                staffCode != null && !staffCode.isBlank() ? staffCode : "-");
        if (dto.getStaffRef() != null) {
            String staffName = (nvl(dto.getStaffRef().getFirstName()) + " " + nvl(dto.getStaffRef().getLastName())).trim();
            if (!staffName.isBlank()) {
                addFieldToGrid(staffGrid, VaadinIcon.USER, I18n.t("teacher.field.staff.name"), staffName);
            }
        }
        content.add(createSection(I18n.t("teacher.dialog.details.section.staff"), staffGrid));

        add(content);
    }

    private static String nvl(String s) {
        return s == null ? "" : s;
    }
}