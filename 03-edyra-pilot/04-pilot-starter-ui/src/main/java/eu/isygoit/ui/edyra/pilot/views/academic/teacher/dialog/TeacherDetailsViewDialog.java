package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Span;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog.StaffDetailsViewDialog;
import lombok.extern.slf4j.Slf4j;

/**
 * Read-only teacher details are presented using the linked staff details dialog.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class TeacherDetailsViewDialog extends DetailsViewDialog {

    public TeacherDetailsViewDialog(TeacherDto teacher,
                                    TeacherServiceApi teacherService,
                                    StaffFacadeServiceApi staffService) {
        this(resolveStaff(teacher, teacherService, staffService), staffService);
    }

    private TeacherDetailsViewDialog(StaffDto staff, StaffFacadeServiceApi staffService) {
        super(I18n.t("staff.dialog.details.title",
                staff == null ? "" : fullName(staff)));
        setWidth("920px");
        setMaxWidth("95%");
        setResizable(true);

        if (staff == null) {
            add(new Span(I18n.t("teacher.files.no.linked.staff")));
        } else {
            add(new StaffDetailsViewDialog(staff, staffService).buildStaffContent());
        }
    }

    private static StaffDto resolveStaff(TeacherDto teacher,
                                        TeacherServiceApi teacherService,
                                        StaffFacadeServiceApi staffService) {
        if (teacher == null) return null;

        TeacherDto resolvedTeacher = teacher;
        if ((resolvedTeacher.getStaffRef() == null
                || resolvedTeacher.getStaffRef().getId() == null)
                && teacher.getId() != null
                && teacherService != null) {
            try {
                var response = teacherService.findById(teacher.getId());
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    resolvedTeacher = response.getBody();
                }
            } catch (Exception ex) {
                log.warn("Failed to reload teacher {}", teacher.getId(), ex);
            }
        }

        StaffDto staff = resolvedTeacher.getStaffRef();
        if (staff == null || staff.getId() == null || staffService == null) {
            return staff;
        }
        try {
            var response = staffService.findById(staff.getId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception ex) {
            log.warn("Failed to reload staff {}", staff.getId(), ex);
        }
        return staff;
    }

    private static String fullName(StaffDto staff) {
        String firstName = staff.getFirstName() == null ? "" : staff.getFirstName();
        String lastName = staff.getLastName() == null ? "" : staff.getLastName();
        return (firstName + " " + lastName).trim();
    }
}
