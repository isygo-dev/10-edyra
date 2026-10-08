package eu.isygoit.ui.edyra.pilot.views.academic.enrollment.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.EnrollmentServiceApi;
import eu.isygoit.dto.data.EnrollmentMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.enrollment.EnrollmentView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteEnrollmentDialog extends PilotPinActionDialog {

    private final EnrollmentView parentView;
    private final EnrollmentServiceApi service;
    private final EnrollmentMinDto enrollment;

    public DeleteEnrollmentDialog(EnrollmentView parentView,
                                  EnrollmentServiceApi service,
                                  EnrollmentMinDto enrollment,
                                  Runnable onSuccess) {
        super(
                I18n.t("enrollment.dialog.delete.title"),
                I18n.t("enrollment.dialog.delete.confirmation",
                        enrollment.getStudentName(), enrollment.getSchoolYear()),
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

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("enrollment.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            // IMappedCrudApi.delete(Long) → ResponseEntity<?>
            var response = service.delete(enrollment.getId());
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("enrollment.dialog.delete.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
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