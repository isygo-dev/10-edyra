package eu.isygoit.ui.edyra.pilot.views.analysis.kpi.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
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
import eu.isygoit.ui.edyra.pilot.views.analysis.kpi.KpiView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;

/**
 * Shared form of the KPI create/update dialogs: every editable {@link KpiDto}
 * field is declared here once. {@code id} is never shown. {@code tenant},
 * {@code type} (computed status) and {@code lastCalculated} are server-managed
 * and only appear in the details dialog. Subclasses only decide how the DTO is
 * persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
abstract class AbstractKpiFormDialog extends PilotActionDialog {

    /**
     * Units offered by the form (values sent to the server as is).
     */
    private static final String[] COMMON_UNITS = {"%", "jours", "€", "élèves", "heures"};

    final KpiView parentView;
    final KpiServiceApi service;
    private final String messagePrefix;

    TextField nameField;
    TextArea descriptionField;
    ComboBox<IEnumKpiCategory.Types> categoryCombo;
    ComboBox<String> unitCombo;
    NumberField currentValueField;
    NumberField targetValueField;
    NumberField alertThresholdField;
    ComboBox<IEnumKpiFrequency.Types> frequencyCombo;
    ComboBox<IEnumKpiWidgetType.Types> widgetCombo;
    Checkbox activeCheckbox;

    AbstractKpiFormDialog(String title,
                          Runnable onSuccess,
                          String messagePrefix,
                          KpiView parentView,
                          KpiServiceApi service) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.service = service;
    }

    private static NumberField numberField(String labelKey) {
        NumberField field = new NumberField(I18n.t(labelKey));
        field.setRequired(true);
        field.setRequiredIndicatorVisible(true);
        field.setStep(0.1);
        field.setWidthFull();
        return field;
    }

    /**
     * The DTO that receives the form values on save.
     */
    abstract KpiDto target();

    /**
     * Persists the DTO; returns false after appending an error message.
     */
    abstract boolean persist(KpiDto dto);

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(buildGeneralSection(), buildValuesSection());
        add(root);
    }

    private VerticalLayout buildGeneralSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("kpi.dialog.details.section.general"), VaadinIcon.CHART_LINE);
        FormLayout form = PilotDialogLayout.responsiveForm();

        nameField = new TextField(I18n.t("kpi.field.name"));
        nameField.setRequired(true);
        nameField.setRequiredIndicatorVisible(true);
        nameField.setPlaceholder(I18n.t("kpi.field.name.placeholder"));
        nameField.setWidthFull();

        categoryCombo = new ComboBox<>(I18n.t("kpi.field.category"));
        categoryCombo.setItems(KpiView.AVAILABLE_CATEGORIES);
        categoryCombo.setRequired(true);
        categoryCombo.setRequiredIndicatorVisible(true);
        categoryCombo.setWidthFull();

        widgetCombo = new ComboBox<>(I18n.t("kpi.field.widgetType"));
        widgetCombo.setItems(IEnumKpiWidgetType.Types.values());
        widgetCombo.setItemLabelGenerator(w -> I18n.t("kpi.widget." + w.name()));
        widgetCombo.setRequired(true);
        widgetCombo.setRequiredIndicatorVisible(true);
        widgetCombo.setWidthFull();

        activeCheckbox = new Checkbox(I18n.t("kpi.field.active"));

        descriptionField = PilotDialogLayout.tall(new TextArea(I18n.t("kpi.field.description")));
        descriptionField.setPlaceholder(I18n.t("kpi.field.description.placeholder"));

        form.add(nameField, categoryCombo, widgetCombo, activeCheckbox, descriptionField);
        form.setColspan(nameField, 2);
        form.setColspan(descriptionField, 2);
        section.add(form);
        return section;
    }

    private VerticalLayout buildValuesSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("kpi.dialog.section.values"), VaadinIcon.BULLSEYE);
        FormLayout form = PilotDialogLayout.responsiveForm();

        unitCombo = new ComboBox<>(I18n.t("kpi.field.unit"));
        unitCombo.setItems(COMMON_UNITS);
        unitCombo.setRequired(true);
        unitCombo.setRequiredIndicatorVisible(true);
        unitCombo.setWidthFull();

        frequencyCombo = new ComboBox<>(I18n.t("kpi.field.frequency"));
        frequencyCombo.setItems(IEnumKpiFrequency.Types.values());
        frequencyCombo.setItemLabelGenerator(f -> I18n.t("kpi.frequency." + f.name()));
        frequencyCombo.setRequired(true);
        frequencyCombo.setRequiredIndicatorVisible(true);
        frequencyCombo.setWidthFull();

        currentValueField = numberField("kpi.field.currentValue");
        targetValueField = numberField("kpi.field.targetValue");
        alertThresholdField = numberField("kpi.field.alertThreshold");

        form.add(unitCombo, frequencyCombo, currentValueField, targetValueField, alertThresholdField);
        section.add(form);
        return section;
    }

    /**
     * Fills the form from an existing KPI.
     */
    final void fillFrom(KpiDto dto) {
        nameField.setValue(dto.getName() != null ? dto.getName() : "");
        descriptionField.setValue(dto.getDescription() != null ? dto.getDescription() : "");
        categoryCombo.setValue(dto.getCategory());
        unitCombo.setValue(dto.getUnit());
        currentValueField.setValue(dto.getCurrentValue());
        targetValueField.setValue(dto.getTargetValue());
        alertThresholdField.setValue(dto.getAlertThreshold());
        frequencyCombo.setValue(dto.getCalculationFrequency());
        widgetCombo.setValue(dto.getWidgetType());
        activeCheckbox.setValue(dto.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED);
    }

    /**
     * Copies the form values into the DTO ({@code id} is left untouched).
     */
    private void applyTo(KpiDto dto) {
        dto.setName(nameField.getValue().trim());
        dto.setDescription(descriptionField.getValue());
        dto.setCategory(categoryCombo.getValue());
        dto.setUnit(unitCombo.getValue());
        dto.setCurrentValue(currentValueField.getValue());
        dto.setTargetValue(targetValueField.getValue());
        dto.setAlertThreshold(alertThresholdField.getValue());
        dto.setCalculationFrequency(frequencyCombo.getValue());
        dto.setWidgetType(widgetCombo.getValue());
        dto.setStatus(Boolean.TRUE.equals(activeCheckbox.getValue())
                ? IEnumEnabledBinaryStatus.Types.ENABLED
                : IEnumEnabledBinaryStatus.Types.DISABLED);
    }

    private boolean isValid() {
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
        return true;
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        parentView.showLoading(true);
        try {
            KpiDto dto = target();
            applyTo(dto);
            if (!persist(dto)) {
                return false;
            }
            append(I18n.t(messagePrefix + ".success"));
            return true;
        } catch (Exception e) {
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}
