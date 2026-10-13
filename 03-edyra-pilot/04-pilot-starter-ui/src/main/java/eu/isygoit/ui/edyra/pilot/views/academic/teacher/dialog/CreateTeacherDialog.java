package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.enums.IEnumStaffRole;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailHero;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.TeacherView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Creates a teacher for an existing teacher-role staff member or staff entered
 * directly in this dialog. The form itself lives in
 * {@link AbstractTeacherFormDialog}; this class handles the staff selection and
 * creates staff then teacher.
 *
 * <p>The avatar shown for an already-selected staff member is <b>downloaded</b>
 * through {@link StaffFacadeServiceApi} rather than read from the DTO's static
 * {@code imagePath}.
 */
@Slf4j
public class CreateTeacherDialog extends AbstractTeacherFormDialog {

    private final List<StaffMinDto> staffOptions = new ArrayList<>();
    private ComboBox<StaffMinDto> staffCombo;
    private Button createStaffButton;
    private VerticalLayout selectedStaffHolder;
    private boolean creatingStaff;
    private StaffDto createdStaff;

    public CreateTeacherDialog(TeacherView parentView,
                               TeacherServiceApi service,
                               StaffFacadeServiceApi staffService,
                               Runnable onSuccess) {
        super(I18n.t("teacher.dialog.create.title"), onSuccess, parentView, service, staffService);
        setOkButtonText(I18n.t("teacher.dialog.create.button"));

        buildForm(new TeacherStaffEditor(null, true, staffService), buildStaffSelection());
        statusCombo.setValue(IEnumTeacherStatus.Types.ACTIVE);
        hireDatePicker.setValue(LocalDateTime.now().withSecond(0).withNano(0));
        updateStaffMode();
        loadStaffChoices(null);
    }

    private static String fullName(StaffMinDto staff) {
        return ((staff.getFirstName() == null ? "" : staff.getFirstName()) + " "
                + (staff.getLastName() == null ? "" : staff.getLastName())).trim();
    }

    /* ------------------------------------------------------------------
     * Staff selection
     * ------------------------------------------------------------------ */

    @Override
    TeacherDto target() {
        return new TeacherDto();
    }

    private Component buildStaffSelection() {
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
        createStaffButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ICON);
        createStaffButton.setAriaLabel(I18n.t("teacher.field.staff.create.button"));
        createStaffButton.setTooltipText(I18n.t("teacher.field.staff.create.button"));

        HorizontalLayout selection = new HorizontalLayout(staffCombo, createStaffButton);
        selection.setWidthFull();
        // END aligns the button with the input box: the combo only has a label above it.
        selection.setAlignItems(FlexComponent.Alignment.END);
        selection.expand(staffCombo);

        selectedStaffHolder = new VerticalLayout();
        selectedStaffHolder.setPadding(false);
        selectedStaffHolder.setSpacing(false);
        selectedStaffHolder.setWidthFull();
        selectedStaffHolder.setVisible(false);

        VerticalLayout header = PilotDialogLayout.stack();
        header.add(selection,
                PilotDialogLayout.help(I18n.t("teacher.field.staff.link.helper")),
                selectedStaffHolder);
        return header;
    }

    private void loadStaffChoices(Long selectedId) {
        try {
            ResponseEntity<List<StaffMinDto>> response = staffService.findAllList();
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                staffOptions.clear();
                response.getBody().stream().filter(this::isTeacher).forEach(staffOptions::add);
            } else {
                log.warn("Failed to load staff list: {}", response == null ? "no response" : response.getStatusCode());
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

    /**
     * Existing staff selected: only the teacher tab is shown. New staff: photo and
     * all tabs are shown. Nothing chosen yet: only the selection is shown.
     */
    private void updateStaffMode() {
        StaffMinDto selected = staffCombo.getValue();
        boolean hasSelectedStaff = selected != null;
        boolean inlineStaff = creatingStaff && !hasSelectedStaff;

        createStaffButton.setVisible(!hasSelectedStaff && !creatingStaff);
        staffEditor.photoSection().setVisible(inlineStaff);
        staffTabs.forEach(tab -> tab.setVisible(inlineStaff));
        tabs.setVisible(hasSelectedStaff || inlineStaff);
        tabs.setSelectedTab(teacherTab);

        selectedStaffHolder.removeAll();
        selectedStaffHolder.setVisible(hasSelectedStaff);
        if (hasSelectedStaff) {
            selectedStaffHolder.add(buildSelectedStaffHero(selected));
        }
    }

    private Component buildSelectedStaffHero(StaffMinDto selected) {
        String email = selected.getEmail();
        if (selected.getId() != null) {
            try {
                ResponseEntity<StaffDto> response = staffService.findById(selected.getId());
                if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    if (response.getBody().getEmail() != null) {
                        email = response.getBody().getEmail();
                    }
                }
            } catch (Exception ex) {
                log.warn("Failed to load selected teacher staff details {}", selected.getId(), ex);
            }
        }

        List<Component> chips = new ArrayList<>();
        if (selected.getCode() != null && !selected.getCode().isBlank()) {
            Span codeChip = new Span(selected.getCode());
            codeChip.addClassName("status-chip");
            codeChip.addClassName("status-chip--neutral");
            chips.add(codeChip);
        }

        return new DetailHero(downloadSelectedStaffAvatar(selected), selected.getImagePath(),
                fullName(selected), email, chips.toArray(Component[]::new));
    }

    /**
     * Downloads the selected staff member's avatar via {@link StaffFacadeServiceApi}.
     * Returns {@code null} when the download yields nothing, so the hero can
     * fall back to {@link StaffMinDto#getImagePath()}.
     */
    private StreamResource downloadSelectedStaffAvatar(StaffMinDto selected) {
        if (staffService == null || selected == null || selected.getId() == null) return null;
        try {
            ResponseEntity<Resource> response = staffService.downloadImage(selected.getId());
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                byte[] bytes = response.getBody().getContentAsByteArray();
                if (bytes != null && bytes.length > 0) {
                    return new StreamResource("staff_" + selected.getId() + ".jpg",
                            () -> new ByteArrayInputStream(bytes));
                }
            }
        } catch (Exception ex) {
            log.warn("Failed to download avatar for selected staff {}", selected.getId(), ex);
        }
        return null;
    }

    private boolean isTeacher(StaffMinDto staff) {
        return staff != null && staff.getRole() == IEnumStaffRole.Types.TEACHER;
    }

    private String staffLabel(StaffMinDto staff) {
        String name = fullName(staff);
        return staff.getCode() == null || staff.getCode().isBlank() ? name : name + " (" + staff.getCode() + ")";
    }

    /* ------------------------------------------------------------------
     * Save
     * ------------------------------------------------------------------ */

    @Override
    boolean persist() {
        StaffDto staff = selectedStaff();
        if (staff == null) return false;

        TeacherDto teacher = target();
        applyTeacher(teacher);
        applyStaffLink(teacher, staff);

        ResponseEntity<TeacherDto> response;
        try {
            response = service.create(teacher);
        } catch (Exception ex) {
            log.error("Error creating teacher", ex);
            discardCreatedStaff();
            append(I18n.t("teacher.dialog.create.error", ex.getMessage()));
            return false;
        }

        if (response == null
                || !response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            discardCreatedStaff();
            String reason = response == null ? "no response" : "HTTP " + response.getStatusCode();
            append(I18n.t("teacher.dialog.create.error", reason));
            return false;
        }
        createdStaff = null;
        append(I18n.t("teacher.dialog.create.success"));
        return true;
    }

    @Override
    void onPersistError(Exception ex) {
        log.error("Error creating teacher", ex);
        discardCreatedStaff();
        append(I18n.t("teacher.dialog.create.error", ex.getMessage()));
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
            if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
            append(I18n.t("staff.dialog.update.error",
                    response == null ? "no response" : "HTTP " + response.getStatusCode()));
            return null;
        }
        if (!creatingStaff || !staffEditor.isValid()) {
            append(I18n.t("teacher.field.staff.required"));
            return null;
        }
        boolean creating = createdStaff == null;
        StaffDto candidate = staffEditor.applyTo(
                creating ? StaffDto.builder().build() : createdStaff);
        ResponseEntity<StaffDto> response = creating
                ? staffService.create(candidate)
                : staffService.update(createdStaff.getId(), candidate);
        if (response == null
                || !response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            append(I18n.t(creating ? "staff.dialog.create.error" : "staff.dialog.update.error",
                    response == null ? "no response" : "HTTP " + response.getStatusCode()));
            return null;
        }
        createdStaff = response.getBody();
        staffEditor.savePendingFiles(createdStaff.getId());
        return createdStaff;
    }

    private boolean discardCreatedStaff() {
        if (createdStaff == null || createdStaff.getId() == null) return true;
        try {
            ResponseEntity<?> response = staffService.delete(createdStaff.getId());
            if (response != null
                    && (response.getStatusCode().is2xxSuccessful()
                    || response.getStatusCode().value() == 404)) {
                createdStaff = null;
                return true;
            }
            log.error("Failed to remove unlinked staff {} after teacher creation failed: {}",
                    createdStaff.getId(), response == null ? "no response" : response.getStatusCode());
        } catch (Exception ex) {
            log.error("Failed to remove unlinked staff {} after teacher creation failed",
                    createdStaff.getId(), ex);
        }
        return false;
    }
}