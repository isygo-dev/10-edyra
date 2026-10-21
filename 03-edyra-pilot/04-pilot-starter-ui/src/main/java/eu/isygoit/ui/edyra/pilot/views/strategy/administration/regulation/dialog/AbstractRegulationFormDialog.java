package eu.isygoit.ui.edyra.pilot.views.strategy.administration.regulation.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.RegulationServiceApi;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.enums.*;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.DatePeriodBinder;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.panels.RegulationsPanel;

/**
 * Shared form of the regulation create/update dialogs: every editable
 * {@link RegulationDto} field is declared here once, in three tabs
 * (identification &amp; metadata, payload, scope &amp; versioning). {@code id}
 * is never shown, {@code code} is always read-only (assigned by the server) and
 * {@code scriptHash} is server-computed (shown in the details dialog only).
 *
 * <p>The payload section switches between the VALUE and SCRIPT groups with the
 * mode. When {@code identityReadOnly} is set (update), {@code category},
 * {@code key} and {@code scopeType} are immutable: they are rendered read-only
 * and never written back to the DTO. Subclasses only decide how the DTO is
 * persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor,
 * once their own fields are assigned.
 */
abstract class AbstractRegulationFormDialog extends PilotActionDialog {

    /**
     * Initial and minimum heights of the resizable payload editors.
     */
    private static final String VALUE_HEIGHT = "7.5rem";
    private static final String VALUE_MIN_HEIGHT = "5rem";
    private static final String SCRIPT_HEIGHT = "13.75rem";
    private static final String SCRIPT_MIN_HEIGHT = "7.5rem";

    final RegulationsPanel parentView;
    final RegulationServiceApi service;
    private final String messagePrefix;
    private final boolean identityReadOnly;

    /* identification */
    ComboBox<IEnumRegulationCategory.Types> categoryCombo;
    TextField keyField;
    TextField codeField;

    /* payload */
    ComboBox<IEnumRegulationMode.Types> modeCombo;
    ComboBox<IEnumRegulationValueType.Types> valueTypeCombo;
    TextArea valueField;
    ComboBox<IEnumScriptLanguage.Types> scriptLanguageCombo;
    TextArea scriptField;
    TextField inputTypeField;
    TextField outputTypeField;
    FormLayout valueGroup;
    FormLayout scriptGroup;

    /* scope & versioning */
    ComboBox<IEnumRegulationScopeType.Types> scopeTypeCombo;
    TextField scopeRefField;
    DatePicker effectiveFromPicker;
    DatePicker effectiveToPicker;

    /* metadata */
    TextField descriptionField;
    Checkbox activeCheckbox;

    AbstractRegulationFormDialog(String title,
                                 Runnable onSuccess,
                                 String messagePrefix,
                                 boolean identityReadOnly,
                                 RegulationsPanel parentView,
                                 RegulationServiceApi service) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.identityReadOnly = identityReadOnly;
        this.parentView = parentView;
        this.service = service;
    }

    /* ══════════════════════════════════════════════════════════════
     * Hooks
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Enables vertical resize on the native {@code <textarea>} inside the Vaadin
     * web component so the user can drag the bottom-right handle at runtime.
     * Heights are rem constants.
     */
    private static void makeResizable(TextArea field, String initialHeight, String minHeight) {
        field.setHeight(initialHeight);
        field.setMinHeight(minHeight);
        field.getElement().executeJs(
                "const root = this;"
                        + "const ta = root.shadowRoot && root.shadowRoot.querySelector('textarea')"
                        + "         ? root.shadowRoot.querySelector('textarea')"
                        + "         : root.querySelector('textarea');"
                        + "if (ta) {"
                        + "  ta.style.resize = 'vertical';"
                        + "  ta.style.overflow = 'auto';"
                        + "  ta.style.minHeight = '" + minHeight + "';"
                        + "}");
    }

    /**
     * Null to empty string (required by {@code TextField.setValue}).
     */
    private static String nz(String s) {
        return s == null ? "" : s;
    }

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Blank to null, otherwise trimmed. Used before writing into the DTO.
     */
    private static String trim(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    /**
     * The DTO that receives the form values on save.
     */
    abstract RegulationDto target();

    /**
     * Persists the DTO; returns false after appending an error message.
     */
    abstract boolean persist(RegulationDto dto);

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_L);

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(buildTabs());
        add(root);
    }

    private Component buildTabs() {
        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("regulation.section.identity")), buildIdentificationTab());
        tabs.add(new Tab(I18n.t("regulation.section.payload")), buildPayloadSection());
        tabs.add(new Tab(I18n.t("regulation.section.scope")), buildScopeSection());
        return tabs;
    }

    private Component buildIdentificationTab() {
        VerticalLayout tab = PilotDialogLayout.stack();
        tab.add(buildIdentitySection(), buildMetadataSection());
        return tab;
    }

    private VerticalLayout buildIdentitySection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("regulation.section.identity"), VaadinIcon.INFO_CIRCLE);
        FormLayout form = PilotDialogLayout.responsiveForm();

        categoryCombo = new ComboBox<>(I18n.t("regulation.field.category"));
        categoryCombo.setItems(IEnumRegulationCategory.Types.values());
        categoryCombo.setItemLabelGenerator(e -> PilotEnumTag.label(e, "regulation.category"));
        PilotEnumTag.useTagRenderer(categoryCombo, "regulation.category");
        categoryCombo.setRequired(true);
        categoryCombo.setReadOnly(identityReadOnly);
        categoryCombo.setWidthFull();

        keyField = new TextField(I18n.t("regulation.field.key"));
        keyField.setRequired(true);
        keyField.setPlaceholder("grading.passing-grade");
        keyField.setHelperText(I18n.t("regulation.field.key.helper"));
        keyField.setReadOnly(identityReadOnly);
        keyField.setWidthFull();

        codeField = new TextField(I18n.t("regulation.field.code"));
        codeField.setReadOnly(true);
        codeField.setWidthFull();

        form.add(categoryCombo, keyField, codeField);
        section.add(form);
        return section;
    }

    private VerticalLayout buildMetadataSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("regulation.section.metadata"), VaadinIcon.FILE_TEXT);
        FormLayout form = PilotDialogLayout.responsiveForm();

        descriptionField = new TextField(I18n.t("regulation.field.description"));
        descriptionField.setWidthFull();

        activeCheckbox = new Checkbox(I18n.t("regulation.field.active"));
        activeCheckbox.setValue(true);
        activeCheckbox.setHelperText(I18n.t("regulation.field.active.helper"));

        form.add(descriptionField, activeCheckbox);
        form.setColspan(descriptionField, 2);
        form.setColspan(activeCheckbox, 2);
        section.add(form);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    private VerticalLayout buildPayloadSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("regulation.section.payload"), VaadinIcon.EDIT);

        /* Mode selector: drives the whole section. */
        modeCombo = new ComboBox<>(I18n.t("regulation.field.mode"));
        modeCombo.setItems(IEnumRegulationMode.Types.values());
        modeCombo.setItemLabelGenerator(e -> PilotEnumTag.label(e, "regulation.mode"));
        PilotEnumTag.useTagRenderer(modeCombo, "regulation.mode");
        modeCombo.setValue(IEnumRegulationMode.Types.VALUE);
        modeCombo.setRequired(true);
        modeCombo.setWidthFull();
        modeCombo.setHelperText(I18n.t("regulation.field.mode.helper"));

        /* VALUE group. */
        valueTypeCombo = new ComboBox<>(I18n.t("regulation.field.valueType"));
        valueTypeCombo.setItems(IEnumRegulationValueType.Types.values());
        valueTypeCombo.setItemLabelGenerator(e -> PilotEnumTag.label(e, "regulation.valueType"));
        PilotEnumTag.useTagRenderer(valueTypeCombo, "regulation.valueType");
        valueTypeCombo.setValue(IEnumRegulationValueType.Types.STRING);
        valueTypeCombo.setWidthFull();

        valueField = PilotDialogLayout.tall(new TextArea(I18n.t("regulation.field.value")));
        valueField.setRequired(true);
        valueField.addClassName("regulation-form__code");
        makeResizable(valueField, VALUE_HEIGHT, VALUE_MIN_HEIGHT);

        valueGroup = PilotDialogLayout.responsiveForm();
        valueGroup.add(valueTypeCombo, valueField);
        valueGroup.setColspan(valueTypeCombo, 2);
        valueGroup.setColspan(valueField, 2);

        /* SCRIPT group. */
        scriptLanguageCombo = new ComboBox<>(I18n.t("regulation.field.scriptLanguage"));
        scriptLanguageCombo.setItems(IEnumScriptLanguage.Types.values());
        scriptLanguageCombo.setItemLabelGenerator(e -> PilotEnumTag.label(e, "regulation.scriptLanguage"));
        PilotEnumTag.useTagRenderer(scriptLanguageCombo, "regulation.scriptLanguage");
        scriptLanguageCombo.setValue(IEnumScriptLanguage.Types.SPEL);
        scriptLanguageCombo.setWidthFull();

        scriptField = PilotDialogLayout.tall(new TextArea(I18n.t("regulation.field.script")));
        scriptField.addClassName("regulation-form__code");
        scriptField.setHelperText(I18n.t("regulation.field.script.helper"));
        makeResizable(scriptField, SCRIPT_HEIGHT, SCRIPT_MIN_HEIGHT);

        inputTypeField = new TextField(I18n.t("regulation.field.inputType"));
        inputTypeField.setPlaceholder("com.edyra.rules.absence.AbsenceInput");
        inputTypeField.setWidthFull();

        outputTypeField = new TextField(I18n.t("regulation.field.outputType"));
        outputTypeField.setPlaceholder("com.edyra.rules.absence.AbsenceOutput");
        outputTypeField.setWidthFull();

        scriptGroup = PilotDialogLayout.responsiveForm();
        scriptGroup.add(scriptLanguageCombo, scriptField, inputTypeField, outputTypeField);
        scriptGroup.setColspan(scriptLanguageCombo, 2);
        scriptGroup.setColspan(scriptField, 2);
        scriptGroup.setVisible(false);

        modeCombo.addValueChangeListener(e -> toggleMode(e.getValue()));

        section.add(modeCombo, valueGroup, scriptGroup);
        return section;
    }

    private VerticalLayout buildScopeSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("regulation.section.scope"), VaadinIcon.CROSSHAIRS);
        FormLayout form = PilotDialogLayout.responsiveForm();

        scopeTypeCombo = new ComboBox<>(I18n.t("regulation.field.scopeType"));
        scopeTypeCombo.setItems(IEnumRegulationScopeType.Types.values());
        scopeTypeCombo.setItemLabelGenerator(e -> PilotEnumTag.label(e, "regulation.scopeType"));
        PilotEnumTag.useTagRenderer(scopeTypeCombo, "regulation.scopeType");
        scopeTypeCombo.setValue(IEnumRegulationScopeType.Types.TENANT);
        scopeTypeCombo.setRequired(true);
        scopeTypeCombo.setReadOnly(identityReadOnly);
        scopeTypeCombo.setWidthFull();
        scopeTypeCombo.setHelperText(I18n.t("regulation.field.scopeType.helper"));
        scopeTypeCombo.addValueChangeListener(e -> {
            boolean tenant = e.getValue() == IEnumRegulationScopeType.Types.TENANT;
            scopeRefField.setEnabled(!tenant);
            if (tenant) {
                scopeRefField.clear();
            }
        });

        scopeRefField = new TextField(I18n.t("regulation.field.scopeRef"));
        scopeRefField.setPlaceholder("INST-001 / 2025-2026 / LYC / 6A");
        scopeRefField.setEnabled(false);
        scopeRefField.setWidthFull();

        effectiveFromPicker = new DatePicker(I18n.t("regulation.field.effectiveFrom"));
        effectiveFromPicker.setWidthFull();
        effectiveFromPicker.setHelperText(I18n.t("regulation.field.effectiveFrom.helper"));
        MaskedDatePicker.applyMask(effectiveFromPicker);

        effectiveToPicker = new DatePicker(I18n.t("regulation.field.effectiveTo"));
        effectiveToPicker.setWidthFull();
        effectiveToPicker.setHelperText(I18n.t("regulation.field.effectiveTo.helper"));
        MaskedDatePicker.applyMask(effectiveToPicker);

        DatePeriodBinder.bind(effectiveFromPicker, effectiveToPicker);

        form.add(scopeTypeCombo, scopeRefField, effectiveFromPicker, effectiveToPicker);
        section.add(form);
        return section;
    }

    /**
     * Shows the VALUE or SCRIPT group and moves the required marker with it.
     */
    private void toggleMode(IEnumRegulationMode.Types mode) {
        boolean script = mode == IEnumRegulationMode.Types.SCRIPT;
        valueGroup.setVisible(!script);
        scriptGroup.setVisible(script);
        valueField.setRequired(!script);
        scriptField.setRequired(script);
    }

    /* ══════════════════════════════════════════════════════════════
     * Save
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Fills the form from an existing regulation (update flow).
     */
    final void fillFrom(RegulationDto dto) {
        categoryCombo.setValue(dto.getCategory());
        keyField.setValue(nz(dto.getKey()));
        codeField.setValue(nz(dto.getCode()));
        scopeTypeCombo.setValue(dto.getScopeType());

        // Scope ref is null for TENANT: the field stays disabled and empty.
        scopeRefField.setValue(nz(dto.getScopeRef()));
        scopeRefField.setEnabled(dto.getScopeType() != IEnumRegulationScopeType.Types.TENANT);

        modeCombo.setValue(dto.getMode() != null ? dto.getMode() : IEnumRegulationMode.Types.VALUE);

        valueTypeCombo.setValue(dto.getValueType());
        valueField.setValue(nz(dto.getValue()));

        scriptLanguageCombo.setValue(dto.getScriptLanguage());
        scriptField.setValue(nz(dto.getScript()));
        inputTypeField.setValue(nz(dto.getInputType()));
        outputTypeField.setValue(nz(dto.getOutputType()));

        effectiveFromPicker.setValue(dto.getEffectiveFrom());
        effectiveToPicker.setValue(dto.getEffectiveTo());

        descriptionField.setValue(nz(dto.getDescription()));
        activeCheckbox.setValue(dto.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED);

        toggleMode(modeCombo.getValue());
    }

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Copies the form values into the DTO. {@code id}, {@code code} and
     * {@code scriptHash} are left untouched; the immutable identity fields are
     * only written on create.
     */
    private void applyTo(RegulationDto dto) {
        boolean script = modeCombo.getValue() == IEnumRegulationMode.Types.SCRIPT;

        if (!identityReadOnly) {
            dto.setCategory(categoryCombo.getValue());
            dto.setKey(keyField.getValue().trim());
            dto.setScopeType(scopeTypeCombo.getValue());
        }

        dto.setMode(modeCombo.getValue());
        dto.setValueType(script ? null : valueTypeCombo.getValue());
        dto.setValue(script ? null : trim(valueField.getValue()));
        dto.setScriptLanguage(script ? scriptLanguageCombo.getValue() : null);
        dto.setScript(script ? scriptField.getValue() : null);
        dto.setInputType(script ? trim(inputTypeField.getValue()) : null);
        dto.setOutputType(script ? trim(outputTypeField.getValue()) : null);

        // The scope reference must be null when the scope is TENANT.
        dto.setScopeRef(dto.getScopeType() == IEnumRegulationScopeType.Types.TENANT
                ? null
                : trim(scopeRefField.getValue()));
        dto.setEffectiveFrom(effectiveFromPicker.getValue());
        dto.setEffectiveTo(effectiveToPicker.getValue());

        dto.setDescription(trim(descriptionField.getValue()));
        dto.setStatus(activeCheckbox.getValue()
                ? IEnumEnabledBinaryStatus.Types.ENABLED
                : IEnumEnabledBinaryStatus.Types.DISABLED);
    }

    private boolean isValid() {
        if (modeCombo.getValue() == null
                || (!identityReadOnly
                && (categoryCombo.getValue() == null
                || isBlank(keyField.getValue())
                || scopeTypeCombo.getValue() == null))) {
            append(I18n.t("regulation.error.fields.required"));
            return false;
        }

        boolean script = modeCombo.getValue() == IEnumRegulationMode.Types.SCRIPT;

        if (!script && isBlank(valueField.getValue())) {
            append(I18n.t("regulation.error.value.required"));
            return false;
        }
        if (script && (isBlank(scriptField.getValue())
                || isBlank(inputTypeField.getValue())
                || isBlank(outputTypeField.getValue()))) {
            append(I18n.t("regulation.error.script.required"));
            return false;
        }
        if (effectiveFromPicker.getValue() != null && effectiveToPicker.getValue() != null
                && effectiveToPicker.getValue().isBefore(effectiveFromPicker.getValue())) {
            append("Expiry date must not be before effective date");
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
            RegulationDto dto = target();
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
