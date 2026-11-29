package eu.isygoit.ui.edyra.studio.views.analysis.admissions.dialog;

import eu.isygoit.api.AdmissionProspectServiceApi;
import eu.isygoit.dto.data.AdmissionProspectMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionProspectView;

public class DeleteAdmissionProspectDialog extends DeleteActionDialog {

    public DeleteAdmissionProspectDialog(AdmissionProspectView parentView, AdmissionProspectServiceApi service,
                                         AdmissionProspectMinDto prospect, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("admission.prospect.dialog.delete.title"),
                        I18n.t("admission.prospect.dialog.delete.confirmation", prospect.getFullName()),
                        I18n.t("admission.prospect.dialog.delete.button"),
                        I18n.t("admission.prospect.dialog.delete.invalid.code"),
                        I18n.t("admission.prospect.dialog.delete.success"),
                        detail -> I18n.t("admission.prospect.dialog.delete.error", detail)),
                () -> service.delete(prospect.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}
