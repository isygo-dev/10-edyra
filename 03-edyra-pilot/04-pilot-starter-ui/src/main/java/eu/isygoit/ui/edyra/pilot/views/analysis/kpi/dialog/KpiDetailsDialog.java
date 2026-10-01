package eu.isygoit.ui.edyra.pilot.views.analysis.kpi.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.KpiDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

import java.time.format.DateTimeFormatter;

public class KpiDetailsDialog extends DetailsViewDialog {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final KpiDto dto;

    public KpiDetailsDialog(KpiDto dto) {
        super(I18n.t("kpi.dialog.details.title",
                dto.getName() != null ? dto.getName() : ""));
        this.dto = dto;
        setWidth("650px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private static String lowerSafe(String s) {
        return s == null ? "" : s.toLowerCase();
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        String unit = dto.getUnit() != null ? dto.getUnit() : "";

        Div infoGrid = createDetailGrid();
        addFieldToGrid(infoGrid, VaadinIcon.TAG, I18n.t("kpi.field.name"), nz(dto.getName()));
        addFieldToGrid(infoGrid, VaadinIcon.TAG, I18n.t("kpi.field.category"),
                I18n.t("kpi.category." + lowerSafe(dto.getCategory().name())));
        addFieldToGrid(infoGrid, VaadinIcon.CHART_LINE, I18n.t("kpi.field.unit"), nz(dto.getUnit()));
        addFieldToGrid(infoGrid, VaadinIcon.CHART_LINE, I18n.t("kpi.field.currentValue"),
                dto.getCurrentValue() + " " + unit);
        addFieldToGrid(infoGrid, VaadinIcon.BULLSEYE, I18n.t("kpi.field.targetValue"),
                dto.getTargetValue() + " " + unit);
        addFieldToGrid(infoGrid, VaadinIcon.EXCLAMATION_CIRCLE, I18n.t("kpi.field.alertThreshold"),
                dto.getAlertThreshold() + " " + unit);
        addFieldToGrid(infoGrid, VaadinIcon.CLOCK, I18n.t("kpi.field.frequency"),
                dto.getCalculationFrequency() != null
                        ? I18n.t("kpi.frequency." + dto.getCalculationFrequency().name().toLowerCase())
                        : "-");
        addFieldToGrid(infoGrid, VaadinIcon.REPLY, I18n.t("kpi.field.active"),
                dto.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED ? I18n.t("kpi.active.yes") : I18n.t("kpi.active.no"));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("kpi.field.lastCalculated"),
                dto.getLastCalculated() != null ? dto.getLastCalculated().format(FORMATTER) : "-");
        addFieldToGrid(infoGrid, VaadinIcon.CHART, I18n.t("kpi.field.widgetType"),
                dto.getWidgetType() != null
                        ? I18n.t("kpi.widget." + dto.getWidgetType().name().toLowerCase())
                        : "-");
        content.add(createSection(I18n.t("kpi.dialog.details.section.general"), infoGrid));

        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            Div descDiv = new Div();
            descDiv.setText(dto.getDescription());
            descDiv.addClassName("detail-description");
            content.add(createSection(I18n.t("kpi.field.description"), descDiv));
        }

        add(content);
    }
}