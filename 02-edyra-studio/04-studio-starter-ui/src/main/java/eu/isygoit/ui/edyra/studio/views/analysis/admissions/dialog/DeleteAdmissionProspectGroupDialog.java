package eu.isygoit.ui.edyra.studio.views.analysis.admissions.dialog;

import eu.isygoit.api.AdmissionProspectGroupServiceApi;
import eu.isygoit.dto.data.AdmissionProspectGroupMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionProspectGroupView;

public class DeleteAdmissionProspectGroupDialog extends DeleteActionDialog {

    public DeleteAdmissionProspectGroupDialog(AdmissionProspectGroupView parentView,
                                              AdmissionProspectGroupServiceApi service,
                                              AdmissionProspectGroupMinDto group, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("admission.group.dialog.delete.title"),
                        I18n.t("admission.group.dialog.delete.confirmation", group.getGroupName()),
                        I18n.t("admission.group.dialog.delete.button"),
                        I18n.t("admission.group.dialog.delete.invalid.code"),
                        I18n.t("admission.group.dialog.delete.success"),
                        detail -> I18n.t("admission.group.dialog.delete.error", detail)),
                () -> service.delete(group.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}
