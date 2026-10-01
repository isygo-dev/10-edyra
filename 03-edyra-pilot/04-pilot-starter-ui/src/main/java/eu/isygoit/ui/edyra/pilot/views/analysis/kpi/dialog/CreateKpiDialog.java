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

public class CreateKpiDialog extends BaseActionDialog {

    /** Local copy so the dialog doesn't need to reach into the view. */
    private static final String[] COMMON_UNITS = {"%", "jours", "€", "élèves", "heures"};

    private final KpiView parentView;
    private final KpiServiceApi service;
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

    public CreateKpiDialog(KpiView parentView, KpiServiceApi service, Runnable onSuccess) {
        super(I18n.t("kpi.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;
        setOkButtonText(I18n.t("kpi.dialog.create.button"));
        setWidth("650px");
        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("kpi.field.name"));
        nameField.setRequired(true);
        nameField.setPlaceholder(I18n.t("kpi.field.name.placeholder"));

        descriptionField = new TextArea(I18n.t("kpi.field.description"));
        descriptionField.setPlaceholder(I18n.t("kpi.field.description.placeholder"));

        categoryCombo = new ComboBox<>(I18n.t("kpi.field.category"));
        categoryCombo.setItems(KpiView.AVAILABLE_CATEGORIES);
        categoryCombo.setRequired(true);

        unitCombo = new ComboBox<>(I18n.t("kpi.field.unit"));
        unitCombo.setItems(COMMON_UNITS);
        unitCombo.setRequired(true);

        currentValueField = new NumberField(I18n.t("kpi.field.currentValue"));
        currentValueField.setRequired(true);
        currentValueField.setValue(50.0);
        currentValueField.setStep(0.1);

        targetValueField = new NumberField(I18n.t("kpi.field.targetValue"));
        targetValueField.setRequired(true);
        targetValueField.setValue(80.0);
        targetValueField.setStep(0.1);

        alertThresholdField = new NumberField(I18n.t("kpi.field.alertThreshold"));
        alertThresholdField.setRequired(true);
        alertThresholdField.setValue(60.0);
        alertThresholdField.setStep(0.1);

        frequencyCombo = new ComboBox<>(I18n.t("kpi.field.frequency"));
        frequencyCombo.setItems(IEnumKpiFrequency.Types.values());
        frequencyCombo.setItemLabelGenerator(f -> I18n.t("kpi.frequency." + f.name().toLowerCase()));
        frequencyCombo.setRequired(true);
        frequencyCombo.setValue(IEnumKpiFrequency.Types.MONTHLY);

        widgetCombo = new ComboBox<>(I18n.t("kpi.field.widgetType"));
        widgetCombo.setItems(IEnumKpiWidgetType.Types.values());
        widgetCombo.setItemLabelGenerator(w -> I18n.t("kpi.widget." + w.name().toLowerCase()));
        widgetCombo.setRequired(true);
        widgetCombo.setValue(IEnumKpiWidgetType.Types.GAUGE);

        activeCheckbox = new Checkbox(I18n.t("kpi.field.active"));
        activeCheckbox.setValue(true);

        form.add(nameField, descriptionField, categoryCombo, unitCombo,
                currentValueField, targetValueField, alertThresholdField,
                frequencyCombo, widgetCombo, activeCheckbox);

        add(form);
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
            KpiDto newKpi = KpiDto.builder()
                    .name(nameField.getValue().trim())
                    .description(descriptionField.getValue())
                    .category(categoryCombo.getValue())
                    .unit(unitCombo.getValue())
                    .currentValue(currentValueField.getValue())
                    .targetValue(targetValueField.getValue())
                    .alertThreshold(alertThresholdField.getValue())
                    .calculationFrequency(frequencyCombo.getValue())
                    .widgetType(widgetCombo.getValue())
                    .status(activeCheckbox.getValue() ? IEnumEnabledBinaryStatus.Types.ENABLED : IEnumEnabledBinaryStatus.Types.DISABLED)
                    .lastCalculated(LocalDateTime.now())
                    .build();

            // IMappedCrudApi.create(KpiDto) → ResponseEntity<KpiDto>
            var response = service.create(newKpi);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("kpi.dialog.create.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t("kpi.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("kpi.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}