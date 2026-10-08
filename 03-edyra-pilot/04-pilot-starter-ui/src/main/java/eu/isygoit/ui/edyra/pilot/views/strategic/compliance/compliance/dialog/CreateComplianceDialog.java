package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.compliance.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.ComplianceDto;
import eu.isygoit.api.ComplianceServiceApi;
import eu.isygoit.enums.IEnumComplianceStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;

public class CreateComplianceDialog extends PilotActionDialog {

    private final ComplianceServiceApi service;
    private final Runnable onSuccess;

    private TextField codeField;
    private TextField nameField;
    private TextArea descriptionField;
    private ComboBox<IEnumComplianceStatus.Types> statusCombo;
    private DatePicker assessmentDatePicker;
    private DatePicker nextAssessmentDatePicker;
    private TextField responsibleField;
    private TextArea notesField;

    public CreateComplianceDialog(ComplianceServiceApi service, Runnable onSuccess) {
        super(I18n.t("compliance.dialog.create.title"), onSuccess);
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("compliance.dialog.create.button"));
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

        codeField = new TextField(I18n.t("compliance.field.code"));
        codeField.setPlaceholder(I18n.t("compliance.field.code.placeholder"));
        codeField.setReadOnly(true);

        nameField = new TextField(I18n.t("compliance.field.name"));
        nameField.setRequired(true);

        descriptionField = new TextArea(I18n.t("compliance.field.description"));
        descriptionField.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("compliance.field.status"));
        statusCombo.setItems(IEnumComplianceStatus.Types.values());
        statusCombo.setRequired(true);
        statusCombo.setValue(IEnumComplianceStatus.Types.IN_PROGRESS);
        statusCombo.setItemLabelGenerator(status -> I18n.t("compliance.status." + status.name()));

        assessmentDatePicker = new DatePicker(I18n.t("compliance.field.assessmentDate"));
        assessmentDatePicker.setRequired(true);

        nextAssessmentDatePicker = new DatePicker(I18n.t("compliance.field.nextAssessment"));

        responsibleField = new TextField(I18n.t("compliance.field.responsible"));

        notesField = new TextArea(I18n.t("compliance.field.notes"));
        notesField.setWidthFull();

        form.add(codeField, nameField);
        form.add(descriptionField, 2);
        form.add(statusCombo, assessmentDatePicker);
        form.add(nextAssessmentDatePicker, responsibleField);
        form.add(notesField, 2);

        add(form);
    }

    @Override
    protected boolean onOk() {
        if (nameField.getValue().isBlank()) {
            append(I18n.t("compliance.error.name.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("compliance.error.status.required"));
            return false;
        }
        if (assessmentDatePicker.getValue() == null) {
            append(I18n.t("compliance.error.assessmentDate.required"));
            return false;
        }

        try {
            ComplianceDto dto = ComplianceDto.builder()
                    .code(codeField.getValue())
                    .name(nameField.getValue().trim())
                    .description(descriptionField.getValue())
                    .status(statusCombo.getValue())
                    .assessmentDate(assessmentDatePicker.getValue())
                    .nextAssessmentDate(nextAssessmentDatePicker.getValue())
                    .responsible(responsibleField.getValue())
                    .notes(notesField.getValue())
                    .build();
            service.create(dto);
            append(I18n.t("compliance.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("compliance.dialog.create.error", e.getMessage()));
            return false;
        }
    }
}