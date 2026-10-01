package eu.isygoit.ui.edyra.pilot.views.analysis.kpi.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.KpiServiceApi;
import eu.isygoit.dto.data.KpiDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumKpiCategory;
import eu.isygoit.enums.IEnumKpiFrequency;
import eu.isygoit.enums.IEnumKpiWidgetType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.kpi.KpiView;

import java.time.LocalDateTime;

public class UpdateKpiDialog extends BaseActionDialog {

    private static final String[] COMMON_UNITS = {"%", "jours", "€", "élèves", "heures"};

    private final KpiView parentView;
    private final KpiServiceApi service;
    private final KpiDto original;
    private final Runnable onSuccess;

    private TextField nameField;
    private TextArea descriptionField;
    private ComboBox<IEnumKpiCategory.Types> categoryCombo;
    private ComboBox<String> unitCombo;
    private NumberField currentValueField;
    private NumberField targetValueField;
    private NumberField alertThresholdField;
    private ComboBox<IEnumKpiFrequency.Types> frequencyCombo;
    private ComboBox<IEnumKpiWidgetType.Types> widgetCombo;
    private Checkbox activeCheckbox;

    public UpdateKpiDialog(KpiView parentView, KpiServiceApi service,
                           KpiDto original, Runnable onSuccess) {
        super(I18n.t("kpi.dialog.update.title", original.getName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;
        setOkButtonText(I18n.t("kpi.dialog.update.button"));
        setWidth("650px");
        buildForm();
        prefillData();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("kpi.field.name"));
        nameField.setRequired(true);

        descriptionField = new TextArea(I18n.t("kpi.field.description"));

        categoryCombo = new ComboBox<>(I18n.t("kpi.field.category"));
        categoryCombo.setItems(KpiView.AVAILABLE_CATEGORIES);
        categoryCombo.setRequired(true);

        unitCombo = new ComboBox<>(I18n.t("kpi.field.unit"));
        unitCombo.setItems(COMMON_UNITS);
        unitCombo.setRequired(true);

        currentValueField = new NumberField(I18n.t("kpi.field.currentValue"));
        currentValueField.setRequired(true);
        currentValueField.setStep(0.1);

        targetValueField = new NumberField(I18n.t("kpi.field.targetValue"));
        targetValueField.setRequired(true);
        targetValueField.setStep(0.1);

        alertThresholdField = new NumberField(I18n.t("kpi.field.alertThreshold"));
        alertThresholdField.setRequired(true);
        alertThresholdField.setStep(0.1);

        frequencyCombo = new ComboBox<>(I18n.t("kpi.field.frequency"));
        frequencyCombo.setItems(IEnumKpiFrequency.Types.values());
        frequencyCombo.setItemLabelGenerator(f -> I18n.t("kpi.frequency." + f.name().toLowerCase()));
        frequencyCombo.setRequired(true);

        widgetCombo = new ComboBox<>(I18n.t("kpi.field.widgetType"));
        widgetCombo.setItems(IEnumKpiWidgetType.Types.values());
        widgetCombo.setItemLabelGenerator(w -> I18n.t("kpi.widget." + w.name().toLowerCase()));
        widgetCombo.setRequired(true);

        activeCheckbox = new Checkbox(I18n.t("kpi.field.active"));

        form.add(nameField, descriptionField, categoryCombo, unitCombo,
                currentValueField, targetValueField, alertThresholdField,
                frequencyCombo, widgetCombo, activeCheckbox);

        add(form);
    }

    private void prefillData() {
        nameField.setValue(original.getName() != null ? original.getName() : "");
        descriptionField.setValue(original.getDescription() != null ? original.getDescription() : "");
        categoryCombo.setValue(original.getCategory());
        unitCombo.setValue(original.getUnit());
        currentValueField.setValue(original.getCurrentValue());
        targetValueField.setValue(original.getTargetValue());
        alertThresholdField.setValue(original.getAlertThreshold());
        frequencyCombo.setValue(original.getCalculationFrequency());
        widgetCombo.setValue(original.getWidgetType());
        activeCheckbox.setValue(original.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED);
    }

    @Override
    protected boolean onOk() {
        if (nameField.getValue() == null || nameField.getValue().isBlank()) {
            append(I18n.t("kpi.error.name.required"));
            return false;
        }
        if (categoryCombo.getValue() == null) {
            append(I18n.t("kpi.error.category.required"));
            return false;
        }
        if (unitCombo.getValue() == null) {
            append(I18n.t("kpi.error.unit.required"));
            return false;
        }
        if (currentValueField.getValue() == null) {
            append(I18n.t("kpi.error.currentValue.required"));
            return false;
        }
        if (targetValueField.getValue() == null) {
            append(I18n.t("kpi.error.targetValue.required"));
            return false;
        }
        if (alertThresholdField.getValue() == null) {
            append(I18n.t("kpi.error.alertThreshold.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setName(nameField.getValue().trim());
            original.setDescription(descriptionField.getValue());
            original.setCategory(categoryCombo.getValue());
            original.setUnit(unitCombo.getValue());
            original.setCurrentValue(currentValueField.getValue());
            original.setTargetValue(targetValueField.getValue());
            original.setAlertThreshold(alertThresholdField.getValue());
            original.setCalculationFrequency(frequencyCombo.getValue());
            original.setWidgetType(widgetCombo.getValue());
            original.setStatus(activeCheckbox.getValue() ? IEnumEnabledBinaryStatus.Types.ENABLED : IEnumEnabledBinaryStatus.Types.DISABLED);
            original.setLastCalculated(LocalDateTime.now());

            // IMappedCrudApi.update(Long, KpiDto) → ResponseEntity<KpiDto>
            var response = service.update(original.getId(), original);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("kpi.dialog.update.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t("kpi.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("kpi.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}