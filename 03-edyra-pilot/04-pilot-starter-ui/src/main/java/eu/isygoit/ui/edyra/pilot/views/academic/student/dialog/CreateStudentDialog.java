package eu.isygoit.ui.edyra.pilot.views.academic.student.dialog;

import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.student.StudentView;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;

/**
 * Create dialog for {@link StudentDto}. The form itself lives in
 * {@link AbstractStudentFormDialog}; this class only creates the student.
 */
public class CreateStudentDialog extends AbstractStudentFormDialog {

    public CreateStudentDialog(StudentView parentView,
                               StudentFacadeServiceApi service,
                               ParentFacadeServiceApi parentService,
                               SchoolLevelServiceApi levelService,
                               SchoolClassServiceApi classService,
                               Runnable onSuccess) {
        super(I18n.t("student.dialog.create.title"), onSuccess, "student.dialog.create",
                parentView, service, parentService, levelService, classService);
        setOkButtonText(I18n.t("student.dialog.create.button"));

        buildForm();
        statusCombo.setValue(IEnumStudentStatus.Types.ACTIVE);
        enrollmentDatePicker.setValue(LocalDate.now());
    }

    @Override
    String photoButtonKey() {
        return "student.field.upload.image";
    }

    @Override
    String singleFileDropKey() {
        return "student.upload.drop.single";
    }

    @Override
    StudentDto target() {
        return new StudentDto();
    }

    @Override
    Long persist(StudentDto dto) {
        ResponseEntity<StudentDto> response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            append(I18n.t("student.dialog.create.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return response.getBody().getId();
    }
}
