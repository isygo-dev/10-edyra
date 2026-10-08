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

import java.time.LocalDate;

/**
 * Dialog for creating a new retention policy.
 */
public class CreateRetentionPolicyDialog extends PilotActionDialog {

    private final RetentionPolicyServiceApi service;
    private final Runnable onSuccess;

    private TextField codeField;
    private TextField nameField;
    private TextField dataCategoryField;
    private NumberField retentionYearsField;
    private Checkbox autoPurgeCheckbox;
    private DatePicker effectiveDatePicker;
    private Checkbox activeCheckbox;
    private TextArea notesField;

    public CreateRetentionPolicyDialog(RetentionPolicyServiceApi service, Runnable onSuccess) {
        super(I18n.t("retention.dialog.create.title"), onSuccess);
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("retention.dialog.create.button"));
        setWidth("600px");
        setMaxWidth("95%");
        setResizable(true);
        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );

        codeField = new TextField(I18n.t("retention.field.code"));
        codeField.setReadOnly(true);
        codeField.setPlaceholder(I18n.t("retention.policy.field.code.placeholder"));

        nameField = new TextField(I18n.t("retention.field.name"));
        nameField.setRequired(true);

        dataCategoryField = new TextField(I18n.t("retention.field.dataCategory"));
        dataCategoryField.setRequired(true);
        dataCategoryField.setPlaceholder(I18n.t("retention.policy.field.dataCategory.placeholder"));

        retentionYearsField = new NumberField(I18n.t("retention.field.retentionYears"));
        retentionYearsField.setMin(0);
        retentionYearsField.setStep(1);
        retentionYearsField.setValue(5.0);
        retentionYearsField.setRequired(true);

        autoPurgeCheckbox = new Checkbox(I18n.t("retention.field.autoPurge"));
        autoPurgeCheckbox.setValue(true);

        effectiveDatePicker = new DatePicker(I18n.t("retention.field.effectiveDate"));
        effectiveDatePicker.setValue(LocalDate.now());
        effectiveDatePicker.setRequired(true);

        activeCheckbox = new Checkbox(I18n.t("retention.field.active"));
        activeCheckbox.setValue(true);

        notesField = new TextArea(I18n.t("retention.field.notes"));
        notesField.setWidthFull();

        form.add(codeField, nameField);
        form.add(dataCategoryField, retentionYearsField);
        form.add(autoPurgeCheckbox, effectiveDatePicker);
        form.add(activeCheckbox, 2);
        form.add(notesField, 2);

        add(form);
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
            RetentionPolicyDto dto = RetentionPolicyDto.builder()
                    .code(codeField.getValue())
                    .name(nameField.getValue().trim())
                    .dataCategory(dataCategoryField.getValue().trim())
                    .retentionYears(retentionYearsField.getValue().intValue())
                    .autoPurge(autoPurgeCheckbox.getValue())
                    .effectiveDate(effectiveDatePicker.getValue())
                    .status(activeCheckbox.getValue() ? IEnumEnabledBinaryStatus.Types.ENABLED : IEnumEnabledBinaryStatus.Types.DISABLED)
                    .notes(notesField.getValue())
                    .build();
            service.create(dto);
            append(I18n.t("retention.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("retention.dialog.create.error", e.getMessage()));
            return false;
        }
    }
}