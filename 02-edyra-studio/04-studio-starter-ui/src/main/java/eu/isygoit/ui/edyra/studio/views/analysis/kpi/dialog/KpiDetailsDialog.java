package eu.isygoit.ui.edyra.studio.views.analysis.kpi.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.KpiDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

/**
 * Read-only view of a {@link KpiDto}: every DTO field except {@code id}
 * (never displayed) is shown; audit fields live in their own tab.
 */
public class KpiDetailsDialog extends StudioDetailsDialog {

    private final KpiDto dto;

    public KpiDetailsDialog(KpiDto dto) {
        super(I18n.t("kpi.dialog.details.title",
                dto.getName() != null ? dto.getName() : ""));
        this.dto = dto;
        applyWidth(StudioDialogLayout.WIDTH_M);
        buildContent();
    }

    private static String withUnit(Double value, String unit) {
        if (value == null) {
            return "-";
        }
        return unit == null || unit.isBlank() ? value.toString() : value + " " + unit;
    }

    private void buildContent() {
        boolean enabled = dto.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED;

        Div generalGrid = createDetailGrid();
        addFieldToGrid(generalGrid, VaadinIcon.BUILDING, I18n.t("common.field.tenant"), dash(dto.getTenant()));
        addFieldToGrid(generalGrid, VaadinIcon.TAG, I18n.t("kpi.field.name"), dash(dto.getName()));
        StudioEnumTag.addDetailField(generalGrid, VaadinIcon.TAG, I18n.t("kpi.field.category"),
                dto.getCategory(), "kpi.category");
        StudioEnumTag.addDetailField(generalGrid, VaadinIcon.EXCLAMATION_CIRCLE, I18n.t("kpi.field.type"),
                dto.getType(), "kpi.type");
        StudioEnumTag.addDetailField(generalGrid, VaadinIcon.CHART, I18n.t("kpi.field.widgetType"),
                dto.getWidgetType(), "kpi.widget");
        StudioEnumTag.addTagDetailField(generalGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("kpi.field.active"),
                StudioEnumTag.ofLabel(
                        enabled ? I18n.t("kpi.active.yes") : I18n.t("kpi.active.no"),
                        enabled ? "ACTIVE" : "INACTIVE"));
        addFieldToGrid(generalGrid, VaadinIcon.FILE_TEXT, I18n.t("kpi.field.description"),
                dash(dto.getDescription()));
        addTab(I18n.t("kpi.dialog.details.section.general"),
                createSection(I18n.t("kpi.dialog.details.section.general"), generalGrid));

        Div definitionGrid = createDetailGrid();
        addFieldToGrid(definitionGrid, VaadinIcon.INFO_CIRCLE, I18n.t("kpi.field.formula"), dash(dto.getFormula()));
        addFieldToGrid(definitionGrid, VaadinIcon.USERS, I18n.t("kpi.field.population"), dash(dto.getPopulation()));
        addFieldToGrid(definitionGrid, VaadinIcon.BAN, I18n.t("kpi.field.exclusions"), dash(dto.getExclusions()));
        addFieldToGrid(definitionGrid, VaadinIcon.USER, I18n.t("kpi.field.definitionOwner"),
                dash(dto.getDefinitionOwner()));
        addFieldToGrid(definitionGrid, VaadinIcon.FILE_TEXT, I18n.t("kpi.field.definitionSource"),
                dash(dto.getDefinitionSource()));
        addFieldToGrid(definitionGrid, VaadinIcon.CHECK_CIRCLE, I18n.t("kpi.definition.validation"),
                I18n.t("kpi.definition.validation.pending"));
        addTab(I18n.t("kpi.dialog.section.definition"),
                createSection(I18n.t("kpi.dialog.section.definition"), definitionGrid));

        Div valuesGrid = createDetailGrid();
        addFieldToGrid(valuesGrid, VaadinIcon.CHART_LINE, I18n.t("kpi.field.unit"), dash(dto.getUnit()));
        StudioEnumTag.addDetailField(valuesGrid, VaadinIcon.CLOCK, I18n.t("kpi.field.frequency"),
                dto.getCalculationFrequency(), "kpi.frequency");
        addFieldToGrid(valuesGrid, VaadinIcon.CHART_LINE, I18n.t("kpi.field.currentValue"),
                withUnit(dto.getCurrentValue(), dto.getUnit()));
        addFieldToGrid(valuesGrid, VaadinIcon.BULLSEYE, I18n.t("kpi.field.targetValue"),
                withUnit(dto.getTargetValue(), dto.getUnit()));
        addFieldToGrid(valuesGrid, VaadinIcon.EXCLAMATION_CIRCLE, I18n.t("kpi.field.alertThreshold"),
                withUnit(dto.getAlertThreshold(), dto.getUnit()));
        addFieldToGrid(valuesGrid, VaadinIcon.CALENDAR, I18n.t("kpi.field.lastCalculated"),
                dto.getLastCalculated() != null ? BidiLtr.wrap(LocaleAwareDateFormat.format(dto.getLastCalculated())) : "-");
        addTab(I18n.t("kpi.dialog.section.values"),
                createSection(I18n.t("kpi.dialog.section.values"), valuesGrid));

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}
