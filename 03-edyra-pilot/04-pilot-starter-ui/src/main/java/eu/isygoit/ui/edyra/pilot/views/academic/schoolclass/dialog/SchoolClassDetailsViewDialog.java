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

/**
 * Read-only details view of a {@link SchoolClassDto}.
 * <p>
 * Nested {@link SchoolLevelDto} / {@link SchoolYearDto} references are
 * rendered through their display fields.
 */
public class SchoolClassDetailsViewDialog extends DetailsViewDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final SchoolClassDto dto;

    public SchoolClassDetailsViewDialog(SchoolClassDto dto) {
        super(I18n.t("school.class.dialog.details.title", dto.getName()));
        this.dto = dto;
        setWidth("700px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    /* ==================================================================
     * Formatting helpers
     * ================================================================== */

    private static String value(Object o) {
        return o == null ? "-" : String.valueOf(o);
    }

    private static String levelLabel(SchoolLevelDto level) {
        if (level == null) return "-";
        String name = level.getName() != null ? level.getName() : "";
        String code = level.getCode() != null ? level.getCode() : "";
        if (name.isBlank() && code.isBlank()) return "-";
        return code.isBlank() ? name : name + " (" + code + ")";
    }

    private static String yearLabel(SchoolYearDto year) {
        if (year == null) return "-";
        String name = year.getName() != null ? year.getName() : "";
        String code = year.getCode() != null ? year.getCode() : "";
        if (name.isBlank() && code.isBlank()) return "-";
        return name.isBlank() ? code : name + " (" + code + ")";
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        /* ── Identification ──────────────────────────────────────────── */
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.USER_CARD, I18n.t("school.class.field.id"),
                value(dto.getId()));
        addFieldToGrid(idGrid, VaadinIcon.TAG, I18n.t("school.class.field.name"), nz(dto.getName()));
        addFieldToGrid(idGrid, VaadinIcon.GRID, I18n.t("school.class.field.section"), nz(dto.getSection()));
        content.add(createSection(I18n.t("school.class.dialog.details.section.identification"), idGrid));

        /* ── Level ───────────────────────────────────────────────────── */
        Div levelGrid = createDetailGrid();
        addFieldToGrid(levelGrid, VaadinIcon.LEVEL_UP, I18n.t("school.class.field.level"),
                levelLabel(dto.getSchoolLevelRef()));
        addFieldToGrid(levelGrid, VaadinIcon.FLAG, I18n.t("school.class.field.level.cycle"),
                dto.getSchoolLevel() != null && dto.getSchoolLevelRef().getCycle() != null
                        ? I18n.t("school.cycle." + dto.getSchoolLevelRef().getCycle().name())
                        : "-");
        content.add(createSection(I18n.t("school.class.dialog.details.section.level"), levelGrid));

        /* ── School year ────────────────────────────────────────────── */
        Div yearGrid = createDetailGrid();
        addFieldToGrid(yearGrid, VaadinIcon.CALENDAR, I18n.t("school.class.field.school.year"),
                yearLabel(dto.getSchoolYearRef()));
        addFieldToGrid(yearGrid, VaadinIcon.CALENDAR, I18n.t("school.class.field.school.year.start"),
                dto.getSchoolYear() != null && dto.getSchoolYearRef().getStartDate() != null
                        ? dto.getSchoolYearRef().getStartDate().format(DATE_FMT)
                        : "-");
        addFieldToGrid(yearGrid, VaadinIcon.CALENDAR, I18n.t("school.class.field.school.year.end"),
                dto.getSchoolYear() != null && dto.getSchoolYearRef().getEndDate() != null
                        ? dto.getSchoolYearRef().getEndDate().format(DATE_FMT)
                        : "-");
        addFieldToGrid(yearGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("school.class.field.school.year.active"),
                dto.getSchoolYear() != null && Boolean.TRUE.equals(dto.getSchoolYearRef().getActive())
                        ? "✔" : "✘");
        content.add(createSection(I18n.t("school.class.dialog.details.section.school.year"), yearGrid));

        /* ── Organisation ───────────────────────────────────────────── */
        Div orgGrid = createDetailGrid();
        addFieldToGrid(orgGrid, VaadinIcon.USERS, I18n.t("school.class.field.max.students"),
                value(dto.getMaxStudents()));
        addFieldToGrid(orgGrid, VaadinIcon.USERS, I18n.t("school.class.field.student.count"),
                dto.getStudentCount() != null ? String.valueOf(dto.getStudentCount()) : "0");
        addFieldToGrid(orgGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("school.class.field.status"),
                dto.getStatus() != null ? I18n.t("school.class.status." + dto.getStatus().name()) : "-");
        content.add(createSection(I18n.t("school.class.dialog.details.section.organization"), orgGrid));

        /* ── Description ───────────────────────────────────────────── */
        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            Div descGrid = createDetailGrid();
            addFieldToGrid(descGrid, VaadinIcon.FILE_TEXT, I18n.t("school.class.field.description"),
                    dto.getDescription());
            content.add(createSection(I18n.t("school.class.dialog.details.section.description"), descGrid));
        }

        add(content);
    }
}