package eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.enums.IEnumContractType;
import eu.isygoit.enums.IEnumStaffRole;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.StaffService;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.staff.StaffView;

import java.util.List;

/**
 * Dialog for updating an existing staff member.
 * Pre-fills the form with the current data of the staff member.
 */
public class UpdateStaffDialog extends BaseActionDialog {

    private final StaffView parentView;
    private final StaffService service;
    private final StaffDto original;
    private final Runnable onSuccess;

    private TextField codeField;
    private TextField firstNameField;
    private TextField lastNameField;
    private TextField emailField;
    private TextField phoneField;
    private ComboBox<IEnumStaffRole.Types> roleCombo;
    private ComboBox<IEnumStaffStatus.Types> statusCombo;
    private DatePicker hireDatePicker;
    private TextField departmentField;
    private TextArea qualificationsField;
    private ComboBox<IEnumContractType.Types> contractCombo;
    private NumberField workloadField;
    private NumberField remainingLeaveField;
    private TextField trainingsField;
    private TextArea notesField;

    public UpdateStaffDialog(StaffView parentView, StaffService service,
                             StaffDto original, Runnable onSuccess) {
        super(I18n.t("staff.dialog.update.title", original.getFirstName() + " " + original.getLastName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("staff.dialog.update.button"));
        setWidth("700px");
        setMaxWidth("95%");
        setResizable(true);
        buildForm();
        prefill();
    }

    /**
     * Builds the form layout with all staff fields.
     */
    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );

        codeField = new TextField(I18n.t("staff.field.code"));
        firstNameField = new TextField(I18n.t("staff.field.firstName"));
        firstNameField.setRequired(true);
        lastNameField = new TextField(I18n.t("staff.field.lastName"));
        lastNameField.setRequired(true);
        emailField = new TextField(I18n.t("staff.field.email"));
        emailField.setRequired(true);
        phoneField = new TextField(I18n.t("staff.field.phone"));

        roleCombo = new ComboBox<>(I18n.t("staff.field.role"));
        roleCombo.setItems(IEnumStaffRole.Types.values());
        roleCombo.setRequired(true);
        roleCombo.setItemLabelGenerator(role -> I18n.t("staff.role." + role.name()));

        statusCombo = new ComboBox<>(I18n.t("staff.field.status"));
        statusCombo.setItems(IEnumStaffStatus.Types.values());
        statusCombo.setRequired(true);
        statusCombo.setItemLabelGenerator(status -> I18n.t("staff.status." + status.name()));

        hireDatePicker = new DatePicker(I18n.t("staff.field.hireDate"));
        departmentField = new TextField(I18n.t("staff.field.department"));
        qualificationsField = new TextArea(I18n.t("staff.field.qualifications"));
        qualificationsField.setWidthFull();
        contractCombo = new ComboBox<>(I18n.t("staff.field.contractType"));
        contractCombo.setItems(IEnumContractType.Types.values());
        contractCombo.setRequired(true);
        contractCombo.setItemLabelGenerator(contract -> I18n.t("staff.contract." + contract.name()));
        workloadField = new NumberField(I18n.t("staff.field.workload"));
        workloadField.setMin(0.0);
        workloadField.setStep(0.5);
        remainingLeaveField = new NumberField(I18n.t("staff.field.remainingLeave"));
        remainingLeaveField.setMin(0);
        remainingLeaveField.setStep(1);
        trainingsField = new TextField(I18n.t("staff.field.trainings"));
        trainingsField.setPlaceholder("e.g., Training A, Training B");
        notesField = new TextArea(I18n.t("staff.field.notes"));
        notesField.setWidthFull();

        form.add(codeField, firstNameField, lastNameField);
        form.add(emailField, phoneField);
        form.add(roleCombo, statusCombo);
        form.add(hireDatePicker, departmentField);
        form.add(contractCombo, workloadField);
        form.add(remainingLeaveField, 2);
        form.add(qualificationsField, 2);
        form.add(trainingsField, 2);
        form.add(notesField, 2);

        add(form);
    }

    /**
     * Pre-fills the form with the existing staff data.
     */
    private void prefill() {
        codeField.setValue(original.getCode());
        firstNameField.setValue(original.getFirstName());
        lastNameField.setValue(original.getLastName());
        emailField.setValue(original.getEmail());
        phoneField.setValue(original.getPhone());
        roleCombo.setValue(original.getRole());
        statusCombo.setValue(original.getStatus());
        hireDatePicker.setValue(original.getHireDate());
        departmentField.setValue(original.getDepartment());
        qualificationsField.setValue(original.getQualifications());
        contractCombo.setValue(original.getContractType());
        if (original.getWorkload() != null) workloadField.setValue(original.getWorkload());
        if (original.getRemainingLeaveDays() != null)
            remainingLeaveField.setValue(Double.valueOf(original.getRemainingLeaveDays()));
        if (original.getTrainings() != null) trainingsField.setValue(String.join(", ", original.getTrainings()));
        notesField.setValue(original.getNotes());
    }

    @Override
    protected boolean onOk() {
        if (firstNameField.getValue().isBlank() || lastNameField.getValue().isBlank() || emailField.getValue().isBlank()) {
            append(I18n.t("staff.error.required.fields"));
            return false;
        }
        if (roleCombo.getValue() == null || statusCombo.getValue() == null || contractCombo.getValue() == null) {
            append(I18n.t("staff.error.required.fields"));
            return false;
        }

        parentView.showLoading(true);
        try {
            List<String> trainings = trainingsField.getValue() != null && !trainingsField.getValue().isBlank()
                    ? List.of(trainingsField.getValue().split(","))
                    : List.of();

            original.setCode(codeField.getValue());
            original.setFirstName(firstNameField.getValue().trim());
            original.setLastName(lastNameField.getValue().trim());
            original.setEmail(emailField.getValue().trim());
            original.setPhone(phoneField.getValue());
            original.setRole(roleCombo.getValue());
            original.setStatus(statusCombo.getValue());
            original.setHireDate(hireDatePicker.getValue());
            original.setDepartment(departmentField.getValue());
            original.setQualifications(qualificationsField.getValue());
            original.setContractType(contractCombo.getValue());
            original.setWorkload(workloadField.getValue());
            original.setRemainingLeaveDays(remainingLeaveField.getValue() != null ? remainingLeaveField.getValue().intValue() : 15);
            original.setTrainings(trainings);
            original.setNotes(notesField.getValue());
            service.save(original);
            append(I18n.t("staff.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("staff.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}