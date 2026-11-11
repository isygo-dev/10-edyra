package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.TeacherView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.List;

/**
 * Edits the linked staff record and teacher record in one dialog.
 */
@Slf4j
public class UpdateTeacherDialog extends AbstractTeacherFormDialog {

    private final TeacherDto original;
    private StaffDto staff;
    private boolean staffSaved;

    public UpdateTeacherDialog(TeacherView parentView,
                               TeacherServiceApi service,
                               StaffFacadeServiceApi staffService,
                               AnnexServiceApi annexService,
                               TeacherDto original,
                               Runnable onSuccess) {
        super(I18n.t("teacher.dialog.update.title", displayName(original)),
                onSuccess, parentView, service, staffService, annexService);
        this.original = original;
        setOkButtonText(I18n.t("teacher.dialog.update.button"));

        staff = loadStaff();
        buildForm(new TeacherStaffEditor(staff, true, staffService), null);
        fillTeacher(original);
        loadPlanningProfiles(original.getCode());
    }

    private static String displayName(TeacherDto t) {
        if (t == null) return "";
        StaffDto ref = t.getStaffRef();
        if (ref != null && (ref.getFirstName() != null || ref.getLastName() != null)) {
            return ((ref.getFirstName() == null ? "" : ref.getFirstName()) + " "
                    + (ref.getLastName() == null ? "" : ref.getLastName())).trim();
        }
        return t.getCode() != null ? t.getCode() : "";
    }

    @Override
    TeacherDto target() {
        return original;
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
    boolean persist() {
        if (!staffEditor.isValid()) {
            append(I18n.t("teacher.error.required.fields"));
            return false;
        }

        staffSaved = false;
        StaffDto editedStaff = staffEditor.applyTo(staff == null ? StaffDto.builder().build() : staff);
        boolean creatingStaff = editedStaff.getId() == null;
        ResponseEntity<StaffDto> staffResponse = creatingStaff
                ? staffService.create(editedStaff)
                : staffService.update(editedStaff.getId(), editedStaff);
        if (!staffResponse.getStatusCode().is2xxSuccessful() || staffResponse.getBody() == null) {
            append(I18n.t(creatingStaff ? "staff.dialog.create.error" : "staff.dialog.update.error",
                    "HTTP " + staffResponse.getStatusCode()));
            return false;
        }
        StaffDto updatedStaff = staffResponse.getBody();
        staff = updatedStaff;
        staffSaved = true;
        staffEditor.savePendingFiles(updatedStaff.getId());

        TeacherDto teacher = target();
        applyStaffLink(teacher, updatedStaff);
        applyTeacher(teacher);

        ResponseEntity<TeacherDto> response = service.update(teacher.getId(), teacher);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("teacher.dialog.update.partial.error", "HTTP " + response.getStatusCode()));
            return false;
        }
        try {
            persistPlanningProfiles(teacher.getCode());
        } catch (Exception ex) {
            log.error("Teacher {} was updated but planning profiles were not", teacher.getCode(), ex);
            append(I18n.t("teacher.planning.save.partial.error", ex.getMessage()));
            return false;
        }
        append(I18n.t("teacher.dialog.update.success"));
        return true;
    }

    @Override
    void onPersistError(Exception ex) {
        log.error("Error updating teacher", ex);
        append(I18n.t(staffSaved ? "teacher.dialog.update.partial.error" : "teacher.dialog.update.error",
                ex.getMessage()));
    }
}