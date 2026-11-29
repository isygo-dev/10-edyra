package eu.isygoit.ui.edyra.studio.views.academic.student.dialog;

import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.academic.student.StudentView;
import org.springframework.http.ResponseEntity;


/**
 * Create dialog for {@link StudentDto}. The form itself lives in
 * {@link AbstractStudentFormDialog}; this class only creates the student.
 */
public class CreateStudentDialog extends AbstractStudentFormDialog {

    private final com.vaadin.flow.component.checkbox.Checkbox enrollAfter =
            new com.vaadin.flow.component.checkbox.Checkbox(I18n.t("student.dialog.create.enrollAfter"));
    private String createdCode;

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
        // A student record starts before the admission; the status then follows the enrollments and the workflow.
        statusCombo.setItems(IEnumStudentStatus.INITIAL);
        statusCombo.setValue(IEnumStudentStatus.Types.PROSPECT);

        // Shortcut for the usual next step: once saved, open the enrollment form with this student preselected.
        enrollAfter.setValue(false);
        add(enrollAfter);
        addOpenedChangeListener(event -> {
            if (!event.isOpened() && createdCode != null && enrollAfter.getValue()) {
                String code = createdCode;
                createdCode = null;
                com.vaadin.flow.component.UI.getCurrent().navigate("edyra-studio/enrollments",
                        com.vaadin.flow.router.QueryParameters.simple(java.util.Map.of("student", code)));
            }
        });
    }

    /**
     * Nothing is assigned yet: the admission number appears in the confirmation once the student is saved, the
     * registration number and the enrollment date come with the first enrollment.
     */
    @Override
    boolean showAssignedNumbers() {
        return false;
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
        ResponseEntity<StudentDto> response;
        try {
            response = service.create(dto);
        } catch (Exception e) {
            append(I18n.t("student.dialog.create.error", "—"));
            return null;
        }

        if (response == null
                || !response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            String reason = response == null
                    ? "no response"
                    : "HTTP " + response.getStatusCode();
            append(I18n.t("student.dialog.create.error", reason));
            return null;
        }
        String admissionNumber = response.getBody().getAdmissionNumber();
        if (admissionNumber != null) {
            append(I18n.t("student.dialog.create.admission", admissionNumber));
        }
        createdCode = response.getBody().getCode();
        return response.getBody().getId();
    }
}