package eu.isygoit.ui.edyra.studio.views.analysis.reports.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.ReportDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

/**
 * Read-only view of a {@link ReportDto}: every DTO field except {@code id}
 * (never displayed) is shown. {@code code} is read-only; audit fields live in
 * their own tab.
 */
public class ReportDetailsDialog extends StudioDetailsDialog {

    private final ReportDto dto;

    public ReportDetailsDialog(ReportDto dto) {
        super(I18n.t("report.dialog.details.title", dto.getName()));
        this.dto = dto;
        applyWidth(StudioDialogLayout.WIDTH_M);
        buildContent();
    }

    private void buildContent() {
        // General
        Div generalGrid = createDetailGrid();
        addFieldToGrid(generalGrid, VaadinIcon.TAG, I18n.t("report.field.name"), dash(dto.getName()));
        addFieldToGrid(generalGrid, VaadinIcon.TAG, I18n.t("report.field.code"), dash(dto.getCode()));
        StudioEnumTag.addDetailField(generalGrid, VaadinIcon.TEXT_LABEL, I18n.t("report.field.type"),
                dto.getType(), "report.type");
        boolean active = dto.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED;
        StudioEnumTag.addTagDetailField(generalGrid, VaadinIcon.CHECK, I18n.t("report.field.active"),
                StudioEnumTag.ofLabel(
                        active ? I18n.t("common.yes") : I18n.t("common.no"),
                        active ? "ACTIVE" : "INACTIVE"));
        StudioEnumTag.addTagDetailField(generalGrid, VaadinIcon.FILE, I18n.t("report.field.format"),
                StudioEnumTag.ofValue(dto.getFormat(), "report.format"));
        StudioEnumTag.addTagDetailField(generalGrid, VaadinIcon.CLOCK, I18n.t("report.field.schedule"),
                StudioEnumTag.ofValue(dto.getSchedule(), "report.schedule"));
        addFieldToGrid(generalGrid, VaadinIcon.OPEN_BOOK, I18n.t("report.field.description"),
                dash(dto.getDescription()));
        addTab(I18n.t("report.dialog.details.section.general"),
                createSection(I18n.t("report.dialog.details.section.general"), generalGrid));

        // Parameters
        Div paramGrid = createDetailGrid();
        String params = dto.getParameters() != null ? dto.getParameters().toString() : "-";
        addFieldToGrid(paramGrid, VaadinIcon.COGS, I18n.t("report.field.parameters"), params);
        addTab(I18n.t("report.dialog.details.section.parameters"),
                createSection(I18n.t("report.dialog.details.section.parameters"), paramGrid));

        // Recipients
        Div recipientsGrid = createDetailGrid();
        String recipients = dto.getRecipients() != null ? String.join(", ", dto.getRecipients()) : "-";
        addFieldToGrid(recipientsGrid, VaadinIcon.ENVELOPE, I18n.t("report.field.recipients"), recipients);
        addTab(I18n.t("report.dialog.details.section.recipients"),
                createSection(I18n.t("report.dialog.details.section.recipients"), recipientsGrid));

        // Last generation (server-managed)
        Div genGrid = createDetailGrid();
        String lastGen = dto.getLastGeneratedAt() != null
                ? BidiLtr.wrap(LocaleAwareDateFormat.format(dto.getLastGeneratedAt()))
                : I18n.t("report.field.not.generated");
        addFieldToGrid(genGrid, VaadinIcon.CALENDAR, I18n.t("report.field.last.generated"), lastGen);
        addFieldToGrid(genGrid, VaadinIcon.USER, I18n.t("report.field.last.generated.by"),
                dash(dto.getLastGeneratedBy()));
        addTab(I18n.t("report.dialog.details.section.generation"),
                createSection(I18n.t("report.dialog.details.section.generation"), genGrid));

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}
