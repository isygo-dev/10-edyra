package eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.api.RegulationServiceApi;
import eu.isygoit.enums.*;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.RegulationsPanel;

/**
 * Shared form dialog for creating or updating a regulation.
 * <p>
 * Provides a consistent sectioned layout, a dynamic VALUE / SCRIPT payload
 * switch, and a runtime-resizable script editor. Subclasses only supply the
 * title, the identity read-only flag, and the persistence logic.
 */
public abstract class AbstractRegulationFormDialog extends PilotActionDialog {

    protected final RegulationsPanel parentView;
    protected final RegulationServiceApi service;

    // ─── Identification ────────────────────────────────────────────
    protected ComboBox<IEnumRegulationCategory.Types> categoryCombo;
    protected TextField keyField;
    protected TextField codeField;

    // ─── Payload ───────────────────────────────────────────────────
    protected ComboBox<IEnumRegulationMode.Types> modeCombo;

    // VALUE payload
    protected ComboBox<IEnumRegulationValueType.Types> valueTypeCombo;
    protected TextArea valueField;

    // SCRIPT payload
    protected ComboBox<IEnumScriptLanguage.Types> scriptLanguageCombo;
    protected TextArea scriptField;
    protected TextField inputTypeField;
    protected TextField outputTypeField;

    // Dynamic groups
    protected Div valueGroup;
    protected Div scriptGroup;

    // ─── Scope & versioning ────────────────────────────────────────
    protected ComboBox<IEnumRegulationScopeType.Types> scopeTypeCombo;
    protected TextField scopeRefField;
    protected DatePicker effectiveFromPicker;
    protected DatePicker effectiveToPicker;

    // ─── Metadata ──────────────────────────────────────────────────
    protected TextField descriptionField;
    protected Checkbox activeCheckbox;

    // ==================================================================
    // Constructor
    // ==================================================================

    protected AbstractRegulationFormDialog(String title,
                                           RegulationsPanel parentView,
                                           RegulationServiceApi service,
                                           Runnable onSuccess,
                                           boolean identityReadOnly) {
        super(title, onSuccess);
        this.parentView = parentView;
        this.service = service;

        setWidth("840px");
        setMaxWidth("95%");
        buildForm(identityReadOnly);
    }

    // ==================================================================
    // Form construction
    // ==================================================================

    private static FormLayout newGrid() {
        FormLayout grid = new FormLayout();
        grid.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("640px", 2)
        );
        grid.setWidthFull();
        grid.addClassName("regulation-form__grid");
        return grid;
    }

    // ─── Section: Identification ───────────────────────────────────

    private static Div section(String title, VaadinIcon icon, Component body) {
        Div section = new Div();
        section.addClassName("regulation-form__section");
        section.setWidthFull();

        HorizontalLayout header = new HorizontalLayout();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setSpacing(true);
        header.addClassName("regulation-form__section-header");

        Icon ic = icon.create();
        ic.setSize("16px");
        ic.addClassName("regulation-form__section-icon");

        H4 titleComp = new H4(title);
        titleComp.addClassName(LumoUtility.Margin.NONE);
        titleComp.addClassName("regulation-form__section-title");

        header.add(ic, titleComp);
        section.add(header, body);
        return section;
    }

    // ─── Section: Payload (VALUE + SCRIPT, dynamic) ────────────────

    /**
     * Enables vertical resize on the native {@code <textarea>} inside the
     * Vaadin web component so the user can drag the bottom-right handle at
     * runtime. Initial and minimum heights are applied via CSS.
     */
    private static void makeResizable(TextArea field, String initialHeight, String minHeight) {
        field.setHeight(initialHeight);
        field.setMinHeight(minHeight);
        field.getElement().executeJs(
                "const root = this;" +
                        "const ta = root.shadowRoot && root.shadowRoot.querySelector('textarea')" +
                        "         ? root.shadowRoot.querySelector('textarea')" +
                        "         : root.querySelector('textarea');" +
                        "if (ta) {" +
                        "  ta.style.resize = 'vertical';" +
                        "  ta.style.overflow = 'auto';" +
                        "  ta.style.minHeight = '" + minHeight + "';" +
                        "}"
        );
    }

    // ─── Section: Scope & versioning ───────────────────────────────

    /**
     * Null → empty string. Required by Vaadin {@code TextField.setValue}.
     */
    protected static String nz(String s) {
        return s == null ? "" : s;
    }

    // ─── Section: Metadata ─────────────────────────────────────────

    /**
     * Blank → null. Used before writing into the DTO.
     */
    protected static String trim(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    // ==================================================================
    // Section & grid builders
    // ==================================================================

    protected static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private void buildForm(boolean identityReadOnly) {
        Div root = new Div();
        root.addClassName("regulation-form");
        root.setWidthFull();

        root.add(buildIdentificationSection(identityReadOnly));
        root.add(buildPayloadSection());
        root.add(buildScopeSection(identityReadOnly));
        root.add(buildMetadataSection());

        add(root);
    }

    // ==================================================================
    // Runtime-resizable TextArea
    // ==================================================================

    private Component buildIdentificationSection(boolean readOnly) {
        categoryCombo = new ComboBox<>(I18n.t("regulation.field.category"));
        categoryCombo.setItems(IEnumRegulationCategory.Types.values());
        categoryCombo.setItemLabelGenerator(I18n::enumLabel);
        categoryCombo.setRequired(true);
        categoryCombo.setReadOnly(readOnly);
        categoryCombo.setWidthFull();

        keyField = new TextField(I18n.t("regulation.field.key"));
        keyField.setRequired(true);
        keyField.setPlaceholder("grading.passing-grade");
        keyField.setHelperText(I18n.t("regulation.field.key.helper"));
        keyField.setReadOnly(readOnly);
        keyField.setWidthFull();

        codeField = new TextField("Code");
        codeField.setReadOnly(true);
        codeField.setWidthFull();

        FormLayout grid = newGrid();
        grid.add(categoryCombo, keyField, codeField);

        return section(
                I18n.t("regulation.section.identity"),
                VaadinIcon.INFO_CIRCLE,
                grid);
    }

    // ==================================================================
    // Mode switch
    // ==================================================================

    private Component buildPayloadSection() {
        // ── Mode selector (drives the whole section) ──────────────
        modeCombo = new ComboBox<>(I18n.t("regulation.field.mode"));
        modeCombo.setItems(IEnumRegulationMode.Types.values());
        modeCombo.setItemLabelGenerator(I18n::enumLabel);
        modeCombo.setValue(IEnumRegulationMode.Types.VALUE);
        modeCombo.setRequired(true);
        modeCombo.setWidthFull();
        modeCombo.setHelperText(I18n.t("regulation.field.mode.helper"));

        // ── VALUE group ────────────────────────────────────────────
        valueTypeCombo = new ComboBox<>(I18n.t("regulation.field.valueType"));
        valueTypeCombo.setItems(IEnumRegulationValueType.Types.values());
        valueTypeCombo.setItemLabelGenerator(I18n::enumLabel);
        valueTypeCombo.setValue(IEnumRegulationValueType.Types.STRING);
        valueTypeCombo.setWidthFull();

        valueField = new TextArea(I18n.t("regulation.field.value"));
        valueField.setWidthFull();
        valueField.setRequired(true);
        valueField.addClassName("regulation-form__code");
        makeResizable(valueField, "120px", "80px");

        FormLayout valueGrid = newGrid();
        valueGrid.add(valueTypeCombo);
        valueGrid.setColspan(valueTypeCombo, 2);
        valueGrid.add(valueField);
        valueGrid.setColspan(valueField, 2);

        valueGroup = new Div(valueGrid);
        valueGroup.addClassName("regulation-form__payload-group");
        valueGroup.setWidthFull();

        // ── SCRIPT group ───────────────────────────────────────────
        scriptLanguageCombo = new ComboBox<>(I18n.t("regulation.field.scriptLanguage"));
        scriptLanguageCombo.setItems(IEnumScriptLanguage.Types.values());
        scriptLanguageCombo.setItemLabelGenerator(I18n::enumLabel);
        scriptLanguageCombo.setValue(IEnumScriptLanguage.Types.SPEL);
        scriptLanguageCombo.setWidthFull();

        scriptField = new TextArea(I18n.t("regulation.field.script"));
        scriptField.setWidthFull();
        scriptField.addClassName("regulation-form__code");
        scriptField.setHelperText(I18n.t("regulation.field.script.helper"));
        makeResizable(scriptField, "220px", "120px");

        inputTypeField = new TextField(I18n.t("regulation.field.inputType"));
        inputTypeField.setPlaceholder("com.edyra.rules.absence.AbsenceInput");
        inputTypeField.setWidthFull();

        outputTypeField = new TextField(I18n.t("regulation.field.outputType"));
        outputTypeField.setPlaceholder("com.edyra.rules.absence.AbsenceOutput");
        outputTypeField.setWidthFull();

        FormLayout scriptGrid = newGrid();
        scriptGrid.add(scriptLanguageCombo);
        scriptGrid.setColspan(scriptLanguageCombo, 2);
        scriptGrid.add(scriptField);
        scriptGrid.setColspan(scriptField, 2);
        scriptGrid.add(inputTypeField, outputTypeField);

        scriptGroup = new Div(scriptGrid);
        scriptGroup.addClassName("regulation-form__payload-group");
        scriptGroup.setWidthFull();
        scriptGroup.setVisible(false);

        // ── Wire mode → visibility ─────────────────────────────────
        modeCombo.addValueChangeListener(e -> toggleMode(e.getValue()));

        // ── Assemble ───────────────────────────────────────────────
        Div body = new Div(modeCombo, valueGroup, scriptGroup);
        body.addClassName("regulation-form__payload-body");
        body.setWidthFull();

        return section(
                I18n.t("regulation.section.payload"),
                VaadinIcon.EDIT,
                body);
    }

    // ==================================================================
    // Helpers
    // ==================================================================

    private Component buildScopeSection(boolean scopeTypeReadOnly) {
        scopeTypeCombo = new ComboBox<>(I18n.t("regulation.field.scopeType"));
        scopeTypeCombo.setItems(IEnumRegulationScopeType.Types.values());
        scopeTypeCombo.setItemLabelGenerator(I18n::enumLabel);
        scopeTypeCombo.setValue(IEnumRegulationScopeType.Types.TENANT);
        scopeTypeCombo.setRequired(true);
        scopeTypeCombo.setReadOnly(scopeTypeReadOnly);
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

        effectiveToPicker = new DatePicker(I18n.t("regulation.field.effectiveTo"));
        effectiveToPicker.setWidthFull();
        effectiveToPicker.setHelperText(I18n.t("regulation.field.effectiveTo.helper"));

        FormLayout grid = newGrid();
        grid.add(scopeTypeCombo, scopeRefField);
        grid.add(effectiveFromPicker, effectiveToPicker);

        return section(
                I18n.t("regulation.section.scope"),
                VaadinIcon.CROSSHAIRS,
                grid);
    }

    private Component buildMetadataSection() {
        descriptionField = new TextField(I18n.t("regulation.field.description"));
        descriptionField.setWidthFull();

        activeCheckbox = new Checkbox(I18n.t("regulation.field.active"));
        activeCheckbox.setValue(true);
        activeCheckbox.setHelperText(I18n.t("regulation.field.active.helper"));

        FormLayout grid = newGrid();
        grid.add(descriptionField);
        grid.setColspan(descriptionField, 2);
        grid.add(activeCheckbox);
        grid.setColspan(activeCheckbox, 2);

        return section(
                I18n.t("regulation.section.metadata"),
                VaadinIcon.FILE_TEXT,
                grid);
    }

    protected void toggleMode(IEnumRegulationMode.Types mode) {
        boolean script = mode == IEnumRegulationMode.Types.SCRIPT;
        valueGroup.setVisible(!script);
        scriptGroup.setVisible(script);
        valueField.setRequired(!script);
        scriptField.setRequired(script);
    }
}