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
import eu.isygoit.enums.IEnumRegulationCategory;
import eu.isygoit.enums.IEnumRegulationMode;
import eu.isygoit.enums.IEnumRegulationScopeType;
import eu.isygoit.enums.IEnumRegulationValueType;
import eu.isygoit.enums.IEnumScriptLanguage;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.RegulationsPanel;

/**
 * Shared form dialog for creating / updating a regulation.
 * <p>
 * Provides a consistent sectioned layout, a VALUE / SCRIPT dynamic switch,
 * and a runtime-resizable script editor. Subclasses only provide
 * the title, the identity read-only flag, and the persistence logic.
 */
public abstract class AbstractRegulationFormDialog extends BaseActionDialog {

    protected final RegulationsPanel parentView;
    protected final RegulationServiceApi service;

    // ─── Identification ────────────────────────────────────────────
    protected ComboBox<IEnumRegulationCategory.Types> categoryCombo;
    protected TextField keyField;

    // ─── Mode ──────────────────────────────────────────────────────
    protected ComboBox<IEnumRegulationMode.Types> modeCombo;

    // ─── VALUE payload ─────────────────────────────────────────────
    protected ComboBox<IEnumRegulationValueType.Types> valueTypeCombo;
    protected TextArea valueField;
    protected Div valueSection;

    // ─── SCRIPT payload ────────────────────────────────────────────
    protected ComboBox<IEnumScriptLanguage.Types> scriptLanguageCombo;
    protected TextArea scriptField;
    protected TextField inputTypeField;
    protected TextField outputTypeField;
    protected Div scriptSection;

    // ─── Scope ─────────────────────────────────────────────────────
    protected ComboBox<IEnumRegulationScopeType.Types> scopeTypeCombo;
    protected TextField scopeRefField;

    // ─── Versioning ────────────────────────────────────────────────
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

        setWidth("820px");
        setMaxWidth("94%");
        buildForm(identityReadOnly);
    }

    // ==================================================================
    // Form construction
    // ==================================================================

    private void buildForm(boolean identityReadOnly) {
        Div root = new Div();
        root.addClassName("regulation-form");
        root.setWidthFull();

        root.add(buildIdentificationSection(identityReadOnly));
        root.add(buildPayloadSections());
        root.add(buildScopeSection(identityReadOnly));
        root.add(buildMetadataSection());

        add(root);
    }

    // ─── Section: Identification ────────────────────────────────────

    private Component buildIdentificationSection(boolean readOnly) {
        categoryCombo = new ComboBox<>(I18n.t("regulation.field.category"));
        categoryCombo.setItems(IEnumRegulationCategory.Types.values());
        categoryCombo.setItemLabelGenerator(Enum::name);
        categoryCombo.setRequired(true);
        categoryCombo.setReadOnly(readOnly);
        categoryCombo.setWidthFull();

        keyField = new TextField(I18n.t("regulation.field.key"));
        keyField.setRequired(true);
        keyField.setPlaceholder("grading.passing-grade");
        keyField.setHelperText(I18n.t("regulation.field.key.helper"));
        keyField.setReadOnly(readOnly);
        keyField.setWidthFull();

        modeCombo = new ComboBox<>(I18n.t("regulation.field.mode"));
        modeCombo.setItems(IEnumRegulationMode.Types.values());
        modeCombo.setItemLabelGenerator(Enum::name);
        modeCombo.setValue(IEnumRegulationMode.Types.VALUE);
        modeCombo.setRequired(true);
        modeCombo.setWidthFull();
        modeCombo.addValueChangeListener(e -> toggleMode(e.getValue()));

        FormLayout grid = newGrid();
        grid.add(categoryCombo, keyField);
        grid.add(modeCombo);
        grid.setColspan(modeCombo, 2);

        return section(
                I18n.t("regulation.section.identity"),
                VaadinIcon.INFO_CIRCLE,
                grid);
    }

    // ─── Section: Payload (VALUE + SCRIPT) ──────────────────────────

    private Component buildPayloadSections() {
        // VALUE
        valueTypeCombo = new ComboBox<>(I18n.t("regulation.field.valueType"));
        valueTypeCombo.setItems(IEnumRegulationValueType.Types.values());
        valueTypeCombo.setItemLabelGenerator(Enum::name);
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

        valueSection = section(
                I18n.t("regulation.section.value"),
                VaadinIcon.TEXT_LABEL,
                valueGrid);

        // SCRIPT
        scriptLanguageCombo = new ComboBox<>(I18n.t("regulation.field.scriptLanguage"));
        scriptLanguageCombo.setItems(IEnumScriptLanguage.Types.values());
        scriptLanguageCombo.setItemLabelGenerator(Enum::name);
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

        scriptSection = section(
                I18n.t("regulation.section.script"),
                VaadinIcon.CODE,
                scriptGrid);
        scriptSection.setVisible(false);

        Div payload = new Div(valueSection, scriptSection);
        payload.setWidthFull();
        return payload;
    }

    // ─── Section: Scope & versioning ────────────────────────────────

    private Component buildScopeSection(boolean scopeTypeReadOnly) {
        scopeTypeCombo = new ComboBox<>(I18n.t("regulation.field.scopeType"));
        scopeTypeCombo.setItems(IEnumRegulationScopeType.Types.values());
        scopeTypeCombo.setItemLabelGenerator(Enum::name);
        scopeTypeCombo.setValue(IEnumRegulationScopeType.Types.TENANT);
        scopeTypeCombo.setRequired(true);
        scopeTypeCombo.setReadOnly(scopeTypeReadOnly);
        scopeTypeCombo.setWidthFull();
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

        effectiveToPicker = new DatePicker(I18n.t("regulation.field.effectiveTo"));
        effectiveToPicker.setWidthFull();

        FormLayout grid = newGrid();
        grid.add(scopeTypeCombo, scopeRefField);
        grid.add(effectiveFromPicker, effectiveToPicker);

        return section(
                I18n.t("regulation.section.scope"),
                VaadinIcon.CROSSHAIRS,
                grid);
    }

    // ─── Section: Metadata ──────────────────────────────────────────

    private Component buildMetadataSection() {
        descriptionField = new TextField(I18n.t("regulation.field.description"));
        descriptionField.setWidthFull();

        activeCheckbox = new Checkbox(I18n.t("regulation.field.active"));
        activeCheckbox.setValue(true);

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

    // ==================================================================
    // Section & grid builders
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

    // ==================================================================
    // Runtime-resizable TextArea
    // ==================================================================

    /**
     * Enables vertical resize on the native {@code <textarea>} inside the
     * Vaadin web component, so the user can drag the bottom-right handle
     * at runtime.
     *
     * @param field         the Vaadin TextArea
     * @param initialHeight starting height (CSS value)
     * @param minHeight     minimum height once resized (CSS value)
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

    // ==================================================================
    // Mode switch
    // ==================================================================

    protected void toggleMode(IEnumRegulationMode.Types mode) {
        boolean script = mode == IEnumRegulationMode.Types.SCRIPT;
        valueSection.setVisible(!script);
        scriptSection.setVisible(script);
        valueField.setRequired(!script);
        scriptField.setRequired(script);
    }

    // ==================================================================
    // Helpers
    // ==================================================================

    /** Null → empty string. Required for Vaadin TextField / TextArea. */
    protected static String nz(String s) {
        return s == null ? "" : s;
    }

    /** Blank → null. Used before writing into the DTO. */
    protected static String trim(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    protected static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}