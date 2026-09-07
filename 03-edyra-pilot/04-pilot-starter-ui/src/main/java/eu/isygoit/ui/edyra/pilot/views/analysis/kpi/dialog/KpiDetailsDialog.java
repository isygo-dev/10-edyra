package eu.isygoit.ui.edyra.pilot.views.analysis.kpi.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.KpiDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

import java.time.format.DateTimeFormatter;

public class KpiDetailsDialog extends DetailsViewDialog {

    private final KpiDto dto;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public KpiDetailsDialog(KpiDto dto) {
        super(I18n.t("kpi.dialog.details.title", dto.getName()));
        this.dto = dto;
        setWidth("650px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        // ─── General Information ──────────────────────────────────────────
        Div infoGrid = createDetailGrid();
        addFieldToGrid(infoGrid, VaadinIcon.TAG, I18n.t("kpi.field.name"), dto.getName());
        addFieldToGrid(infoGrid, VaadinIcon.TAG, I18n.t("kpi.field.category"),
                I18n.t("kpi.category." + dto.getCategory().toLowerCase()));
        addFieldToGrid(infoGrid, VaadinIcon.CHART_LINE, I18n.t("kpi.field.unit"), dto.getUnit());
        addFieldToGrid(infoGrid, VaadinIcon.CHART_LINE, I18n.t("kpi.field.currentValue"),
                dto.getCurrentValue() + " " + dto.getUnit());
        addFieldToGrid(infoGrid, VaadinIcon.BULLSEYE, I18n.t("kpi.field.targetValue"),
                dto.getTargetValue() + " " + dto.getUnit());
        addFieldToGrid(infoGrid, VaadinIcon.EXCLAMATION_CIRCLE, I18n.t("kpi.field.alertThreshold"),
                dto.getAlertThreshold() + " " + dto.getUnit());
        addFieldToGrid(infoGrid, VaadinIcon.CLOCK, I18n.t("kpi.field.frequency"),
                I18n.t("kpi.frequency." + dto.getCalculationFrequency().toLowerCase()));
        addFieldToGrid(infoGrid, VaadinIcon.REPLY, I18n.t("kpi.field.active"),
                dto.isActive() ? I18n.t("kpi.active.yes") : I18n.t("kpi.active.no"));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("kpi.field.lastCalculated"),
                dto.getLastCalculated() != null ? dto.getLastCalculated().format(formatter) : "-");
        addFieldToGrid(infoGrid, VaadinIcon.CHART, I18n.t("kpi.field.widgetType"),
                I18n.t("kpi.widget." + dto.getWidgetType().toLowerCase()));
        content.add(createSection(I18n.t("kpi.dialog.details.section.general"), infoGrid));

        // ─── Description ──────────────────────────────────────────────────
        if (dto.getDescription() != null && !dto.getDescription().isEmpty()) {
            Div descDiv = new Div();
            descDiv.setText(dto.getDescription());
            descDiv.addClassName("detail-description");
            content.add(createSection(I18n.t("kpi.field.description"), descDiv));
        }

        add(content);
    }
}