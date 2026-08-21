package eu.isygoit.ui.edyra.pilot.views.resource.schoolclass.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

public class SchoolClassDetailsViewDialog extends DetailsViewDialog {

    private final SchoolClassDto dto;

    public SchoolClassDetailsViewDialog(SchoolClassDto dto) {
        super(I18n.t("school.class.dialog.details.title", dto.getName()));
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

        // ─── Section Identification ──────────────────────────────────────────
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.USER_CARD, I18n.t("school.class.field.id"), String.valueOf(dto.getId()));
        addFieldToGrid(idGrid, VaadinIcon.TAG, I18n.t("school.class.field.name"), dto.getName());
        addFieldToGrid(idGrid, VaadinIcon.LEVEL_UP, I18n.t("school.class.field.level"), dto.getLevel());
        addFieldToGrid(idGrid, VaadinIcon.CALENDAR, I18n.t("school.class.field.school.year"), dto.getSchoolYear());
        addFieldToGrid(idGrid, VaadinIcon.GRID, I18n.t("school.class.field.section"), dto.getSection());
        content.add(createSection(I18n.t("school.class.dialog.details.section.identification"), idGrid));

        // ─── Section Organisation ────────────────────────────────────────────
        Div orgGrid = createDetailGrid();
        addFieldToGrid(orgGrid, VaadinIcon.USERS, I18n.t("school.class.field.max.students"),
                String.valueOf(dto.getMaxStudents()));
        addFieldToGrid(orgGrid, VaadinIcon.USERS, I18n.t("school.class.field.student.count"),
                dto.getStudentCount() != null ? String.valueOf(dto.getStudentCount()) : "0");
        addFieldToGrid(orgGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("school.class.field.status"),
                dto.getStatus() != null ? dto.getStatus().name() : "N/A");
        content.add(createSection(I18n.t("school.class.dialog.details.section.organization"), orgGrid));

        // ─── Section Description ─────────────────────────────────────────────
        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            Div descGrid = createDetailGrid();
            addFieldToGrid(descGrid, VaadinIcon.FILE_TEXT, I18n.t("school.class.field.description"),
                    dto.getDescription());
            content.add(createSection(I18n.t("school.class.dialog.details.section.description"), descGrid));
        }

        add(content);
    }
}