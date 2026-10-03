package eu.isygoit.ui.edyra.pilot.views.analysis.reports.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.ReportDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

import java.time.format.DateTimeFormatter;

public class ReportDetailsDialog extends DetailsViewDialog {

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
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        // Section Général
        Div generalGrid = createDetailGrid();
        addFieldToGrid(generalGrid, VaadinIcon.TAG, I18n.t("report.field.name"), dto.getName());
        addFieldToGrid(generalGrid, VaadinIcon.TEXT_LABEL, I18n.t("report.field.type"),
                dto.getType() != null
                        ? I18n.t("report.type." + dto.getType().name()) : "-");
        addFieldToGrid(generalGrid, VaadinIcon.OPEN_BOOK, I18n.t("report.field.description"), dto.getDescription());
        addFieldToGrid(generalGrid, VaadinIcon.CLOCK, I18n.t("report.field.schedule"),
                dto.getSchedule() != null
                        ? I18n.t("report.schedule." + dto.getSchedule()) : "-");
        addFieldToGrid(generalGrid, VaadinIcon.FILE, I18n.t("report.field.format"),
                dto.getFormat() != null
                        ? I18n.t("report.format." + dto.getFormat()) : "-");
        content.add(createSection(I18n.t("report.dialog.details.section.general"), generalGrid));

        // Section Paramètres
        Div paramGrid = createDetailGrid();
        String params = dto.getParameters() != null ? dto.getParameters().toString() : "-";
        addFieldToGrid(paramGrid, VaadinIcon.COGS, I18n.t("report.field.parameters"), params);
        content.add(createSection(I18n.t("report.dialog.details.section.parameters"), paramGrid));

        // Section Destinataires
        Div recipientsGrid = createDetailGrid();
        String recipients = dto.getRecipients() != null ? String.join(", ", dto.getRecipients()) : "-";
        addFieldToGrid(recipientsGrid, VaadinIcon.ENVELOPE, I18n.t("report.field.recipients"), recipients);
        content.add(createSection(I18n.t("report.dialog.details.section.recipients"), recipientsGrid));

        // Section Génération
        Div genGrid = createDetailGrid();
        String lastGen = dto.getLastGeneratedAt() != null
                ? dto.getLastGeneratedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                : I18n.t("report.field.not.generated");
        addFieldToGrid(genGrid, VaadinIcon.CALENDAR, I18n.t("report.field.last.generated"), lastGen);
        addFieldToGrid(genGrid, VaadinIcon.USER, I18n.t("report.field.last.generated.by"), dto.getLastGeneratedBy() != null ? dto.getLastGeneratedBy() : "-");
        String active = dto.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED ? I18n.t("common.yes") : I18n.t("common.no");
        addFieldToGrid(genGrid, VaadinIcon.CHECK, I18n.t("report.field.active"), active);
        content.add(createSection(I18n.t("report.dialog.details.section.generation"), genGrid));

        add(content);
    }
}