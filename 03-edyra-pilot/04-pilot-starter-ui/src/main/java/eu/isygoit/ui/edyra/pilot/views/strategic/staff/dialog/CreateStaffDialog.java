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

import java.time.LocalDate;
import java.util.List;

/**
 * Dialog for creating a new staff member.
 */
public class CreateStaffDialog extends BaseActionDialog {

    private final StaffView parentView;
    private final StaffService service;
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

    public CreateStaffDialog(StaffView parentView, StaffService service, Runnable onSuccess) {
        super(I18n.t("staff.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("staff.dialog.create.button"));
        setWidth("700px");
        setMaxWidth("95%");
        setResizable(true);
        buildForm();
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

        // Code
        codeField = new TextField(I18n.t("staff.field.code"));
        codeField.setPlaceholder("e.g., EMP-001");

        // Name
        firstNameField = new TextField(I18n.t("staff.field.firstName"));
        firstNameField.setRequired(true);
        lastNameField = new TextField(I18n.t("staff.field.lastName"));
        lastNameField.setRequired(true);

        // Contact
        emailField = new TextField(I18n.t("staff.field.email"));
        emailField.setRequired(true);
        phoneField = new TextField(I18n.t("staff.field.phone"));

        // Role & Status
        roleCombo = new ComboBox<>(I18n.t("staff.field.role"));
        roleCombo.setItems(IEnumStaffRole.Types.values());
        roleCombo.setRequired(true);
        roleCombo.setItemLabelGenerator(role -> I18n.t("staff.role." + role.name()));

        statusCombo = new ComboBox<>(I18n.t("staff.field.status"));
        statusCombo.setItems(IEnumStaffStatus.Types.values());
        statusCombo.setRequired(true);
        statusCombo.setValue(IEnumStaffStatus.Types.ACTIVE);
        statusCombo.setItemLabelGenerator(status -> I18n.t("staff.status." + status.name()));

        // Employment details
        hireDatePicker = new DatePicker(I18n.t("staff.field.hireDate"));
        hireDatePicker.setValue(LocalDate.now());

        departmentField = new TextField(I18n.t("staff.field.department"));

        qualificationsField = new TextArea(I18n.t("staff.field.qualifications"));
        qualificationsField.setWidthFull();

        contractCombo = new ComboBox<>(I18n.t("staff.field.contractType"));
        contractCombo.setItems(IEnumContractType.Types.values());
        contractCombo.setRequired(true);
        contractCombo.setValue(IEnumContractType.Types.PERMANENT);
        contractCombo.setItemLabelGenerator(contract -> I18n.t("staff.contract." + contract.name()));

        workloadField = new NumberField(I18n.t("staff.field.workload"));
        workloadField.setMin(0.0);
        workloadField.setStep(0.5);
        workloadField.setValue(18.0);

        remainingLeaveField = new NumberField(I18n.t("staff.field.remainingLeave"));
        remainingLeaveField.setMin(0);
        remainingLeaveField.setStep(1);
        remainingLeaveField.setValue(15.0);

        trainingsField = new TextField(I18n.t("staff.field.trainings"));
        trainingsField.setPlaceholder("e.g., Training A, Training B");

        notesField = new TextArea(I18n.t("staff.field.notes"));
        notesField.setWidthFull();

        // Layout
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

    @Override
    protected boolean onOk() {
        // Validation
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
            // Parse trainings as list
            List<String> trainings = trainingsField.getValue() != null && !trainingsField.getValue().isBlank()
                    ? List.of(trainingsField.getValue().split(","))
                    : List.of();

            StaffDto newStaff = StaffDto.builder()
                    .code(codeField.getValue())
                    .firstName(firstNameField.getValue().trim())
                    .lastName(lastNameField.getValue().trim())
                    .email(emailField.getValue().trim())
                    .phone(phoneField.getValue())
                    .role(roleCombo.getValue())
                    .status(statusCombo.getValue())
                    .hireDate(hireDatePicker.getValue())
                    .department(departmentField.getValue())
                    .qualifications(qualificationsField.getValue())
                    .contractType(contractCombo.getValue())
                    .workload(workloadField.getValue())
                    .remainingLeaveDays(remainingLeaveField.getValue() != null ? remainingLeaveField.getValue().intValue() : 15)
                    .trainings(trainings)
                    .notes(notesField.getValue())
                    .build();

            service.save(newStaff);
            append(I18n.t("staff.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("staff.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}