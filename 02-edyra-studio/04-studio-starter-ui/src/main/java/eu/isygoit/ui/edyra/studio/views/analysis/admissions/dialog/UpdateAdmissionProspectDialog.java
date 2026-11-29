package eu.isygoit.ui.edyra.studio.views.analysis.admissions.dialog;

import eu.isygoit.api.AdmissionProspectServiceApi;
import eu.isygoit.dto.data.AdmissionProspectDto;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionLookups;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionProspectView;

/**
 * Update dialog for {@link AdmissionProspectDto}. The form itself lives in
 * {@link AbstractAdmissionProspectFormDialog}; this class only updates the prospect (the stage and the status
 * are moved by the workflow dialogs, never from here).
 */
public class UpdateAdmissionProspectDialog extends AbstractAdmissionProspectFormDialog {

    private final AdmissionProspectDto original;

    public UpdateAdmissionProspectDialog(AdmissionProspectView parentView,
                                         AdmissionProspectServiceApi service,
                                         AdmissionLookups lookups,
                                         AdmissionProspectDto original,
                                         Runnable onSuccess) {
        super(I18n.t("admission.prospect.dialog.update.title", original.getFullName()), onSuccess,
                "admission.prospect.dialog.update", parentView, service, lookups, false);
        this.original = original;
        setOkButtonText(I18n.t("admission.prospect.dialog.update.button"));
        buildForm();
        if (IEnumAdmissionStage.requiresIdentity(original.getCurrentStage())) {
            requireIdentity();
        }
        fillFrom(original);
    }

    @Override
    AdmissionProspectDto target() {
        return original;
    }

    @Override
    boolean persist(AdmissionProspectDto dto) {
        var response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("admission.prospect.dialog.update.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
