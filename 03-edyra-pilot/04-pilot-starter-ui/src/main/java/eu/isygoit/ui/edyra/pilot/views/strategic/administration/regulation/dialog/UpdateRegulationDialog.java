package eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.RegulationServiceApi;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.enums.IEnumRegulationCategory;
import eu.isygoit.enums.IEnumRegulationMode;
import eu.isygoit.enums.IEnumRegulationScopeType;
import eu.isygoit.enums.IEnumRegulationValueType;
import eu.isygoit.enums.IEnumScriptLanguage;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.RegulationsPanel;
import org.springframework.http.ResponseEntity;

public class UpdateRegulationDialog extends BaseActionDialog {

    private final RegulationsPanel parentView;
    private final RegulationServiceApi service;
    private final RegulationDto original;

    private TextField keyFieldReadOnly;
    private ComboBox<IEnumRegulationCategory.Types> categoryComboReadOnly;
    private ComboBox<IEnumRegulationScopeType.Types> scopeTypeComboReadOnly;

    private ComboBox<IEnumRegulationMode.Types> modeCombo;

    private ComboBox<IEnumRegulationValueType.Types> valueTypeCombo;
    private TextArea valueField;
    private VerticalLayout valueSection;

    private ComboBox<IEnumScriptLanguage.Types> scriptLanguageCombo;
    private TextArea scriptField;
    private TextField inputTypeField;
    private TextField outputTypeField;
    private VerticalLayout scriptSection;

    private TextField scopeRefField;
    private DatePicker effectiveFromPicker;
    private DatePicker effectiveToPicker;
    private TextField descriptionField;
    private Checkbox activeCheckbox;

    public UpdateRegulationDialog(RegulationsPanel parentView,
                                  RegulationServiceApi service,
                                  RegulationDto original,
                                  Runnable onSuccess) {
        super(I18n.t("regulation.dialog.update.title", original.getKey()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;

        setOkButtonText(I18n.t("regulation.dialog.update.button"));
        setWidth("720px");
        buildForm();
        prefill();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );
        form.setWidthFull();

        // ─── Identity (read-only) ─────────────────────────────────
        categoryComboReadOnly = new ComboBox<>(I18n.t("regulation.field.category"));
        categoryComboReadOnly.setItems(IEnumRegulationCategory.Types.values());
        categoryComboReadOnly.setItemLabelGenerator(Enum::name);
        categoryComboReadOnly.setReadOnly(true);

        keyFieldReadOnly = new TextField(I18n.t("regulation.field.key"));
        keyFieldReadOnly.setReadOnly(true);

        scopeTypeComboReadOnly = new ComboBox<>(I18n.t("regulation.field.scopeType"));
        scopeTypeComboReadOnly.setItems(IEnumRegulationScopeType.Types.values());
        scopeTypeComboReadOnly.setItemLabelGenerator(Enum::name);
        scopeTypeComboReadOnly.setReadOnly(true);

        // ─── Mode ──────────────────────────────────────────────────
        modeCombo = new ComboBox<>(I18n.t("regulation.field.mode"));
        modeCombo.setItems(IEnumRegulationMode.Types.values());
        modeCombo.setItemLabelGenerator(Enum::name);
        modeCombo.setRequired(true);
        modeCombo.addValueChangeListener(e -> toggleMode(e.getValue()));

        // ─── VALUE payload ─────────────────────────────────────────
        valueTypeCombo = new ComboBox<>(I18n.t("regulation.field.valueType"));
        valueTypeCombo.setItems(IEnumRegulationValueType.Types.values());
        valueTypeCombo.setItemLabelGenerator(Enum::name);

        valueField = new TextArea(I18n.t("regulation.field.value"));
        valueField.setMinHeight("90px");

        valueSection = new VerticalLayout(valueTypeCombo, valueField);
        valueSection.setPadding(false);
        valueSection.setSpacing(true);
        valueSection.setWidthFull();

        // ─── SCRIPT payload ────────────────────────────────────────
        scriptLanguageCombo = new ComboBox<>(I18n.t("regulation.field.scriptLanguage"));
        scriptLanguageCombo.setItems(IEnumScriptLanguage.Types.values());
        scriptLanguageCombo.setItemLabelGenerator(Enum::name);

        scriptField = new TextArea(I18n.t("regulation.field.script"));
        scriptField.setMinHeight("140px");
        scriptField.setWidthFull();

        inputTypeField = new TextField(I18n.t("regulation.field.inputType"));
        outputTypeField = new TextField(I18n.t("regulation.field.outputType"));

        scriptSection = new VerticalLayout(
                scriptLanguageCombo, scriptField, inputTypeField, outputTypeField);
        scriptSection.setPadding(false);
        scriptSection.setSpacing(true);
        scriptSection.setWidthFull();

        // ─── Editable scope ref ────────────────────────────────────
        scopeRefField = new TextField(I18n.t("regulation.field.scopeRef"));

        // ─── Versioning ────────────────────────────────────────────
        effectiveFromPicker = new DatePicker(I18n.t("regulation.field.effectiveFrom"));
        effectiveToPicker   = new DatePicker(I18n.t("regulation.field.effectiveTo"));

        // ─── Metadata ──────────────────────────────────────────────
        descriptionField = new TextField(I18n.t("regulation.field.description"));
        descriptionField.setWidthFull();

        activeCheckbox = new Checkbox(I18n.t("regulation.field.active"));

        // ─── Layout ────────────────────────────────────────────────
        form.add(categoryComboReadOnly, keyFieldReadOnly);
        form.add(scopeTypeComboReadOnly, scopeRefField);
        form.add(modeCombo);
        form.setColspan(modeCombo, 2);

        form.add(valueSection);
        form.setColspan(valueSection, 2);

        form.add(scriptSection);
        form.setColspan(scriptSection, 2);

        form.add(effectiveFromPicker, effectiveToPicker);
        form.add(descriptionField);
        form.setColspan(descriptionField, 2);
        form.add(activeCheckbox);
        form.setColspan(activeCheckbox, 2);

        add(form);
    }

    private void prefill() {
        categoryComboReadOnly.setValue(original.getCategory());
        keyFieldReadOnly.setValue(original.getKey());
        scopeTypeComboReadOnly.setValue(original.getScopeType());
        scopeRefField.setValue(original.getScopeRef());
        scopeRefField.setEnabled(original.getScopeType() != IEnumRegulationScopeType.Types.TENANT);

        modeCombo.setValue(original.getMode() != null
                ? original.getMode() : IEnumRegulationMode.Types.VALUE);

        valueTypeCombo.setValue(original.getValueType());
        valueField.setValue(original.getValue() != null ? original.getValue() : "");

        scriptLanguageCombo.setValue(original.getScriptLanguage());
        scriptField.setValue(original.getScript() != null ? original.getScript() : "");
        inputTypeField.setValue(original.getInputType() != null ? original.getInputType() : "");
        outputTypeField.setValue(original.getOutputType() != null ? original.getOutputType() : "");

        effectiveFromPicker.setValue(original.getEffectiveFrom());
        effectiveToPicker.setValue(original.getEffectiveTo());
        descriptionField.setValue(original.getDescription() != null ? original.getDescription() : "");
        activeCheckbox.setValue(Boolean.TRUE.equals(original.getActive()));

        toggleMode(modeCombo.getValue());
    }

    private void toggleMode(IEnumRegulationMode.Types mode) {
        boolean script = mode == IEnumRegulationMode.Types.SCRIPT;
        valueSection.setVisible(!script);
        scriptSection.setVisible(script);
    }

    @Override
    protected boolean onOk() {
        if (modeCombo.getValue() == null) {
            append(I18n.t("regulation.error.fields.required"));
            return false;
        }
        boolean script = modeCombo.getValue() == IEnumRegulationMode.Types.SCRIPT;
        if (!script && (valueField.getValue() == null || valueField.getValue().isBlank())) {
            append(I18n.t("regulation.error.value.required"));
            return false;
        }
        if (script && (scriptField.getValue() == null || scriptField.getValue().isBlank()
                || inputTypeField.getValue() == null || inputTypeField.getValue().isBlank()
                || outputTypeField.getValue() == null || outputTypeField.getValue().isBlank())) {
            append(I18n.t("regulation.error.script.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            // Identity fields stay as-is (server also re-enforces this)
            original.setMode(modeCombo.getValue());
            original.setValueType(script ? null : valueTypeCombo.getValue());
            original.setValue(script ? null : valueField.getValue().trim());
            original.setScriptLanguage(script ? scriptLanguageCombo.getValue() : null);
            original.setScript(script ? scriptField.getValue() : null);
            original.setInputType(script ? safeTrim(inputTypeField.getValue()) : null);
            original.setOutputType(script ? safeTrim(outputTypeField.getValue()) : null);

            // scopeRef editable, but must be null when TENANT
            if (original.getScopeType() == IEnumRegulationScopeType.Types.TENANT) {
                original.setScopeRef(null);
            } else {
                original.setScopeRef(safeTrim(scopeRefField.getValue()));
            }

            original.setEffectiveFrom(effectiveFromPicker.getValue());
            original.setEffectiveTo(effectiveToPicker.getValue());
            original.setDescription(safeTrim(descriptionField.getValue()));
            original.setActive(activeCheckbox.getValue());

            ResponseEntity<RegulationDto> response = service.update(original.getId(), original);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("regulation.dialog.update.error",
                        "HTTP " + response.getStatusCode()));
                return false;
            }
            append(I18n.t("regulation.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("regulation.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    private static String safeTrim(String s) {
        return s == null ? null : (s.isBlank() ? null : s.trim());
    }
}