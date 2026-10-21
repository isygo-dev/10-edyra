package eu.isygoit.ui.edyra.pilot.views.strategy.compliance.retentionpolicy.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.RetentionPolicyServiceApi;
import eu.isygoit.dto.data.RetentionPolicyDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;

/**
 * Shared form of the retention policy create/update dialogs: every editable
 * {@link RetentionPolicyDto} field is declared here once. {@code id} is never
 * shown and {@code code} is always read-only (assigned by the server). Eight
 * fields in one logical group, so a plain form without tabs. Subclasses only
 * decide how the DTO is persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
abstract class AbstractRetentionPolicyFormDialog extends PilotActionDialog {

    final RetentionPolicyServiceApi service;
    private final String messagePrefix;

    TextField codeField;
    TextField nameField;
    TextField dataCategoryField;
    NumberField retentionYearsField;
    Checkbox autoPurgeCheckbox;
    DatePicker effectiveDatePicker;
    Checkbox activeCheckbox;
    TextArea notesField;

    AbstractRetentionPolicyFormDialog(String title,
                                      Runnable onSuccess,
                                      String messagePrefix,
                                      RetentionPolicyServiceApi service) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.service = service;
    }

    private static String nvl(String value) {
        return value == null ? "" : value;
    }

    /**
     * The DTO that receives the form values on save.
     */
    abstract RetentionPolicyDto target();

    /**
     * Persists the DTO; exceptions are reported by {@link #onOk()}.
     */
    abstract void persist(RetentionPolicyDto dto);

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);

        FormLayout form = PilotDialogLayout.responsiveForm();

        codeField = new TextField(I18n.t("retention.field.code"));
        codeField.setReadOnly(true);

        nameField = new TextField(I18n.t("retention.field.name"));
        nameField.setRequired(true);

        dataCategoryField = new TextField(I18n.t("retention.field.dataCategory"));
        dataCategoryField.setRequired(true);
        dataCategoryField.setPlaceholder(I18n.t("retention.policy.field.dataCategory.placeholder"));

        retentionYearsField = new NumberField(I18n.t("retention.field.retentionYears"));
        retentionYearsField.setMin(0);
        retentionYearsField.setStep(1);
        retentionYearsField.setRequired(true);

        autoPurgeCheckbox = new Checkbox(I18n.t("retention.field.autoPurge"));

        effectiveDatePicker = new DatePicker(I18n.t("retention.field.effectiveDate"));
        MaskedDatePicker.applyMask(effectiveDatePicker);
        effectiveDatePicker.setRequired(true);

        activeCheckbox = new Checkbox(I18n.t("retention.field.active"));

        notesField = PilotDialogLayout.tall(new TextArea(I18n.t("retention.field.notes")));

        form.add(codeField, nameField);
        form.add(dataCategoryField, retentionYearsField);
        form.add(autoPurgeCheckbox, effectiveDatePicker);
        form.add(activeCheckbox, 2);
        form.add(notesField, 2);

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(form);
        add(root);
    }

    /**
     * Fills the form from an existing policy (update flow).
     */
    final void fillFrom(RetentionPolicyDto dto) {
        codeField.setValue(nvl(dto.getCode()));
        nameField.setValue(nvl(dto.getName()));
        dataCategoryField.setValue(nvl(dto.getDataCategory()));
        if (dto.getRetentionYears() != null) {
            retentionYearsField.setValue(Double.valueOf(dto.getRetentionYears()));
        }
        autoPurgeCheckbox.setValue(Boolean.TRUE.equals(dto.getAutoPurge()));
        effectiveDatePicker.setValue(dto.getEffectiveDate());
        activeCheckbox.setValue(IEnumEnabledBinaryStatus.Types.ENABLED.equals(dto.getStatus()));
        notesField.setValue(nvl(dto.getNotes()));
    }

    /**
     * Copies the form values into the DTO ({@code id} and {@code code} are left untouched).
     */
    private void applyTo(RetentionPolicyDto dto) {
        dto.setName(nameField.getValue().trim());
        dto.setDataCategory(dataCategoryField.getValue().trim());
        dto.setRetentionYears(retentionYearsField.getValue().intValue());
        dto.setAutoPurge(autoPurgeCheckbox.getValue());
        dto.setEffectiveDate(effectiveDatePicker.getValue());
        dto.setStatus(activeCheckbox.getValue()
                ? IEnumEnabledBinaryStatus.Types.ENABLED
                : IEnumEnabledBinaryStatus.Types.DISABLED);
        dto.setNotes(notesField.getValue());
    }

    private boolean isValid() {
        if (nameField.getValue().isBlank()) {
            append(I18n.t("retention.error.name.required"));
            return false;
        }
        if (dataCategoryField.getValue().isBlank()) {
            append(I18n.t("retention.error.dataCategory.required"));
            return false;
        }
        if (retentionYearsField.getValue() == null || retentionYearsField.getValue() < 0) {
            append(I18n.t("retention.error.retentionYears.required"));
            return false;
        }
        if (effectiveDatePicker.getValue() == null) {
            append(I18n.t("retention.error.effectiveDate.required"));
            return false;
        }
        return true;
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        try {
            RetentionPolicyDto dto = target();
            applyTo(dto);
            persist(dto);
            append(I18n.t(messagePrefix + ".success"));
            return true;
        } catch (Exception e) {
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        }
    }
}
