package eu.isygoit.ui.edyra.studio.views.strategy.administration.annex.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.dto.data.AnnexDto;
import eu.isygoit.enums.IEnumLanguage;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.AnnexesPanel;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared form of the annex create/update dialogs. {@code id} and {@code tenant}
 * are never shown. {@code tableCode}, {@code language}, {@code value} and
 * {@code translated} are required; the rest is optional.
 *
 * <p>The {@code tableCode} is a <b>free-text picker</b>: the list of distinct
 * codes already stored (see {@link AnnexServiceApi#getDistinctTableCodes()})
 * is offered as a dropdown, and the user may type a brand-new code — it is
 * captured through {@code setAllowCustomValue(true)}.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
@Slf4j
abstract class AbstractAnnexFormDialog extends AbstractEditionDialog {

    final AnnexesPanel parentView;
    final AnnexServiceApi service;
    private final String messagePrefix;
    private final boolean creating;

    ComboBox<String> tableCodeField;
    ComboBox<IEnumLanguage.Types> languageCombo;
    TextArea valueField;
    TextArea translatedField;
    TextArea descriptionField;
    TextField referenceField;
    IntegerField orderField;

    AbstractAnnexFormDialog(String title,
                            Runnable onSuccess,
                            String messagePrefix,
                            boolean creating,
                            AnnexesPanel parentView,
                            AnnexServiceApi service) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.creating = creating;
        this.parentView = parentView;
        this.service = service;
    }

    /* ══════════════════════════════════════════════════════════════
     * Hooks
     * ══════════════════════════════════════════════════════════════ */

    private static String blankToNull(String v) {
        return v == null || v.isBlank() ? null : v.trim();
    }

    abstract AnnexDto target();

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    abstract Long persist(AnnexDto dto);

    final void buildForm() {
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_M);

        VerticalLayout root = StudioDialogLayout.stack();
        root.add(buildMainSection());
        add(root);
    }

    private VerticalLayout buildMainSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("annex.dialog.section.content"), VaadinIcon.BOOKMARK);
        FormLayout form = StudioDialogLayout.responsiveForm();

        // tableCode — selectable from existing codes AND freely editable.
        tableCodeField = new ComboBox<>(I18n.t("annex.field.table.code"));
        tableCodeField.setItems(loadExistingTableCodes());
        tableCodeField.setAllowCustomValue(true);
        tableCodeField.addCustomValueSetListener(e -> tableCodeField.setValue(e.getDetail()));
        tableCodeField.setRequired(true);
        tableCodeField.setRequiredIndicatorVisible(true);
        tableCodeField.setPlaceholder(I18n.t("annex.field.table.code.placeholder"));
        tableCodeField.setHelperText(I18n.t("annex.field.table.code.help"));
        tableCodeField.setClearButtonVisible(true);
        tableCodeField.setWidthFull();

        languageCombo = new ComboBox<>(I18n.t("annex.field.language"));
        languageCombo.setItems(IEnumLanguage.Types.values());
        languageCombo.setItemLabelGenerator(l -> I18n.t("language." + l.name()));
        languageCombo.setRequired(true);
        languageCombo.setRequiredIndicatorVisible(true);
        languageCombo.setWidthFull();

        referenceField = new TextField(I18n.t("annex.field.reference"));
        referenceField.setPlaceholder(I18n.t("annex.field.reference.placeholder"));
        referenceField.setWidthFull();

        orderField = new IntegerField(I18n.t("annex.field.annex.order"));
        orderField.setMin(0);
        orderField.setStepButtonsVisible(true);
        orderField.setWidthFull();

        valueField = new TextArea(I18n.t("annex.field.value"));
        valueField.setRequired(true);
        valueField.setRequiredIndicatorVisible(true);
        valueField.setPlaceholder(I18n.t("annex.field.value.placeholder"));
        valueField.setMinHeight("100px");
        valueField.setMaxLength(2000);

        translatedField = new TextArea(I18n.t("annex.field.translated"));
        translatedField.setRequired(true);
        translatedField.setRequiredIndicatorVisible(true);
        translatedField.setPlaceholder(I18n.t("annex.field.translated.placeholder"));
        translatedField.setHelperText(I18n.t("annex.field.translated.help"));
        translatedField.setMinHeight("100px");
        translatedField.setMaxLength(2000);

        descriptionField = new TextArea(I18n.t("annex.field.description"));
        descriptionField.setPlaceholder(I18n.t("annex.field.description.placeholder"));
        descriptionField.setMinHeight("70px");
        descriptionField.setMaxLength(500);

        form.add(tableCodeField, languageCombo, referenceField, orderField);
        form.add(valueField, 2);
        form.add(translatedField, 2);
        form.add(descriptionField, 2);

        section.add(form);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Loads the distinct table codes already stored, to seed the picker.
     * A 204 (no content) or a transport error yields an empty list — the
     * user can still type a new code.
     */
    private List<String> loadExistingTableCodes() {
        try {
            var response = service.getDistinctTableCodes();
            if (response != null
                    && response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null) {
                return new ArrayList<>(response.getBody());
            }
        } catch (Exception e) {
            log.warn("Cannot load distinct annex table codes", e);
        }
        return new ArrayList<>();
    }

    final void fillFrom(AnnexDto dto) {
        setTableCodeValue(dto.getTableCode());
        languageCombo.setValue(dto.getLanguage());
        valueField.setValue(dto.getValue() != null ? dto.getValue() : "");
        translatedField.setValue(dto.getTranslated() != null ? dto.getTranslated() : "");
        descriptionField.setValue(dto.getDescription() != null ? dto.getDescription() : "");
        referenceField.setValue(dto.getReference() != null ? dto.getReference() : "");
        orderField.setValue(dto.getAnnexOrder());
    }

    /**
     * Selects the code on the picker. A code that is not yet part of the
     * loaded list (e.g. a code that was removed from every other annex) is
     * appended to the items so it stays visible and round-trips on save.
     */
    private void setTableCodeValue(String code) {
        if (code == null || code.isBlank()) {
            tableCodeField.setValue(null);
            return;
        }
        List<String> current = new ArrayList<>(tableCodeField.getListDataView().getItems().toList());
        if (!current.contains(code)) {
            current.add(code);
            tableCodeField.setItems(current);
        }
        tableCodeField.setValue(code);
    }

    private void applyTo(AnnexDto dto) {
        String code = tableCodeField.getValue();
        dto.setTableCode(code != null ? code.trim() : null);
        dto.setLanguage(languageCombo.getValue());
        dto.setValue(valueField.getValue().trim());
        dto.setTranslated(translatedField.getValue().trim());
        dto.setDescription(blankToNull(descriptionField.getValue()));
        dto.setReference(blankToNull(referenceField.getValue()));
        dto.setAnnexOrder(orderField.getValue());
    }

    private boolean isValid() {
        if (tableCodeField.getValue() == null || tableCodeField.getValue().isBlank()) {
            append(I18n.t("annex.error.table.code.required"));
            return false;
        }
        if (languageCombo.getValue() == null) {
            append(I18n.t("annex.error.language.required"));
            return false;
        }
        if (valueField.getValue() == null || valueField.getValue().isBlank()) {
            append(I18n.t("annex.error.value.required"));
            return false;
        }
        if (translatedField.getValue() == null || translatedField.getValue().isBlank()) {
            append(I18n.t("annex.error.translated.required"));
            return false;
        }
        if (orderField.getValue() != null && orderField.getValue() < 0) {
            append(I18n.t("annex.error.order.invalid"));
            return false;
        }
        return true;
    }

    /* ══════════════════════════════════════════════════════════════
     * Save
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected final boolean onOk() {
        if (!isValid()) return false;

        parentView.showLoading(true);
        try {
            AnnexDto dto = target();
            applyTo(dto);

            Long id = persist(dto);
            if (id == null) return false;

            append(I18n.t(messagePrefix + ".success"));
            return true;
        } catch (Exception e) {
            log.error("Error saving annex", e);
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}