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

import java.util.Arrays;

public class CreateRegulationDialog extends BaseActionDialog {

    private final RegulationsPanel parentView;
    private final RegulationServiceApi service;

    // ─── Identification ────────────────────────────────────────────
    private ComboBox<IEnumRegulationCategory.Types> categoryCombo;
    private TextField keyField;

    // ─── Mode ──────────────────────────────────────────────────────
    private ComboBox<IEnumRegulationMode.Types> modeCombo;

    // ─── VALUE payload ─────────────────────────────────────────────
    private ComboBox<IEnumRegulationValueType.Types> valueTypeCombo;
    private TextArea valueField;
    private VerticalLayout valueSection;

    // ─── SCRIPT payload ────────────────────────────────────────────
    private ComboBox<IEnumScriptLanguage.Types> scriptLanguageCombo;
    private TextArea scriptField;
    private TextField inputTypeField;
    private TextField outputTypeField;
    private VerticalLayout scriptSection;

    // ─── Scope ─────────────────────────────────────────────────────
    private ComboBox<IEnumRegulationScopeType.Types> scopeTypeCombo;
    private TextField scopeRefField;

    // ─── Versioning ────────────────────────────────────────────────
    private DatePicker effectiveFromPicker;
    private DatePicker effectiveToPicker;

    // ─── Metadata ──────────────────────────────────────────────────
    private TextField descriptionField;
    private Checkbox activeCheckbox;

    public CreateRegulationDialog(RegulationsPanel parentView,
                                  RegulationServiceApi service,
                                  Runnable onSuccess) {
        super(I18n.t("regulation.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;

        setOkButtonText(I18n.t("regulation.dialog.create.button"));
        setWidth("720px");
        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );
        form.setWidthFull();

        // ─── Identification ────────────────────────────────────────
        categoryCombo = new ComboBox<>(I18n.t("regulation.field.category"));
        categoryCombo.setItems(IEnumRegulationCategory.Types.values());
        categoryCombo.setItemLabelGenerator(Enum::name);
        categoryCombo.setRequired(true);

        keyField = new TextField(I18n.t("regulation.field.key"));
        keyField.setRequired(true);
        keyField.setPlaceholder("grading.passing-grade");
        keyField.setHelperText(I18n.t("regulation.field.key.helper"));

        // ─── Mode ──────────────────────────────────────────────────
        modeCombo = new ComboBox<>(I18n.t("regulation.field.mode"));
        modeCombo.setItems(IEnumRegulationMode.Types.values());
        modeCombo.setItemLabelGenerator(Enum::name);
        modeCombo.setValue(IEnumRegulationMode.Types.VALUE);
        modeCombo.setRequired(true);
        modeCombo.addValueChangeListener(e -> toggleMode(e.getValue()));

        // ─── VALUE payload ─────────────────────────────────────────
        valueTypeCombo = new ComboBox<>(I18n.t("regulation.field.valueType"));
        valueTypeCombo.setItems(IEnumRegulationValueType.Types.values());
        valueTypeCombo.setItemLabelGenerator(Enum::name);
        valueTypeCombo.setValue(IEnumRegulationValueType.Types.STRING);

        valueField = new TextArea(I18n.t("regulation.field.value"));
        valueField.setMinHeight("90px");
        valueField.setRequired(true);

        valueSection = new VerticalLayout(valueTypeCombo, valueField);
        valueSection.setPadding(false);
        valueSection.setSpacing(true);
        valueSection.setWidthFull();

        // ─── SCRIPT payload ────────────────────────────────────────
        scriptLanguageCombo = new ComboBox<>(I18n.t("regulation.field.scriptLanguage"));
        scriptLanguageCombo.setItems(IEnumScriptLanguage.Types.values());
        scriptLanguageCombo.setItemLabelGenerator(Enum::name);
        scriptLanguageCombo.setValue(IEnumScriptLanguage.Types.SPEL);

        scriptField = new TextArea(I18n.t("regulation.field.script"));
        scriptField.setMinHeight("140px");
        scriptField.setWidthFull();

        inputTypeField = new TextField(I18n.t("regulation.field.inputType"));
        inputTypeField.setPlaceholder("com.edyra.rules.absence.AbsenceInput");

        outputTypeField = new TextField(I18n.t("regulation.field.outputType"));
        outputTypeField.setPlaceholder("com.edyra.rules.absence.AbsenceOutput");

        scriptSection = new VerticalLayout(
                scriptLanguageCombo, scriptField, inputTypeField, outputTypeField);
        scriptSection.setPadding(false);
        scriptSection.setSpacing(true);
        scriptSection.setWidthFull();
        scriptSection.setVisible(false);

        // ─── Scope ─────────────────────────────────────────────────
        scopeTypeCombo = new ComboBox<>(I18n.t("regulation.field.scopeType"));
        scopeTypeCombo.setItems(IEnumRegulationScopeType.Types.values());
        scopeTypeCombo.setItemLabelGenerator(Enum::name);
        scopeTypeCombo.setValue(IEnumRegulationScopeType.Types.TENANT);
        scopeTypeCombo.setRequired(true);
        scopeTypeCombo.addValueChangeListener(e ->
                scopeRefField.setEnabled(e.getValue() != IEnumRegulationScopeType.Types.TENANT));

        scopeRefField = new TextField(I18n.t("regulation.field.scopeRef"));
        scopeRefField.setPlaceholder("INST-001 / 2025-2026 / LYC / 6A");
        scopeRefField.setEnabled(false);

        // ─── Versioning ────────────────────────────────────────────
        effectiveFromPicker = new DatePicker(I18n.t("regulation.field.effectiveFrom"));
        effectiveToPicker   = new DatePicker(I18n.t("regulation.field.effectiveTo"));

        // ─── Metadata ──────────────────────────────────────────────
        descriptionField = new TextField(I18n.t("regulation.field.description"));
        descriptionField.setWidthFull();

        activeCheckbox = new Checkbox(I18n.t("regulation.field.active"));
        activeCheckbox.setValue(true);

        // ─── Layout ────────────────────────────────────────────────
        form.add(categoryCombo, keyField);
        form.add(modeCombo);
        form.setColspan(modeCombo, 2);

        form.add(valueSection);
        form.setColspan(valueSection, 2);

        form.add(scriptSection);
        form.setColspan(scriptSection, 2);

        form.add(scopeTypeCombo, scopeRefField);
        form.add(effectiveFromPicker, effectiveToPicker);
        form.add(descriptionField);
        form.setColspan(descriptionField, 2);
        form.add(activeCheckbox);
        form.setColspan(activeCheckbox, 2);

        add(form);
    }

    private void toggleMode(IEnumRegulationMode.Types mode) {
        boolean script = mode == IEnumRegulationMode.Types.SCRIPT;
        valueSection.setVisible(!script);
        scriptSection.setVisible(script);
        valueField.setRequired(!script);
        scriptField.setRequired(script);
    }

    @Override
    protected boolean onOk() {
        if (categoryCombo.getValue() == null
                || keyField.getValue() == null || keyField.getValue().isBlank()
                || modeCombo.getValue() == null
                || scopeTypeCombo.getValue() == null) {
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
            RegulationDto dto = RegulationDto.builder()
                    .category(categoryCombo.getValue())
                    .key(keyField.getValue().trim())
                    .mode(modeCombo.getValue())
                    .valueType(script ? null : valueTypeCombo.getValue())
                    .value(script ? null : valueField.getValue().trim())
                    .scriptLanguage(script ? scriptLanguageCombo.getValue() : null)
                    .script(script ? scriptField.getValue() : null)
                    .inputType(script ? safeTrim(inputTypeField.getValue()) : null)
                    .outputType(script ? safeTrim(outputTypeField.getValue()) : null)
                    .scopeType(scopeTypeCombo.getValue())
                    .scopeRef(scopeTypeCombo.getValue() == IEnumRegulationScopeType.Types.TENANT
                            ? null : safeTrim(scopeRefField.getValue()))
                    .effectiveFrom(effectiveFromPicker.getValue())
                    .effectiveTo(effectiveToPicker.getValue())
                    .description(safeTrim(descriptionField.getValue()))
                    .active(activeCheckbox.getValue())
                    .build();

            ResponseEntity<RegulationDto> response = service.create(dto);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("regulation.dialog.create.error",
                        "HTTP " + response.getStatusCode()));
                return false;
            }
            append(I18n.t("regulation.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("regulation.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    private static String safeTrim(String s) {
        return s == null ? null : (s.isBlank() ? null : s.trim());
    }
}