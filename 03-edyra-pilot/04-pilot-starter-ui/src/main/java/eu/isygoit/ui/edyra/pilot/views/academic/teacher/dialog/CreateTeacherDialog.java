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
import java.util.stream.Collectors;

/**
 * Creates a teacher profile for an existing or newly created staff member.
 */
@Slf4j
public class CreateTeacherDialog extends BaseActionDialog {

    private final TeacherView parentView;
    private final TeacherServiceApi service;
    private final StaffFacadeServiceApi staffService;

    private ComboBox<StaffMinDto> staffCombo;
    private Button editStaffButton;
    private final List<StaffMinDto> staffOptions = new ArrayList<>();
    private Span selectedStaff;
    private VerticalLayout teacherFields;
    private TextField codeField;
    private ComboBox<IEnumTeacherStatus.Types> statusCombo;
    private TextField specializationField;
    private DatePicker hireDatePicker;
    private TextArea qualificationsField;

    public CreateTeacherDialog(TeacherView parentView,
                               TeacherServiceApi service,
                               StaffFacadeServiceApi staffService,
                               Runnable onSuccess) {
        super(I18n.t("teacher.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.staffService = staffService;

        setOkButtonText(I18n.t("teacher.dialog.create.button"));
        setWidth("760px");
        setMaxWidth("95%");
        setResizable(true);

        VerticalLayout root = new VerticalLayout();
        root.setPadding(false);
        root.setSpacing(true);
        root.setWidthFull();
        root.add(buildStaffSelection(), buildTeacherFields());
        add(root);

        loadStaffChoices(null);
    }

    private VerticalLayout buildStaffSelection() {
        VerticalLayout selection = new VerticalLayout();
        selection.setPadding(false);
        selection.setSpacing(true);
        selection.setWidthFull();

        staffCombo = new ComboBox<>(I18n.t("teacher.field.staff.link"));
        staffCombo.setPlaceholder(I18n.t("teacher.field.staff.link.placeholder"));
        staffCombo.setItemLabelGenerator(this::staffLabel);
        staffCombo.setWidthFull();
        staffCombo.addValueChangeListener(event -> updateTeacherFieldsVisibility());

        Button createStaff = new Button(I18n.t("teacher.field.staff.create.button"),
                event -> new CreateStaffDialog(staffService, this::onStaffCreated,
                        parentView::showLoading).open());
        createStaff.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        editStaffButton = new Button(I18n.t("teacher.field.staff.edit.button"),
                event -> openStaffEditor());
        editStaffButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        editStaffButton.setEnabled(false);

        selectedStaff = new Span();
        selectedStaff.setVisible(false);

        selection.add(staffCombo, createStaff, editStaffButton, selectedStaff);
        return selection;
    }

    private VerticalLayout buildTeacherFields() {
        teacherFields = new VerticalLayout();
        teacherFields.setPadding(false);
        teacherFields.setSpacing(true);
        teacherFields.setWidthFull();
        teacherFields.setVisible(false);

        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2));

        codeField = new TextField(I18n.t("teacher.field.code"));
        statusCombo = new ComboBox<>(I18n.t("teacher.field.status"));
        statusCombo.setItems(IEnumTeacherStatus.Types.values());
        statusCombo.setItemLabelGenerator(status -> I18n.t("teacher.status." + status.name()));
        statusCombo.setValue(IEnumTeacherStatus.Types.ACTIVE);
        statusCombo.setRequired(true);

        specializationField = new TextField(I18n.t("teacher.field.specialization"));
        hireDatePicker = new DatePicker(I18n.t("teacher.field.hire.date"));
        hireDatePicker.setValue(LocalDate.now());
        qualificationsField = new TextArea(I18n.t("teacher.field.qualifications"));
        qualificationsField.setPlaceholder(I18n.t("teacher.field.qualifications.placeholder"));
        qualificationsField.setWidthFull();

        form.add(codeField, statusCombo);
        form.add(specializationField, hireDatePicker);
        form.add(qualificationsField, 2);
        teacherFields.add(form);
        return teacherFields;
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
        staffCombo.setItems(staffOptions);
        if (selectedId != null) {
            staffOptions.stream()
                    .filter(item -> selectedId.equals(item.getId()))
                    .findFirst()
                    .ifPresent(staffCombo::setValue);
        }
    }

    private void onStaffCreated(StaffDto staff) {
        if (staff == null) return;

        loadStaffChoices(staff.getId());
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
        if (selected == null || selected.getId() == null) return;

        parentView.showLoading(true);
        try {
            ResponseEntity<StaffDto> response = staffService.findById(selected.getId());
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                append(I18n.t("staff.dialog.update.error",
                        "HTTP " + response.getStatusCode()));
                return;
            }
            new UpdateStaffDialog(staffService, response.getBody(),
                    () -> loadStaffChoices(selected.getId()), parentView::showLoading).open();
        } catch (Exception ex) {
            log.error("Failed to load staff {} for editing", selected.getId(), ex);
            append(I18n.t("staff.dialog.update.error", ex.getMessage()));
        } finally {
            parentView.showLoading(false);
        }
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

    private String staffLabel(StaffMinDto staff) {
        String name = ((staff.getFirstName() == null ? "" : staff.getFirstName()) + " "
                + (staff.getLastName() == null ? "" : staff.getLastName())).trim();
        return staff.getCode() == null || staff.getCode().isBlank()
                ? name : name + " (" + staff.getCode() + ")";
    }

    private void updateTeacherFieldsVisibility() {
        StaffMinDto staff = staffCombo.getValue();
        editStaffButton.setEnabled(staff != null && staff.getId() != null);
        teacherFields.setVisible(staff != null);
        selectedStaff.setVisible(staff != null);
        if (staff != null) {
            selectedStaff.setText(I18n.t("teacher.field.staff.selected", staffLabel(staff)));
        } else {
            selectedStaff.setText("");
        }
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
            LocalDate hireDate = hireDatePicker.getValue();
            TeacherDto newTeacher = TeacherDto.builder()
                    .code(codeField.getValue())
                    .firstName(staff.getFirstName())
                    .lastName(staff.getLastName())
                    .email(staff.getEmail())
                    .phone(staff.getPhone())
                    .status(statusCombo.getValue())
                    .specialization(specializationField.getValue())
                    .hireDate(hireDate == null ? null : hireDate.atStartOfDay())
                    .qualifications(csv(qualificationsField.getValue()))
                    .staff(staff.getCode())
                    .build();

            ResponseEntity<TeacherDto> response = service.create(newTeacher);
            if (!response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null
                    || response.getBody().getId() == null) {
                append(I18n.t("teacher.dialog.create.error",
                        "HTTP " + response.getStatusCode()));
                return false;
            }

            append(I18n.t("teacher.dialog.create.success"));
            return true;
        } catch (Exception ex) {
            log.error("Error creating teacher", ex);
            append(I18n.t("teacher.dialog.create.error", ex.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}
