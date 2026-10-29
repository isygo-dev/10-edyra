package eu.isygoit.ui.edyra.pilot.views.strategy.administration.annex.dialog;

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
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.panels.AnnexesPanel;
import lombok.extern.slf4j.Slf4j;

/**
 * Shared form of the annex create/update dialogs. {@code id} and {@code tenant}
 * are never shown. {@code tableCode}, {@code language} and {@code value} are
 * required; the rest is optional.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
@Slf4j
abstract class AbstractAnnexFormDialog extends PilotActionDialog {

    final AnnexesPanel parentView;
    final AnnexServiceApi service;
    private final String messagePrefix;
    private final boolean creating;

    TextField tableCodeField;
    ComboBox<IEnumLanguage.Types> languageCombo;
    TextArea valueField;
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

    abstract AnnexDto target();

    abstract Long persist(AnnexDto dto);

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(buildMainSection());
        add(root);
    }

    private VerticalLayout buildMainSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("annex.dialog.section.content"), VaadinIcon.BOOKMARK);
        FormLayout form = PilotDialogLayout.responsiveForm();

        tableCodeField = new TextField(I18n.t("annex.field.table.code"));
        tableCodeField.setRequired(true);
        tableCodeField.setRequiredIndicatorVisible(true);
        tableCodeField.setPlaceholder(I18n.t("annex.field.table.code.placeholder"));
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

        descriptionField = new TextArea(I18n.t("annex.field.description"));
        descriptionField.setPlaceholder(I18n.t("annex.field.description.placeholder"));
        descriptionField.setMinHeight("70px");
        descriptionField.setMaxLength(500);

        form.add(tableCodeField, languageCombo, referenceField, orderField);
        form.add(valueField, 2);
        form.add(descriptionField, 2);

        section.add(form);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    final void fillFrom(AnnexDto dto) {
        tableCodeField.setValue(dto.getTableCode() != null ? dto.getTableCode() : "");
        languageCombo.setValue(dto.getLanguage());
        valueField.setValue(dto.getValue() != null ? dto.getValue() : "");
        descriptionField.setValue(dto.getDescription() != null ? dto.getDescription() : "");
        referenceField.setValue(dto.getReference() != null ? dto.getReference() : "");
        orderField.setValue(dto.getAnnexOrder());
    }

    private void applyTo(AnnexDto dto) {
        dto.setTableCode(tableCodeField.getValue().trim());
        dto.setLanguage(languageCombo.getValue());
        dto.setValue(valueField.getValue().trim());
        dto.setDescription(blankToNull(descriptionField.getValue()));
        dto.setReference(blankToNull(referenceField.getValue()));
        dto.setAnnexOrder(orderField.getValue());
    }

    private static String blankToNull(String v) {
        return v == null || v.isBlank() ? null : v.trim();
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