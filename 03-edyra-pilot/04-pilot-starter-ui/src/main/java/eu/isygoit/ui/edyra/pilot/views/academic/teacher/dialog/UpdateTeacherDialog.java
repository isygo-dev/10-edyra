package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.TeacherView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Edits the linked staff record and teacher record in one dialog.
 */
@Slf4j
public class UpdateTeacherDialog extends PilotActionDialog {

    private final TeacherView parentView;
    private final TeacherServiceApi service;
    private final StaffFacadeServiceApi staffService;
    private final TeacherDto original;
    private StaffDto staff;
    private TeacherStaffEditor staffEditor;
    private TextField codeField;
    private ComboBox<IEnumTeacherStatus.Types> statusCombo;
    private TextField specializationField;
    private DatePicker hireDatePicker;
    private TextArea qualificationsField;

    public UpdateTeacherDialog(TeacherView parentView, TeacherServiceApi service,
                               StaffFacadeServiceApi staffService, TeacherDto original, Runnable onSuccess) {
        super(I18n.t("teacher.dialog.update.title", original.getFirstName() + " " + original.getLastName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.staffService = staffService;
        this.original = original;

        setOkButtonText(I18n.t("teacher.dialog.update.button"));
        setWidth("920px");
        setMaxWidth("95%");
        setResizable(true);

        staff = loadStaff();
        staffEditor = new TeacherStaffEditor(staff, true, staffService);
        VerticalLayout root = new VerticalLayout(staffEditor.buildProfileSection(), buildTabs());
        root.setPadding(false);
        root.setSpacing(true);
        root.setWidthFull();
        add(root);
    }

    private Component buildTabs() {
        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("teacher.tab.details")), buildTeacherFields());
        tabs.add(new Tab(I18n.t("teacher.tab.staff")), staffEditor.buildTabs());
        return tabs;
    }

    private Component buildTeacherFields() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2));
        codeField = new TextField(I18n.t("teacher.field.code"));
        codeField.setValue(nvl(original.getCode()));
        statusCombo = new ComboBox<>(I18n.t("teacher.field.status"));
        statusCombo.setItems(IEnumTeacherStatus.Types.values());
        statusCombo.setItemLabelGenerator(value -> I18n.t("teacher.status." + value.name()));
        statusCombo.setValue(original.getStatus());
        statusCombo.setRequired(true);
        specializationField = new TextField(I18n.t("teacher.field.specialization"));
        specializationField.setValue(nvl(original.getSpecialization()));
        hireDatePicker = new DatePicker(I18n.t("teacher.field.hire.date"));
        if (original.getHireDate() != null) hireDatePicker.setValue(original.getHireDate().toLocalDate());
        qualificationsField = new TextArea(I18n.t("teacher.field.qualifications"));
        qualificationsField.setPlaceholder(I18n.t("teacher.field.qualifications.placeholder"));
        qualificationsField.setValue(join(original.getQualifications()));
        qualificationsField.setWidthFull();
        form.add(codeField, statusCombo, specializationField, hireDatePicker, qualificationsField);
        form.setColspan(qualificationsField, 2);
        return form;
    }

    private StaffDto loadStaff() {
        StaffDto reference = original.getStaffRef();
        if ((reference == null || reference.getId() == null) && original.getStaff() != null) {
            try {
                ResponseEntity<List<StaffMinDto>> response = staffService.findAllList();
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    reference = response.getBody().stream()
                            .filter(candidate -> original.getStaff().equals(candidate.getCode()))
                            .findFirst()
                            .map(candidate -> {
                                ResponseEntity<StaffDto> staffResponse = staffService.findById(candidate.getId());
                                return staffResponse.getStatusCode().is2xxSuccessful()
                                        ? staffResponse.getBody() : null;
                            })
                            .orElse(null);
                }
            } catch (Exception ex) {
                log.error("Failed to resolve linked staff {}", original.getStaff(), ex);
            }
        }
        if (reference == null || reference.getId() == null) return reference;
        try {
            ResponseEntity<StaffDto> response = staffService.findById(reference.getId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) return response.getBody();
            append(I18n.t("staff.dialog.update.error", "HTTP " + response.getStatusCode()));
        } catch (Exception ex) {
            log.error("Failed to load linked staff {}", reference.getId(), ex);
            append(I18n.t("staff.dialog.update.error", ex.getMessage()));
        }
        return reference;
    }

    @Override
    protected boolean onOk() {
        if (!staffEditor.isValid() || statusCombo.getValue() == null) {
            append(I18n.t("teacher.error.required.fields"));
            return false;
        }
        parentView.showLoading(true);
        boolean staffSaved = false;
        try {
            StaffDto editedStaff = staffEditor.applyTo(
                    staff == null ? StaffDto.builder().build() : staff);
            boolean creatingStaff = editedStaff.getId() == null;
            ResponseEntity<StaffDto> staffResponse = creatingStaff
                    ? staffService.create(editedStaff)
                    : staffService.update(editedStaff.getId(), editedStaff);
            if (!staffResponse.getStatusCode().is2xxSuccessful() || staffResponse.getBody() == null) {
                append(I18n.t(creatingStaff
                                ? "staff.dialog.create.error" : "staff.dialog.update.error",
                        "HTTP " + staffResponse.getStatusCode()));
                return false;
            }
            StaffDto updatedStaff = staffResponse.getBody();
            staff = updatedStaff;
            staffSaved = true;
            staffEditor.savePendingFiles(updatedStaff.getId());
            original.setStaffRef(updatedStaff);
            original.setStaff(updatedStaff.getCode());
            original.setFirstName(updatedStaff.getFirstName());
            original.setLastName(updatedStaff.getLastName());
            original.setEmail(updatedStaff.getEmail());
            original.setPhone(updatedStaff.getPhone());
            original.setCode(codeField.getValue());
            original.setStatus(statusCombo.getValue());
            original.setSpecialization(specializationField.getValue());
            LocalDate hireDate = hireDatePicker.getValue();
            original.setHireDate(hireDate == null ? null : hireDate.atStartOfDay());
            original.setQualifications(csv(qualificationsField.getValue()));
            ResponseEntity<TeacherDto> response = service.update(original.getId(), original);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t(staffSaved
                                ? "teacher.dialog.update.partial.error"
                                : "teacher.dialog.update.error",
                        "HTTP " + response.getStatusCode()));
                return false;
            }
            append(I18n.t("teacher.dialog.update.success"));
            return true;
        } catch (Exception ex) {
            log.error("Error updating teacher", ex);
            append(I18n.t(staffSaved
                            ? "teacher.dialog.update.partial.error"
                            : "teacher.dialog.update.error",
                    ex.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    private static String nvl(String value) {
        return value == null ? "" : value;
    }

    private static String join(List<String> values) {
        return values == null ? "" : String.join(", ", values);
    }

    private static List<String> csv(String value) {
        if (value == null || value.isBlank()) return List.of();
        return Arrays.stream(value.split(",")).map(String::trim).filter(item -> !item.isEmpty()).toList();
    }
}
