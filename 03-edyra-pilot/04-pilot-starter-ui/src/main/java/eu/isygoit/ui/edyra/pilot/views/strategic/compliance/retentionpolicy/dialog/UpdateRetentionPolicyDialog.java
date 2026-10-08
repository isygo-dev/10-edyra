package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.retentionpolicy.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.RetentionPolicyServiceApi;
import eu.isygoit.dto.data.RetentionPolicyDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;

public class UpdateRetentionPolicyDialog extends PilotActionDialog {

    private final RetentionPolicyServiceApi service;
    private final RetentionPolicyDto original;
    private final Runnable onSuccess;

    private TextField codeField;
    private TextField nameField;
    private TextField dataCategoryField;
    private NumberField retentionYearsField;
    private Checkbox autoPurgeCheckbox;
    private DatePicker effectiveDatePicker;
    private Checkbox activeCheckbox;
    private TextArea notesField;

    public UpdateRetentionPolicyDialog(RetentionPolicyServiceApi service,
                                       RetentionPolicyDto original,
                                       Runnable onSuccess) {
        super(I18n.t("retention.dialog.update.title",
                original.getCode() + " - " + original.getName()), onSuccess);
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("retention.dialog.update.button"));
        setWidth("600px");
        setMaxWidth("95%");
        setResizable(true);
        buildForm();
        prefill();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );

        codeField = new TextField(I18n.t("retention.field.code"));
        codeField.setReadOnly(true);
        nameField = new TextField(I18n.t("retention.field.name"));
        nameField.setRequired(true);
        dataCategoryField = new TextField(I18n.t("retention.field.dataCategory"));
        dataCategoryField.setRequired(true);
        retentionYearsField = new NumberField(I18n.t("retention.field.retentionYears"));
        retentionYearsField.setMin(0);
        retentionYearsField.setStep(1);
        retentionYearsField.setRequired(true);
        autoPurgeCheckbox = new Checkbox(I18n.t("retention.field.autoPurge"));
        effectiveDatePicker = new DatePicker(I18n.t("retention.field.effectiveDate"));
        effectiveDatePicker.setRequired(true);
        activeCheckbox = new Checkbox(I18n.t("retention.field.active"));
        notesField = new TextArea(I18n.t("retention.field.notes"));
        notesField.setWidthFull();

        form.add(codeField, nameField);
        form.add(dataCategoryField, retentionYearsField);
        form.add(autoPurgeCheckbox, effectiveDatePicker);
        form.add(activeCheckbox, 2);
        form.add(notesField, 2);
        add(form);
    }

    private void prefill() {
        codeField.setValue(original.getCode());
        nameField.setValue(original.getName());
        dataCategoryField.setValue(original.getDataCategory());
        if (original.getRetentionYears() != null) {
            retentionYearsField.setValue(Double.valueOf(original.getRetentionYears()));
        }
        autoPurgeCheckbox.setValue(Boolean.TRUE.equals(original.getAutoPurge()));
        effectiveDatePicker.setValue(original.getEffectiveDate());
        activeCheckbox.setValue(IEnumEnabledBinaryStatus.Types.ENABLED.equals(original.getStatus()));
        notesField.setValue(original.getNotes());
    }

    @Override
    protected boolean onOk() {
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

        try {
            RetentionPolicyDto updated = RetentionPolicyDto.builder()
                    .id(original.getId())
                    .code(codeField.getValue())
                    .name(nameField.getValue().trim())
                    .dataCategory(dataCategoryField.getValue().trim())
                    .retentionYears(retentionYearsField.getValue().intValue())
                    .autoPurge(autoPurgeCheckbox.getValue())
                    .effectiveDate(effectiveDatePicker.getValue())
                    .status(activeCheckbox.getValue() ? IEnumEnabledBinaryStatus.Types.ENABLED : IEnumEnabledBinaryStatus.Types.DISABLED)
                    .notes(notesField.getValue())
                    .build();
            service.create(updated);

            // Propagate only after successful save
            original.setCode(updated.getCode());
            original.setName(updated.getName());
            original.setDataCategory(updated.getDataCategory());
            original.setRetentionYears(updated.getRetentionYears());
            original.setAutoPurge(updated.getAutoPurge());
            original.setEffectiveDate(updated.getEffectiveDate());
            original.setStatus(updated.getStatus());
            original.setNotes(updated.getNotes());

            append(I18n.t("retention.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("retention.dialog.update.error", e.getMessage()));
            return false;
        }
    }
}