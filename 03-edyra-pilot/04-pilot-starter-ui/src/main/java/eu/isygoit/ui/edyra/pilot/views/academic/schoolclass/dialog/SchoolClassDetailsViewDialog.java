package eu.isygoit.ui.edyra.pilot.views.academic.schoolclass.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

import java.time.format.DateTimeFormatter;

public class SchoolClassDetailsViewDialog extends DetailsViewDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final SchoolClassDto dto;

    public SchoolClassDetailsViewDialog(SchoolClassDto dto) {
        super(I18n.t("school.class.dialog.details.title",
                dto.getName() != null ? dto.getName() : ""));
        this.dto = dto;
        setWidth("700px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private static String value(Object o) {
        return o == null ? "-" : String.valueOf(o);
    }

    /** Read-only level name — falls back to the business code. */
    private static String levelLabel(SchoolClassDto c) {
        SchoolLevelDto lvl = c.getSchoolLevelRef();
        if (lvl != null) {
            String name = lvl.getName() != null ? lvl.getName() : "";
            String code = lvl.getCode() != null ? lvl.getCode() : "";
            if (!name.isBlank() && !code.isBlank()) return name + " (" + code + ")";
            if (!name.isBlank()) return name;
            if (!code.isBlank()) return code;
        }
        return c.getSchoolLevel() != null ? c.getSchoolLevel() : "-";
    }

    /** Read-only school year name — falls back to the business code. */
    private static String yearLabel(SchoolClassDto c) {
        SchoolYearDto y = c.getSchoolYearRef();
        if (y != null) {
            String name = y.getName() != null ? y.getName() : "";
            String code = y.getCode() != null ? y.getCode() : "";
            if (!name.isBlank() && !code.isBlank()) return name + " (" + code + ")";
            if (!name.isBlank()) return name;
            if (!code.isBlank()) return code;
        }
        return c.getSchoolYear() != null ? c.getSchoolYear() : "-";
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        /* ── Identification ─────────────────────────────────────────── */
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.USER_CARD, I18n.t("school.class.field.id"), value(dto.getId()));
        addFieldToGrid(idGrid, VaadinIcon.TAG, I18n.t("school.class.field.name"), nz(dto.getName()));
        addFieldToGrid(idGrid, VaadinIcon.GRID, I18n.t("school.class.field.section"), nz(dto.getSection()));
        content.add(createSection(I18n.t("school.class.dialog.details.section.identification"), idGrid));

        /* ── Level ──────────────────────────────────────────────────── */
        SchoolLevelDto lvl = dto.getSchoolLevelRef();
        Div levelGrid = createDetailGrid();
        addFieldToGrid(levelGrid, VaadinIcon.LEVEL_UP, I18n.t("school.class.field.level"), levelLabel(dto));
        addFieldToGrid(levelGrid, VaadinIcon.FLAG, I18n.t("school.class.field.level.cycle"),
                lvl != null && lvl.getCycle() != null
                        ? I18n.t("school.cycle." + lvl.getCycle().name())
                        : "-");
        content.add(createSection(I18n.t("school.class.dialog.details.section.level"), levelGrid));

        /* ── School year ───────────────────────────────────────────── */
        SchoolYearDto year = dto.getSchoolYearRef();
        Div yearGrid = createDetailGrid();
        addFieldToGrid(yearGrid, VaadinIcon.CALENDAR, I18n.t("school.class.field.school.year"), yearLabel(dto));
        addFieldToGrid(yearGrid, VaadinIcon.CALENDAR, I18n.t("school.class.field.school.year.start"),
                year != null && year.getStartDate() != null ? year.getStartDate().format(DATE_FMT) : "-");
        addFieldToGrid(yearGrid, VaadinIcon.CALENDAR, I18n.t("school.class.field.school.year.end"),
                year != null && year.getEndDate() != null ? year.getEndDate().format(DATE_FMT) : "-");
        addFieldToGrid(yearGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("school.class.field.school.year.active"),
                year != null && Boolean.TRUE.equals(year.getStatus()) ? "✔" : "✘");
        content.add(createSection(I18n.t("school.class.dialog.details.section.school.year"), yearGrid));

        /* ── Organisation ──────────────────────────────────────────── */
        Div orgGrid = createDetailGrid();
        addFieldToGrid(orgGrid, VaadinIcon.USERS, I18n.t("school.class.field.max.students"), value(dto.getMaxStudents()));
        addFieldToGrid(orgGrid, VaadinIcon.USERS, I18n.t("school.class.field.student.count"),
                dto.getStudentCount() != null ? String.valueOf(dto.getStudentCount()) : "0");
        addFieldToGrid(orgGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("school.class.field.status"),
                dto.getStatus() != null
                        ? I18n.t("school.class.status." + dto.getStatus().name()) : "-");
        content.add(createSection(I18n.t("school.class.dialog.details.section.organization"), orgGrid));

        /* ── Description ──────────────────────────────────────────── */
        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            Div descGrid = createDetailGrid();
            addFieldToGrid(descGrid, VaadinIcon.FILE_TEXT, I18n.t("school.class.field.description"),
                    dto.getDescription());
            content.add(createSection(I18n.t("school.class.dialog.details.section.description"), descGrid));
        }

        add(content);
    }
}