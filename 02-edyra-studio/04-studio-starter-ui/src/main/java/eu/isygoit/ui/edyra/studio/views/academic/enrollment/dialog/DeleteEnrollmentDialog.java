package eu.isygoit.ui.edyra.studio.views.academic.enrollment.dialog;

import eu.isygoit.api.EnrollmentServiceApi;
import eu.isygoit.dto.data.EnrollmentMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.academic.enrollment.EnrollmentView;

public class DeleteEnrollmentDialog extends DeleteActionDialog {

    public DeleteEnrollmentDialog(EnrollmentView parentView, EnrollmentServiceApi service, EnrollmentMinDto enrollment, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("enrollment.dialog.delete.title"),
                        I18n.t("enrollment.dialog.delete.confirmation", enrollment.getStudentName(), enrollment.getSchoolYear()),
                        I18n.t("enrollment.dialog.delete.button"),
                        I18n.t("enrollment.dialog.delete.invalid.code"),
                        I18n.t("enrollment.dialog.delete.success"),
                        detail -> I18n.t("enrollment.dialog.delete.error", detail)),
                () -> service.delete(enrollment.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}
