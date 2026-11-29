package eu.isygoit.ui.edyra.studio.views.analysis.kpi.dialog;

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
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.studio.views.analysis.kpi.KpiView;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;

/**
 * Shared form of the KPI create/update dialogs: every editable {@link KpiDto}
 * field is declared here once. {@code id} is never shown. {@code tenant},
 * {@code type} (computed status) and {@code lastCalculated} are server-managed
 * and only appear in the details dialog. Subclasses only decide how the DTO is
 * persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
abstract class AbstractKpiFormDialog extends AbstractEditionDialog {

    /**
     * Units offered by the form (values sent to the server as is).
     */
    private static final String[] COMMON_UNITS = {"%", "jours", "€", "élèves", "heures"};

    final KpiView parentView;
    final KpiServiceApi service;
    private final String messagePrefix;

    TextField nameField;
    TextArea descriptionField;
    TextArea formulaField;
    TextArea populationField;
    TextArea exclusionsField;
    TextField definitionOwnerField;
    TextField definitionSourceField;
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
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_M);

        VerticalLayout root = StudioDialogLayout.stack();
        root.add(buildGeneralSection(), buildDefinitionSection(), buildValuesSection());
        add(root);
    }

    private VerticalLayout buildGeneralSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("kpi.dialog.details.section.general"), VaadinIcon.CHART_LINE);
        FormLayout form = StudioDialogLayout.responsiveForm();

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

        descriptionField = StudioDialogLayout.tall(new TextArea(I18n.t("kpi.field.description")));
        descriptionField.setPlaceholder(I18n.t("kpi.field.description.placeholder"));

        form.add(nameField, categoryCombo, widgetCombo, activeCheckbox, descriptionField);
        form.setColspan(nameField, 2);
        form.setColspan(descriptionField, 2);
        section.add(form);
        return section;
    }

    private VerticalLayout buildDefinitionSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("kpi.dialog.section.definition"), VaadinIcon.INFO_CIRCLE);
        FormLayout form = StudioDialogLayout.responsiveForm();

        formulaField = requiredArea("kpi.field.formula", 2000);
        populationField = requiredArea("kpi.field.population", 1000);
        exclusionsField = requiredArea("kpi.field.exclusions", 1000);
        definitionOwnerField = requiredText("kpi.field.definitionOwner", 150);
        definitionSourceField = requiredText("kpi.field.definitionSource", 500);

        form.add(formulaField, populationField, exclusionsField, definitionOwnerField, definitionSourceField);
        form.setColspan(formulaField, 2);
        form.setColspan(populationField, 2);
        form.setColspan(exclusionsField, 2);
        section.add(form);
        return section;
    }

    private TextArea requiredArea(String labelKey, int maxLength) {
        TextArea field = StudioDialogLayout.tall(new TextArea(I18n.t(labelKey)));
        field.setRequired(true);
        field.setRequiredIndicatorVisible(true);
        field.setMaxLength(maxLength);
        field.setWidthFull();
        return field;
    }

    private TextField requiredText(String labelKey, int maxLength) {
        TextField field = new TextField(I18n.t(labelKey));
        field.setRequired(true);
        field.setRequiredIndicatorVisible(true);
        field.setMaxLength(maxLength);
        field.setWidthFull();
        return field;
    }

    private VerticalLayout buildValuesSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("kpi.dialog.section.values"), VaadinIcon.BULLSEYE);
        FormLayout form = StudioDialogLayout.responsiveForm();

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
        formulaField.setValue(dto.getFormula() != null ? dto.getFormula() : "");
        populationField.setValue(dto.getPopulation() != null ? dto.getPopulation() : "");
        exclusionsField.setValue(dto.getExclusions() != null ? dto.getExclusions() : "");
        definitionOwnerField.setValue(dto.getDefinitionOwner() != null ? dto.getDefinitionOwner() : "");
        definitionSourceField.setValue(dto.getDefinitionSource() != null ? dto.getDefinitionSource() : "");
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
        dto.setFormula(formulaField.getValue().trim());
        dto.setPopulation(populationField.getValue().trim());
        dto.setExclusions(exclusionsField.getValue().trim());
        dto.setDefinitionOwner(definitionOwnerField.getValue().trim());
        dto.setDefinitionSource(definitionSourceField.getValue().trim());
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
        if (isBlank(formulaField.getValue())) {
            append(I18n.t("kpi.error.formula.required"));
            return false;
        }
        if (isBlank(populationField.getValue())) {
            append(I18n.t("kpi.error.population.required"));
            return false;
        }
        if (isBlank(exclusionsField.getValue())) {
            append(I18n.t("kpi.error.exclusions.required"));
            return false;
        }
        if (isBlank(definitionOwnerField.getValue())) {
            append(I18n.t("kpi.error.definitionOwner.required"));
            return false;
        }
        if (isBlank(definitionSourceField.getValue())) {
            append(I18n.t("kpi.error.definitionSource.required"));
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

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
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
