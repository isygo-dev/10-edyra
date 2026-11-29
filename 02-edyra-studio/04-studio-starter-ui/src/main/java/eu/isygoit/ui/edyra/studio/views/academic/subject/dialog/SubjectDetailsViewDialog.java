package eu.isygoit.ui.edyra.studio.views.academic.subject.dialog;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.dto.data.SubjectForLevelDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.util.List;

/**
 * Read-only view of a {@link SubjectDto}: catalogue fields + per-level plan.
 *
 * <p>The "Levels" tab is shown only when the subject has at least one
 * per-level row; the catalogue-only subject renders exactly as before.
 *
 * <p>{@code category} is rendered as the raw {@code SUBCAT} annex code —
 * same as staff's {@code staffCategory} display.
 */
public class SubjectDetailsViewDialog extends StudioDetailsDialog {

    private final SubjectDto dto;

    public SubjectDetailsViewDialog(SubjectDto dto) {
        super(I18n.t("subject.dialog.details.title",
                dto.getName() != null ? dto.getName() : ""));
        this.dto = dto;
        applyWidth(StudioDialogLayout.WIDTH_M);
        buildContent();
    }

    private void buildContent() {
        /* ── Catalogue ─────────────────────────────────────────────── */
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.CODE, I18n.t("subject.field.code"), dash(dto.getCode()));
        addFieldToGrid(idGrid, VaadinIcon.BOOK, I18n.t("subject.field.name"), dash(dto.getName()));
        addFieldToGrid(idGrid, VaadinIcon.FOLDER, I18n.t("subject.field.category"),
                dash(dto.getCategory()));
        StudioEnumTag.addDetailField(idGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("subject.field.status"),
                dto.getStatus(), "subject.status");
        addTab(I18n.t("subject.dialog.details.section.identification"),
                createSection(I18n.t("subject.dialog.details.section.identification"), idGrid));

        /* ── Description ───────────────────────────────────────────── */
        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            Div descGrid = createDetailGrid();
            addFieldToGrid(descGrid, VaadinIcon.FILE_TEXT, I18n.t("subject.field.description"),
                    dto.getDescription());
            addTab(I18n.t("subject.dialog.details.section.description"),
                    createSection(I18n.t("subject.dialog.details.section.description"), descGrid));
        }

        /* ── Levels (read-only grid) ───────────────────────────────── */
        List<SubjectForLevelDto> levels = dto.getSubjectForLevels();
        if (levels != null && !levels.isEmpty()) {
            VerticalLayout levelsTab = StudioDialogLayout.stack();
            levelsTab.add(buildLevelsGrid(levels));
            addTab(I18n.t("subject.dialog.details.section.levels"), levelsTab);
        }

        SubjectTeachingRequirementsEditor requirements =
                new SubjectTeachingRequirementsEditor(true);
        requirements.setSubject(dto.getName(), dto.getCode());
        requirements.loadForSubject(dto.getCode());
        addTab(I18n.t("subject.timetable.requirements.title"), requirements);

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }

    private Grid<SubjectForLevelDto> buildLevelsGrid(List<SubjectForLevelDto> levels) {
        Grid<SubjectForLevelDto> grid = new Grid<>();
        grid.setWidthFull();
        grid.setItems(levels);
        grid.addColumn(l -> dash(l.getSchoolLevelName() != null && !l.getSchoolLevelName().isBlank()
                        ? l.getSchoolLevelName() : l.getSchoolLevel()))
                .setHeader(I18n.t("subject.field.level"))
                .setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(l -> l.getWeeklyHours() != null
                        ? String.valueOf(l.getWeeklyHours()) : "-")
                .setHeader(I18n.t("subject.field.weekly.hours"))
                .setAutoWidth(true);
        grid.addColumn(l -> l.getCoefficient() != null
                        ? String.valueOf(l.getCoefficient()) : "-")
                .setHeader(I18n.t("subject.field.coefficient"))
                .setAutoWidth(true);
        return grid;
    }
}