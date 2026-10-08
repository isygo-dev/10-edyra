package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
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
import eu.isygoit.enums.IEnumStaffRole;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.TeacherView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Creates a teacher for an existing teacher-role staff member or staff entered
 * directly in this dialog.
 */
@Slf4j
public class CreateTeacherDialog extends PilotActionDialog {

    private final TeacherView parentView;
    private final TeacherServiceApi service;
    private final StaffFacadeServiceApi staffService;
    private final List<StaffMinDto> staffOptions = new ArrayList<>();

    private ComboBox<StaffMinDto> staffCombo;
    private Button createStaffButton;
    private Span selectedStaff;
    private HorizontalLayout selectedStaffSummary;
    private Image selectedStaffImage;
    private Icon selectedStaffPlaceholder;
    private Component teacherTabs;
    private Component inlineStaffProfile;
    private Component inlineStaffTabs;
    private TeacherStaffEditor inlineStaffEditor;
    private boolean creatingStaff;
    private StaffDto createdStaff;
    private TextField codeField;
    private ComboBox<IEnumTeacherStatus.Types> statusCombo;
    private TextField specializationField;
    private DateTimePicker hireDatePicker;
    private TextArea qualificationsField;

    public CreateTeacherDialog(TeacherView parentView, TeacherServiceApi service,
                               StaffFacadeServiceApi staffService, Runnable onSuccess) {
        super(I18n.t("teacher.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.staffService = staffService;

        setOkButtonText(I18n.t("teacher.dialog.create.button"));
        setWidth("var(--dialog-width-standard, 920px)");
        setMaxWidth("95%");
        setResizable(true);

        VerticalLayout root = new VerticalLayout(buildStaffSelection());
        root.setPadding(false);
        root.setSpacing(true);
        root.setWidthFull();

        inlineStaffEditor = new TeacherStaffEditor(null, true, staffService);
        inlineStaffProfile = inlineStaffEditor.buildProfileSection();
        inlineStaffProfile.setVisible(false);
        inlineStaffTabs = inlineStaffEditor.buildTabs();
        inlineStaffTabs.setVisible(false);
        teacherTabs = buildTeacherTabs();
        teacherTabs.setVisible(false);
        root.add(inlineStaffProfile, inlineStaffTabs, teacherTabs);
        add(root);
        loadStaffChoices(null);
    }

    private Component buildStaffSelection() {
        VerticalLayout selection = new VerticalLayout();
        selection.setPadding(false);
        selection.setSpacing(false);
        selection.setWidthFull();

        staffCombo = new ComboBox<>(I18n.t("teacher.field.staff.link"));
        staffCombo.setPlaceholder(I18n.t("teacher.field.staff.link.placeholder"));
        staffCombo.setItemLabelGenerator(this::staffLabel);
        staffCombo.setWidthFull();
        staffCombo.setClearButtonVisible(true);
        staffCombo.addValueChangeListener(event -> {
            if (event.getValue() != null) creatingStaff = false;
            updateStaffMode();
        });

        createStaffButton = new Button(new Icon(VaadinIcon.PLUS), event -> {
            staffCombo.clear();
            creatingStaff = true;
            updateStaffMode();
        });
        createStaffButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        createStaffButton.setAriaLabel(I18n.t("teacher.field.staff.create.button"));
        createStaffButton.setTooltipText(I18n.t("teacher.field.staff.create.button"));
        selectedStaff = new Span();
        selectedStaffImage = new Image();
        selectedStaffImage.setWidth("100%");
        selectedStaffImage.setHeight("100%");
        selectedStaffImage.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-img-1e5126a");
        selectedStaffImage.setVisible(false);
        selectedStaffPlaceholder = VaadinIcon.USER.create();
        selectedStaffPlaceholder.setSize("36px");
        selectedStaffPlaceholder.addClassName(
                "edyra-strategic-staff-dialog-staff-details-view-dialog-icon-1a38f4e");
        Div avatar = new Div(selectedStaffPlaceholder, selectedStaffImage);
        avatar.addClassName("edyra-strategic-staff-dialog-staff-details-view-dialog-avatar-wrap-45ba542");
        selectedStaffSummary = new HorizontalLayout(avatar, selectedStaff);
        selectedStaffSummary.setAlignItems(FlexComponent.Alignment.CENTER);
        selectedStaffSummary.setSpacing(true);
        selectedStaffSummary.setVisible(false);
        HorizontalLayout staffSelection = new HorizontalLayout(staffCombo, createStaffButton);
        staffSelection.setWidthFull();
        staffSelection.setAlignItems(FlexComponent.Alignment.END);
        staffSelection.expand(staffCombo);
        selection.add(staffSelection, selectedStaffSummary);
        return selection;
    }

    private Component buildTeacherTabs() {
        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("teacher.tab.details")), buildTeacherFields());
        return tabs;
    }

    private Component buildTeacherFields() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2));
        codeField = new TextField(I18n.t("teacher.field.code"));
        codeField.setReadOnly(true);
        codeField.setWidthFull();
        statusCombo = new ComboBox<>(I18n.t("teacher.field.status"));
        statusCombo.setItems(IEnumTeacherStatus.Types.values());
        statusCombo.setItemLabelGenerator(value -> I18n.t("teacher.status." + value.name()));
        statusCombo.setValue(IEnumTeacherStatus.Types.ACTIVE);
        statusCombo.setRequired(true);
        statusCombo.setRequiredIndicatorVisible(true);
        statusCombo.setWidthFull();
        specializationField = new TextField(I18n.t("teacher.field.specialization"));
        specializationField.setWidthFull();
        hireDatePicker = new DateTimePicker(I18n.t("teacher.field.hire.date"));
        hireDatePicker.setValue(LocalDateTime.now().withSecond(0).withNano(0));
        hireDatePicker.setWidthFull();
        qualificationsField = new TextArea(I18n.t("teacher.field.qualifications"));
        qualificationsField.setPlaceholder(I18n.t("teacher.field.qualifications.placeholder"));
        qualificationsField.setWidthFull();
        qualificationsField.setMinHeight("80px");
        form.add(codeField, statusCombo, specializationField, hireDatePicker, qualificationsField);
        form.setColspan(qualificationsField, 2);
        return form;
    }

    private void loadStaffChoices(Long selectedId) {
        try {
            ResponseEntity<List<StaffMinDto>> response = staffService.findAllList();
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                staffOptions.clear();
                response.getBody().stream().filter(this::isTeacher).forEach(staffOptions::add);
            } else {
                log.warn("Failed to load staff list: {}", response.getStatusCode());
            }
        } catch (Exception ex) {
            log.error("Failed to load staff list", ex);
        }
        staffCombo.setItems(staffOptions);
        if (selectedId != null) {
            staffOptions.stream().filter(staff -> selectedId.equals(staff.getId()))
                    .findFirst().ifPresent(staffCombo::setValue);
        }
    }

    private void updateStaffMode() {
        StaffMinDto selected = staffCombo.getValue();
        boolean hasSelectedStaff = selected != null;
        createStaffButton.setVisible(!hasSelectedStaff && !creatingStaff);
        inlineStaffProfile.setVisible(creatingStaff && !hasSelectedStaff);
        inlineStaffTabs.setVisible(creatingStaff && !hasSelectedStaff);
        teacherTabs.setVisible(creatingStaff || hasSelectedStaff);
        selectedStaffSummary.setVisible(hasSelectedStaff);
        selectedStaff.setText(hasSelectedStaff
                ? I18n.t("teacher.field.staff.selected", staffLabel(selected)) : "");
        if (hasSelectedStaff) updateSelectedStaffAvatar(selected);
    }

    private void updateSelectedStaffAvatar(StaffMinDto selected) {
        selectedStaffImage.setVisible(false);
        selectedStaffPlaceholder.setVisible(true);
        if (selected.getId() == null) return;
        try {
            ResponseEntity<StaffDto> response = staffService.findById(selected.getId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null
                    && response.getBody().getImagePath() != null
                    && !response.getBody().getImagePath().isBlank()) {
                selectedStaffImage.setSrc(response.getBody().getImagePath());
                selectedStaffImage.setVisible(true);
                selectedStaffPlaceholder.setVisible(false);
            }
        } catch (Exception ex) {
            log.warn("Failed to load selected teacher staff avatar {}", selected.getId(), ex);
        }
    }

    private boolean isTeacher(StaffMinDto staff) {
        return staff != null && staff.getRole() == IEnumStaffRole.Types.TEACHER;
    }

    private String staffLabel(StaffMinDto staff) {
        String name = ((staff.getFirstName() == null ? "" : staff.getFirstName()) + " "
                + (staff.getLastName() == null ? "" : staff.getLastName())).trim();
        return staff.getCode() == null || staff.getCode().isBlank() ? name : name + " (" + staff.getCode() + ")";
    }

    @Override
    protected boolean onOk() {
        if (statusCombo.getValue() == null) {
            append(I18n.t("teacher.error.required.fields"));
            return false;
        }
        parentView.showLoading(true);
        try {
            StaffDto staff = selectedStaff();
            if (staff == null) return false;

            TeacherDto teacher = TeacherDto.builder()
                    .code(codeField.getValue())
                    .firstName(staff.getFirstName())
                    .lastName(staff.getLastName())
                    .email(staff.getEmail())
                    .phone(staff.getPhone())
                    .status(statusCombo.getValue())
                    .specialization(specializationField.getValue())
                    .hireDate(hireDatePicker.getValue())
                    .qualifications(csv(qualificationsField.getValue()))
                    .staff(staff.getCode())
                    .build();
            ResponseEntity<TeacherDto> response = service.create(teacher);
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null
                    || response.getBody().getId() == null) {
                discardCreatedStaff();
                append(I18n.t("teacher.dialog.create.error", "HTTP " + response.getStatusCode()));
                return false;
            }
            createdStaff = null;
            append(I18n.t("teacher.dialog.create.success"));
            return true;
        } catch (Exception ex) {
            log.error("Error creating teacher", ex);
            discardCreatedStaff();
            append(I18n.t("teacher.dialog.create.error", ex.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    private StaffDto selectedStaff() {
        StaffMinDto selected = staffCombo.getValue();
        if (selected != null) {
            if (createdStaff != null && !discardCreatedStaff()) return null;
            if (!isTeacher(selected)) {
                append(I18n.t("teacher.field.staff.required"));
                return null;
            }
            if (selected.getId() == null) {
                return StaffDto.builder()
                        .code(selected.getCode())
                        .firstName(selected.getFirstName())
                        .lastName(selected.getLastName())
                        .email(selected.getEmail())
                        .phone(selected.getPhone())
                        .role(selected.getRole())
                        .status(selected.getStatus())
                        .build();
            }
            ResponseEntity<StaffDto> response = staffService.findById(selected.getId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) return response.getBody();
            append(I18n.t("staff.dialog.update.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        if (!creatingStaff || !inlineStaffEditor.isValid()) {
            append(I18n.t("teacher.field.staff.required"));
            return null;
        }
        boolean creating = createdStaff == null;
        StaffDto candidate = inlineStaffEditor.applyTo(
                creating ? StaffDto.builder().build() : createdStaff);
        ResponseEntity<StaffDto> response = creating
                ? staffService.create(candidate)
                : staffService.update(createdStaff.getId(), candidate);
        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null
                || response.getBody().getId() == null) {
            append(I18n.t(creating ? "staff.dialog.create.error" : "staff.dialog.update.error",
                    "HTTP " + response.getStatusCode()));
            return null;
        }
        createdStaff = response.getBody();
        inlineStaffEditor.savePendingFiles(createdStaff.getId());
        return createdStaff;
    }

    private boolean discardCreatedStaff() {
        if (createdStaff == null || createdStaff.getId() == null) return true;
        try {
            ResponseEntity<?> response = staffService.delete(createdStaff.getId());
            if (response.getStatusCode().is2xxSuccessful() || response.getStatusCode().value() == 404) {
                createdStaff = null;
                return true;
            }
            log.error("Failed to remove unlinked staff {} after teacher creation failed: {}",
                    createdStaff.getId(), response.getStatusCode());
        } catch (Exception ex) {
            log.error("Failed to remove unlinked staff {} after teacher creation failed",
                    createdStaff.getId(), ex);
        }
        return false;
    }

    private static List<String> csv(String value) {
        if (value == null || value.isBlank()) return List.of();
        return Arrays.stream(value.split(",")).map(String::trim).filter(item -> !item.isEmpty()).toList();
    }
}
