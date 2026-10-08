package eu.isygoit.ui.edyra.pilot.views.analysis.kpi.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.KpiDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;

import java.time.format.DateTimeFormatter;

public class KpiDetailsDialog extends PilotDetailsDialog {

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

    private void buildContent() {
        String unit = dto.getUnit() != null ? dto.getUnit() : "";

        Div infoGrid = createDetailGrid();
        addFieldToGrid(infoGrid, VaadinIcon.TAG, I18n.t("kpi.field.name"), nz(dto.getName()));
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(infoGrid, VaadinIcon.TAG, I18n.t("kpi.field.category"),
                dto.getCategory(), "kpi.category");
        addFieldToGrid(infoGrid, VaadinIcon.CHART_LINE, I18n.t("kpi.field.unit"), nz(dto.getUnit()));
        addFieldToGrid(infoGrid, VaadinIcon.CHART_LINE, I18n.t("kpi.field.currentValue"),
                dto.getCurrentValue() + " " + unit);
        addFieldToGrid(infoGrid, VaadinIcon.BULLSEYE, I18n.t("kpi.field.targetValue"),
                dto.getTargetValue() + " " + unit);
        addFieldToGrid(infoGrid, VaadinIcon.EXCLAMATION_CIRCLE, I18n.t("kpi.field.alertThreshold"),
                dto.getAlertThreshold() + " " + unit);
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(infoGrid, VaadinIcon.CLOCK, I18n.t("kpi.field.frequency"),
                dto.getCalculationFrequency(), "kpi.frequency");
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addTagDetailField(infoGrid, VaadinIcon.REPLY, I18n.t("kpi.field.active"),
                eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel(
                        dto.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED
                                ? I18n.t("kpi.active.yes") : I18n.t("kpi.active.no"),
                        dto.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED ? "ACTIVE" : "INACTIVE"));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("kpi.field.lastCalculated"),
                dto.getLastCalculated() != null ? dto.getLastCalculated().format(FORMATTER) : "-");
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(infoGrid, VaadinIcon.CHART, I18n.t("kpi.field.widgetType"),
                dto.getWidgetType(), "kpi.widget");
        addTab(I18n.t("kpi.dialog.details.section.general"),
                createSection(I18n.t("kpi.dialog.details.section.general"), infoGrid));

        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            Div descDiv = new Div();
            descDiv.setText(dto.getDescription());
            descDiv.addClassName("detail-description");
            addTab(I18n.t("kpi.field.description"),
                    createSection(I18n.t("kpi.field.description"), descDiv));
        }
    }
}