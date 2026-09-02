package eu.isygoit.ui.edyra.pilot.views.academic.enrollment.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.EnrollmentService;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.enrollment.EnrollmentView;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteEnrollmentDialog extends PinBaseActionDialog {

    private final EnrollmentView parentView;
    private final EnrollmentService service;
    private final EnrollmentDto enrollment;

    public DeleteEnrollmentDialog(EnrollmentView parentView,
                                  EnrollmentService service,
                                  EnrollmentDto enrollment,
                                  Runnable onSuccess) {
        super(
                I18n.t("enrollment.dialog.delete.title"),
                buildMessage(enrollment),
                onSuccess,
                true
        );
        this.parentView = parentView;
        this.service = service;
        this.enrollment = enrollment;

        setOkButtonText(I18n.t("enrollment.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    private static String buildMessage(EnrollmentDto dto) {
        return I18n.t("enrollment.dialog.delete.confirmation", dto.getStudentName(), dto.getSchoolYear());
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("enrollment.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            service.deleteById(enrollment.getId());
            append(I18n.t("enrollment.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Erreur lors de la suppression de l'inscription", e);
            append(I18n.t("enrollment.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}