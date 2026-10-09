package eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.SubjectCategoryLabels;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;

/**
 * Read-only view of a {@link SubjectDto}: every DTO field except {@code id}
 * (never displayed) is shown. {@code code} is read-only.
 */
public class SubjectDetailsViewDialog extends PilotDetailsDialog {

    private final SubjectDto dto;

    public SubjectDetailsViewDialog(SubjectDto dto) {
        super(I18n.t("subject.dialog.details.title",
                dto.getName() != null ? dto.getName() : ""));
        this.dto = dto;
        applyWidth(PilotDialogLayout.WIDTH_M);
        buildContent();
    }

    private void buildContent() {
        Div idGrid = createDetailGrid();
        addFieldToGrid(idGrid, VaadinIcon.CODE, I18n.t("subject.field.code"), dash(dto.getCode()));
        addFieldToGrid(idGrid, VaadinIcon.BOOK, I18n.t("subject.field.name"), dash(dto.getName()));
        addFieldToGrid(idGrid, VaadinIcon.CLOCK, I18n.t("subject.field.weekly.hours"), dash(dto.getWeeklyHours()));
        addFieldToGrid(idGrid, VaadinIcon.CHART, I18n.t("subject.field.coefficient"), dash(dto.getCoefficient()));
        PilotEnumTag.addTagDetailField(idGrid, VaadinIcon.FOLDER, I18n.t("subject.field.category"),
                PilotEnumTag.ofLabel(
                        SubjectCategoryLabels.label(dto.getCategory()),
                        dto.getCategory() != null ? dto.getCategory().name() : "UNKNOWN"));
        PilotEnumTag.addDetailField(idGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("subject.field.status"),
                dto.getStatus(), "subject.status");
        addTab(I18n.t("subject.dialog.details.section.identification"),
                createSection(I18n.t("subject.dialog.details.section.identification"), idGrid));

        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            Div descGrid = createDetailGrid();
            addFieldToGrid(descGrid, VaadinIcon.FILE_TEXT, I18n.t("subject.field.description"), dto.getDescription());
            addTab(I18n.t("subject.dialog.details.section.description"),
                    createSection(I18n.t("subject.dialog.details.section.description"), descGrid));
        }

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}
