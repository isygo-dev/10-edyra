package eu.isygoit.ui.edyra.pilot.views.analysis.reports.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.ReportDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;

import java.time.format.DateTimeFormatter;

/**
 * Read-only view of a {@link ReportDto}: every DTO field except {@code id}
 * (never displayed) is shown. {@code code} is read-only; audit fields live in
 * their own tab.
 */
public class ReportDetailsDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ReportDto dto;

    public ReportDetailsDialog(ReportDto dto) {
        super(I18n.t("report.dialog.details.title", dto.getName()));
        this.dto = dto;
        applyWidth(PilotDialogLayout.WIDTH_M);
        buildContent();
    }

    private void buildContent() {
        // General
        Div generalGrid = createDetailGrid();
        addFieldToGrid(generalGrid, VaadinIcon.TAG, I18n.t("report.field.name"), dash(dto.getName()));
        addFieldToGrid(generalGrid, VaadinIcon.TAG, I18n.t("report.field.code"), dash(dto.getCode()));
        PilotEnumTag.addDetailField(generalGrid, VaadinIcon.TEXT_LABEL, I18n.t("report.field.type"),
                dto.getType(), "report.type");
        boolean active = dto.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED;
        PilotEnumTag.addTagDetailField(generalGrid, VaadinIcon.CHECK, I18n.t("report.field.active"),
                PilotEnumTag.ofLabel(
                        active ? I18n.t("common.yes") : I18n.t("common.no"),
                        active ? "ACTIVE" : "INACTIVE"));
        PilotEnumTag.addTagDetailField(generalGrid, VaadinIcon.FILE, I18n.t("report.field.format"),
                PilotEnumTag.ofValue(dto.getFormat(), "report.format"));
        PilotEnumTag.addTagDetailField(generalGrid, VaadinIcon.CLOCK, I18n.t("report.field.schedule"),
                PilotEnumTag.ofValue(dto.getSchedule(), "report.schedule"));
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
                ? dto.getLastGeneratedAt().format(DATE_TIME_FORMATTER)
                : I18n.t("report.field.not.generated");
        addFieldToGrid(genGrid, VaadinIcon.CALENDAR, I18n.t("report.field.last.generated"), lastGen);
        addFieldToGrid(genGrid, VaadinIcon.USER, I18n.t("report.field.last.generated.by"),
                dash(dto.getLastGeneratedBy()));
        addTab(I18n.t("report.dialog.details.section.generation"),
                createSection(I18n.t("report.dialog.details.section.generation"), genGrid));

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}
