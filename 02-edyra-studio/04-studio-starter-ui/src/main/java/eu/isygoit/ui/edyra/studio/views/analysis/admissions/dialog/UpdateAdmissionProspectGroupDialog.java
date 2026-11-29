package eu.isygoit.ui.edyra.studio.views.analysis.admissions.dialog;

import eu.isygoit.api.AdmissionProspectGroupServiceApi;
import eu.isygoit.dto.data.AdmissionProspectGroupDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionLookups;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionProspectGroupView;

/**
 * Update dialog for {@link AdmissionProspectGroupDto}. The form itself lives in
 * {@link AbstractAdmissionProspectGroupFormDialog}; this class only updates the group.
 */
public class UpdateAdmissionProspectGroupDialog extends AbstractAdmissionProspectGroupFormDialog {

    private final AdmissionProspectGroupDto original;

    public UpdateAdmissionProspectGroupDialog(AdmissionProspectGroupView parentView,
                                              AdmissionProspectGroupServiceApi service,
                                              AdmissionLookups lookups, AdmissionProspectGroupDto original,
                                              Runnable onSuccess) {
        super(I18n.t("admission.group.dialog.update.title", original.getGroupName()), onSuccess,
                "admission.group.dialog.update", parentView, service, lookups);
        this.original = original;
        setOkButtonText(I18n.t("admission.group.dialog.update.button"));
        buildForm();
        fillFrom(original);
    }

    @Override
    AdmissionProspectGroupDto target() {
        return original;
    }

    @Override
    boolean persist(AdmissionProspectGroupDto dto) {
        var response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("admission.group.dialog.update.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
