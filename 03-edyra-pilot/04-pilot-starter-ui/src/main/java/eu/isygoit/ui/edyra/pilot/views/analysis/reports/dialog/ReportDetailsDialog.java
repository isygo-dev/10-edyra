package eu.isygoit.ui.edyra.pilot.views.analysis.reports.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.ReportDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;

import java.time.format.DateTimeFormatter;

public class ReportDetailsDialog extends PilotDetailsDialog {

    private final ReportDto dto;

    public ReportDetailsDialog(ReportDto dto) {
        super(I18n.t("report.dialog.details.title", dto.getName()));
        this.dto = dto;
        setWidth("700px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private void buildContent() {
        // Section Général
        Div generalGrid = createDetailGrid();
        addFieldToGrid(generalGrid, VaadinIcon.TAG, I18n.t("report.field.name"), dto.getName());
        addFieldToGrid(generalGrid, VaadinIcon.TAG, I18n.t("budget.field.code"), dto.getCode());
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(generalGrid, VaadinIcon.TEXT_LABEL, I18n.t("report.field.type"),
                dto.getType(), "report.type");
        addFieldToGrid(generalGrid, VaadinIcon.OPEN_BOOK, I18n.t("report.field.description"), dto.getDescription());
        addFieldToGrid(generalGrid, VaadinIcon.CLOCK, I18n.t("report.field.schedule"),
                dto.getSchedule() != null
                        ? I18n.t("report.schedule." + dto.getSchedule()) : "-");
        addFieldToGrid(generalGrid, VaadinIcon.FILE, I18n.t("report.field.format"),
                dto.getFormat() != null
                        ? I18n.t("report.format." + dto.getFormat()) : "-");
        addTab(I18n.t("report.dialog.details.section.general"),
                createSection(I18n.t("report.dialog.details.section.general"), generalGrid));

        // Section Paramètres
        Div paramGrid = createDetailGrid();
        String params = dto.getParameters() != null ? dto.getParameters().toString() : "-";
        addFieldToGrid(paramGrid, VaadinIcon.COGS, I18n.t("report.field.parameters"), params);
        addTab(I18n.t("report.dialog.details.section.parameters"),
                createSection(I18n.t("report.dialog.details.section.parameters"), paramGrid));

        // Section Destinataires
        Div recipientsGrid = createDetailGrid();
        String recipients = dto.getRecipients() != null ? String.join(", ", dto.getRecipients()) : "-";
        addFieldToGrid(recipientsGrid, VaadinIcon.ENVELOPE, I18n.t("report.field.recipients"), recipients);
        addTab(I18n.t("report.dialog.details.section.recipients"),
                createSection(I18n.t("report.dialog.details.section.recipients"), recipientsGrid));

        // Section Génération
        Div genGrid = createDetailGrid();
        String lastGen = dto.getLastGeneratedAt() != null
                ? dto.getLastGeneratedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                : I18n.t("report.field.not.generated");
        addFieldToGrid(genGrid, VaadinIcon.CALENDAR, I18n.t("report.field.last.generated"), lastGen);
        addFieldToGrid(genGrid, VaadinIcon.USER, I18n.t("report.field.last.generated.by"), dto.getLastGeneratedBy() != null ? dto.getLastGeneratedBy() : "-");
        addFieldToGrid(genGrid, VaadinIcon.CALENDAR, I18n.t("common.audit.createdAt"),
                dto.getCreateDate() != null ? dto.getCreateDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "-");
        addFieldToGrid(genGrid, VaadinIcon.USER, I18n.t("common.audit.createdBy"), dto.getCreatedBy());
        addFieldToGrid(genGrid, VaadinIcon.CALENDAR, I18n.t("common.audit.updatedAt"),
                dto.getUpdateDate() != null ? dto.getUpdateDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "-");
        addFieldToGrid(genGrid, VaadinIcon.USER, I18n.t("common.audit.updatedBy"), dto.getUpdatedBy());
        boolean active = dto.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED;
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addTagDetailField(genGrid, VaadinIcon.CHECK, I18n.t("report.field.active"),
                eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel(
                        active ? I18n.t("common.yes") : I18n.t("common.no"),
                        active ? "ACTIVE" : "INACTIVE"));
        addTab(I18n.t("report.dialog.details.section.generation"),
                createSection(I18n.t("report.dialog.details.section.generation"), genGrid));
    }
}