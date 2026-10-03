package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.TeacherView;
import eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog.CreateStaffDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog.UpdateStaffDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Updates teacher-specific information and edits the linked staff via the staff dialogs.
 */
@Slf4j
public class UpdateTeacherDialog extends BaseActionDialog {

    private final TeacherView parentView;
    private final TeacherServiceApi service;
    private final StaffFacadeServiceApi staffService;
    private final TeacherDto original;

    private ComboBox<StaffMinDto> staffCombo;
    private final List<StaffMinDto> staffOptions = new ArrayList<>();
    private Span selectedStaff;
    private TextField codeField;
    private ComboBox<IEnumTeacherStatus.Types> statusCombo;
    private TextField specializationField;
    private DatePicker hireDatePicker;
    private TextArea qualificationsField;

    public UpdateTeacherDialog(TeacherView parentView,
                               TeacherServiceApi service,
                               StaffFacadeServiceApi staffService,
                               TeacherDto original,
                               Runnable onSuccess) {
        super(I18n.t("teacher.dialog.update.title",
                original.getFirstName() + " " + original.getLastName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.staffService = staffService;
        this.original = original;

        setOkButtonText(I18n.t("teacher.dialog.update.button"));
        setWidth("760px");
        setMaxWidth("95%");
        setResizable(true);

        VerticalLayout root = new VerticalLayout();
        root.setPadding(false);
        root.setSpacing(true);
        root.setWidthFull();
        root.add(buildStaffSection(), buildTeacherFields());
        add(root);

        prefill();
        loadStaffChoices(original.getStaffRef() == null
                ? null : original.getStaffRef().getId());
    }

    private VerticalLayout buildStaffSection() {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(false);
        section.setSpacing(true);
        section.setWidthFull();

        staffCombo = new ComboBox<>(I18n.t("teacher.field.staff.link"));
        staffCombo.setPlaceholder(I18n.t("teacher.field.staff.link.placeholder"));
        staffCombo.setItemLabelGenerator(this::staffLabel);
        staffCombo.setWidthFull();
        staffCombo.addValueChangeListener(event -> updateStaffSummary());

        Button createStaff = new Button(I18n.t("teacher.field.staff.create.button"),
                event -> new CreateStaffDialog(staffService, this::onStaffCreated,
                        parentView::showLoading).open());
        createStaff.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        Button editStaff = new Button(I18n.t("teacher.field.staff.edit.button"),
                event -> openStaffEditor());
        editStaff.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        selectedStaff = new Span();
        selectedStaff.setVisible(false);
        section.add(staffCombo, createStaff, editStaff, selectedStaff);
        return section;
    }

    private VerticalLayout buildTeacherFields() {
        VerticalLayout wrapper = new VerticalLayout();
        wrapper.setPadding(false);
        wrapper.setSpacing(true);
        wrapper.setWidthFull();

        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2));

        codeField = new TextField(I18n.t("teacher.field.code"));
        statusCombo = new ComboBox<>(I18n.t("teacher.field.status"));
        statusCombo.setItems(IEnumTeacherStatus.Types.values());
        statusCombo.setItemLabelGenerator(status -> I18n.t("teacher.status." + status.name()));
        statusCombo.setRequired(true);

        specializationField = new TextField(I18n.t("teacher.field.specialization"));
        hireDatePicker = new DatePicker(I18n.t("teacher.field.hire.date"));
        qualificationsField = new TextArea(I18n.t("teacher.field.qualifications"));
        qualificationsField.setPlaceholder(I18n.t("teacher.field.qualifications.placeholder"));
        qualificationsField.setWidthFull();

        form.add(codeField, statusCombo);
        form.add(specializationField, hireDatePicker);
        form.add(qualificationsField, 2);
        wrapper.add(form);
        return wrapper;
    }

    private void loadStaffChoices(Long selectedId) {
        try {
            ResponseEntity<List<StaffMinDto>> response = staffService.findAllList();
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                staffOptions.clear();
                staffOptions.addAll(response.getBody());
            } else {
                log.warn("Failed to load staff list: {}", response.getStatusCode());
            }
        } catch (Exception ex) {
            log.error("Failed to load staff list", ex);
        }

        StaffDto current = original.getStaffRef();
        if (current != null && current.getId() != null
                && staffOptions.stream().noneMatch(item -> current.getId().equals(item.getId()))) {
            staffOptions.add(toMin(current));
        }
        staffCombo.setItems(staffOptions);
        if (selectedId != null) {
            staffOptions.stream()
                    .filter(item -> selectedId.equals(item.getId()))
                    .findFirst()
                    .ifPresent(staffCombo::setValue);
        } else if (original.getStaff() != null) {
            staffOptions.stream()
                    .filter(item -> original.getStaff().equals(item.getCode()))
                    .findFirst()
                    .ifPresent(staffCombo::setValue);
        }
    }

    private void onStaffCreated(StaffDto staff) {
        if (staff == null) return;
        loadStaffChoices(staff.getId());
        original.setStaffRef(staff);
        StaffMinDto newStaff = toMin(staff);
        staffOptions.removeIf(item -> staff.getId() != null
                ? staff.getId().equals(item.getId())
                : staff.getCode() != null && staff.getCode().equals(item.getCode()));
        staffOptions.add(newStaff);
        staffCombo.setItems(staffOptions);
        staffCombo.setValue(newStaff);
    }

    private void openStaffEditor() {
        StaffMinDto selected = staffCombo.getValue();
        if (selected == null || selected.getId() == null) {
            append(I18n.t("teacher.field.staff.required"));
            return;
        }

        parentView.showLoading(true);
        try {
            ResponseEntity<StaffDto> response = staffService.findById(selected.getId());
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                append(I18n.t("staff.dialog.update.error",
                        "HTTP " + response.getStatusCode()));
                return;
            }
            new UpdateStaffDialog(staffService, response.getBody(),
                    () -> refreshSelectedStaff(selected.getId()), parentView::showLoading).open();
        } catch (Exception ex) {
            log.error("Failed to load staff {} for editing", selected.getId(), ex);
            append(I18n.t("staff.dialog.update.error", ex.getMessage()));
        } finally {
            parentView.showLoading(false);
        }
    }

    private void refreshSelectedStaff(Long staffId) {
        try {
            ResponseEntity<StaffDto> response = staffService.findById(staffId);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                StaffDto updated = response.getBody();
                original.setStaffRef(updated);
                loadStaffChoices(staffId);
                if (staffCombo.getValue() == null) {
                    StaffMinDto min = toMin(updated);
                    staffOptions.removeIf(item -> staffId.equals(item.getId()));
                    staffOptions.add(min);
                    staffCombo.setItems(staffOptions);
                    staffCombo.setValue(min);
                }
            }
        } catch (Exception ex) {
            log.error("Failed to reload staff {}", staffId, ex);
        }
    }

    private void updateStaffSummary() {
        StaffMinDto staff = staffCombo.getValue();
        selectedStaff.setVisible(staff != null);
        selectedStaff.setText(staff == null ? ""
                : I18n.t("teacher.field.staff.selected", staffLabel(staff)));
    }

    private String staffLabel(StaffMinDto staff) {
        String name = ((staff.getFirstName() == null ? "" : staff.getFirstName()) + " "
                + (staff.getLastName() == null ? "" : staff.getLastName())).trim();
        return staff.getCode() == null || staff.getCode().isBlank()
                ? name : name + " (" + staff.getCode() + ")";
    }

    private static StaffMinDto toMin(StaffDto staff) {
        return StaffMinDto.builder()
                .id(staff.getId())
                .code(staff.getCode())
                .status(staff.getStatus())
                .firstName(staff.getFirstName())
                .lastName(staff.getLastName())
                .email(staff.getEmail())
                .phone(staff.getPhone())
                .imagePath(staff.getImagePath())
                .build();
    }

    private void prefill() {
        codeField.setValue(nvl(original.getCode()));
        statusCombo.setValue(original.getStatus());
        specializationField.setValue(nvl(original.getSpecialization()));
        if (original.getHireDate() != null) {
            hireDatePicker.setValue(original.getHireDate().toLocalDate());
        }
        qualificationsField.setValue(join(original.getQualifications()));
    }

    private static String nvl(String value) {
        return value == null ? "" : value;
    }

    private static String join(List<String> values) {
        return values == null ? "" : String.join(", ", values);
    }

    private static List<String> csv(String value) {
        if (value == null || value.isBlank()) return List.of();
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .collect(Collectors.toList());
    }

    @Override
    protected boolean onOk() {
        StaffMinDto staff = staffCombo.getValue();
        if (staff == null || staff.getCode() == null || staff.getCode().isBlank()) {
            append(I18n.t("teacher.field.staff.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("teacher.error.required.fields"));
            return false;
        }

        parentView.showLoading(true);
        try {
            StaffDto linkedStaff = original.getStaffRef();
            if (linkedStaff == null || !Objects.equals(linkedStaff.getId(), staff.getId())) {
                if (staff.getId() == null) {
                    append(I18n.t("teacher.field.staff.required"));
                    return false;
                }
                ResponseEntity<StaffDto> staffResponse = staffService.findById(staff.getId());
                if (!staffResponse.getStatusCode().is2xxSuccessful()
                        || staffResponse.getBody() == null) {
                    append(I18n.t("staff.dialog.update.error",
                            "HTTP " + staffResponse.getStatusCode()));
                    return false;
                }
                linkedStaff = staffResponse.getBody();
                original.setStaffRef(linkedStaff);
            }

            original.setStaff(staff.getCode());
            original.setFirstName(linkedStaff.getFirstName());
            original.setLastName(linkedStaff.getLastName());
            original.setEmail(linkedStaff.getEmail());
            original.setPhone(linkedStaff.getPhone());
            original.setCode(codeField.getValue());
            original.setStatus(statusCombo.getValue());
            original.setSpecialization(specializationField.getValue());
            LocalDate hireDate = hireDatePicker.getValue();
            original.setHireDate(hireDate == null ? null : hireDate.atStartOfDay());
            original.setQualifications(csv(qualificationsField.getValue()));

            ResponseEntity<TeacherDto> response = service.update(original.getId(), original);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("teacher.dialog.update.error",
                        "HTTP " + response.getStatusCode()));
                return false;
            }

            append(I18n.t("teacher.dialog.update.success"));
            return true;
        } catch (Exception ex) {
            log.error("Error updating teacher", ex);
            append(I18n.t("teacher.dialog.update.error", ex.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}
