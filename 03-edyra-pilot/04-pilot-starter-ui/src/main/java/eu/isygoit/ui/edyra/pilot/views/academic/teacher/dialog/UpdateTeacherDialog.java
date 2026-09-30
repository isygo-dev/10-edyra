package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.enums.IEnumStaffRole;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.TeacherView;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class UpdateTeacherDialog extends BaseActionDialog {

    private final TeacherView parentView;
    private final TeacherServiceApi service;
    private final StaffFacadeServiceApi staffService;
    private final TeacherDto original;
    private final Runnable onSuccess;

    private ComboBox<StaffMinDto> staffCombo;                  // ✅ optional existing staff to link
    private TextField firstNameField;
    private TextField lastNameField;
    private EmailField emailField;
    private TextField phoneField;
    private TextField specializationField;
    private TextArea qualificationsField;
    private ComboBox<IEnumTeacherStatus.Types> statusCombo;   // ✅ enum-typed

    public UpdateTeacherDialog(TeacherView parentView, TeacherServiceApi service,
                               StaffFacadeServiceApi staffService,
                               TeacherDto original, Runnable onSuccess) {
        super(I18n.t("teacher.dialog.update.title", original.getFullName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.staffService = staffService;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("teacher.dialog.update.button"));
        setWidth("650px");

        buildForm();
        prefillData();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        List<StaffMinDto> staffOptions;
        try {
            ResponseEntity<List<StaffMinDto>> resp = staffService.findAllList();
            staffOptions = resp != null && resp.getBody() != null ? resp.getBody() : new ArrayList<>();
        } catch (Exception e) {
            staffOptions = new ArrayList<>();
        }

        staffCombo = new ComboBox<>(I18n.t("teacher.field.staff.link"));
        staffCombo.setItems(staffOptions);
        staffCombo.setItemLabelGenerator(s -> (nvl(s.getFirstName()) + " " + nvl(s.getLastName())).trim()
                + " (" + nvl(s.getCode()) + ")");
        staffCombo.setClearButtonVisible(true);
        staffCombo.setPlaceholder(I18n.t("teacher.field.staff.link.placeholder"));
        staffCombo.setHelperText(I18n.t("teacher.field.staff.link.helper"));
        staffCombo.setWidthFull();
        staffCombo.addValueChangeListener(e -> applyStaffSelection(e.getValue()));

        firstNameField = new TextField(I18n.t("teacher.field.first.name"));
        firstNameField.setRequired(true);

        lastNameField = new TextField(I18n.t("teacher.field.last.name"));
        lastNameField.setRequired(true);

        emailField = new EmailField(I18n.t("teacher.field.email"));
        emailField.setRequired(true);

        phoneField = new TextField(I18n.t("teacher.field.phone"));

        specializationField = new TextField(I18n.t("teacher.field.specialization"));
        specializationField.setRequired(true);

        qualificationsField = new TextArea(I18n.t("teacher.field.qualifications"));
        qualificationsField.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("teacher.field.status"));
        statusCombo.setItems(IEnumTeacherStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> I18n.t("teacher.status." + s.name().toLowerCase()));
        statusCombo.setRequired(true);

        form.add(staffCombo, firstNameField, lastNameField, emailField, phoneField,
                specializationField, qualificationsField, statusCombo);

        add(form);
    }

    /**
     * Inherits the common identity fields from the selected staff (read-only),
     * or releases them for manual entry when no staff is linked — in that case
     * a brand-new staff record will be created automatically on save.
     */
    private void applyStaffSelection(StaffMinDto staff) {
        boolean linked = staff != null;
        if (linked) {
            firstNameField.setValue(nvl(staff.getFirstName()));
            lastNameField.setValue(nvl(staff.getLastName()));
            emailField.setValue(nvl(staff.getEmail()));
            phoneField.setValue(nvl(staff.getPhone()));
        }
        firstNameField.setReadOnly(linked);
        lastNameField.setReadOnly(linked);
        emailField.setReadOnly(linked);
        phoneField.setReadOnly(linked);
    }

    private static String nvl(String s) {
        return s == null ? "" : s;
    }

    private void prefillData() {
        staffCombo.getListDataView().getItems()
                .filter(s -> Objects.equals(s.getCode(), original.getStaff()))
                .findFirst()
                .ifPresent(staffCombo::setValue);

        firstNameField.setValue(original.getFirstName());
        lastNameField.setValue(original.getLastName());
        emailField.setValue(original.getEmail());
        phoneField.setValue(original.getPhone());
        specializationField.setValue(original.getSpecialization());
        if (original.getQualifications() != null) {
            qualificationsField.setValue(String.join(", ", original.getQualifications()));
        }
        statusCombo.setValue(original.getStatus());

        applyStaffSelection(staffCombo.getValue());
    }

    @Override
    protected boolean onOk() {
        if (firstNameField.getValue() == null || firstNameField.getValue().isBlank()) {
            append(I18n.t("teacher.error.first.name.required"));
            return false;
        }
        if (lastNameField.getValue() == null || lastNameField.getValue().isBlank()) {
            append(I18n.t("teacher.error.last.name.required"));
            return false;
        }
        if (emailField.getValue() == null || emailField.getValue().isBlank()) {
            append(I18n.t("teacher.error.email.required"));
            return false;
        }
        if (specializationField.getValue() == null || specializationField.getValue().isBlank()) {
            append(I18n.t("teacher.error.specialization.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("teacher.error.status.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            List<String> qualifications = null;
            if (qualificationsField.getValue() != null && !qualificationsField.getValue().isBlank()) {
                qualifications = Arrays.stream(qualificationsField.getValue().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .collect(Collectors.toList());
            }

            // ✅ Use the selected staff as-is, or auto-create a new one from the
            // entered identity fields so every teacher is always backed by a staff.
            String staffCode = resolveStaffCode();
            if (staffCode == null) {
                return false;
            }

            original.setStaff(staffCode);
            original.setFirstName(firstNameField.getValue().trim());
            original.setLastName(lastNameField.getValue().trim());
            original.setEmail(emailField.getValue().trim());
            original.setPhone(phoneField.getValue());
            original.setSpecialization(specializationField.getValue().trim());
            original.setQualifications(qualifications);
            original.setStatus(statusCombo.getValue());

            service.update(original.getId(), original);          // ✅ was service.create(...)
            append(I18n.t("teacher.dialog.update.success"));
            return true;

        } catch (Exception e) {
            append(I18n.t("teacher.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    /**
     * Returns the business code of the staff that should back this teacher:
     * the code of the selected existing staff, or the code of a brand-new
     * staff record auto-created from the entered identity fields.
     *
     * @return the resolved staff code, or {@code null} if a new staff could
     * not be created (an error message has already been appended in that case).
     */
    private String resolveStaffCode() {
        StaffMinDto selectedStaff = staffCombo.getValue();
        if (selectedStaff != null) {
            return selectedStaff.getCode();
        }

        StaffDto newStaff = StaffDto.builder()
                .active(true)
                .firstName(firstNameField.getValue().trim())
                .lastName(lastNameField.getValue().trim())
                .email(emailField.getValue().trim())
                .phone(phoneField.getValue())
                .role(IEnumStaffRole.Types.TEACHER)
                .status(IEnumStaffStatus.Types.ACTIVE)
                .build();

        try {
            ResponseEntity<StaffDto> response = staffService.create(newStaff);
            if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                append(I18n.t("teacher.error.staff.create.failed"));
                return null;
            }
            return response.getBody().getCode();
        } catch (Exception e) {
            append(I18n.t("teacher.error.staff.create.failed"));
            return null;
        }
    }
}