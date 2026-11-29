package eu.isygoit.ui.edyra.studio.views.academic.subject.dialog;

import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.dto.data.SubjectMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.academic.subject.SubjectView;

public class DeleteSubjectDialog extends DeleteActionDialog {

    public DeleteSubjectDialog(SubjectView parentView, SubjectServiceApi service, SubjectMinDto subject, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("subject.dialog.delete.title"),
                        I18n.t("subject.dialog.delete.confirmation", subject.getName()),
                        I18n.t("subject.dialog.delete.button"),
                        I18n.t("subject.dialog.delete.invalid.code"),
                        I18n.t("subject.dialog.delete.success"),
                        detail -> I18n.t("subject.dialog.delete.error", detail)),
                () -> service.delete(subject.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}
