package eu.isygoit.ui.edyra.studio.views.analysis.admissions.dialog;

import eu.isygoit.api.AdmissionProspectGroupServiceApi;
import eu.isygoit.dto.data.AdmissionProspectGroupDto;
import eu.isygoit.enums.IEnumGroupStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionLookups;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionProspectGroupView;

import java.time.LocalDate;

/**
 * Create dialog for {@link AdmissionProspectGroupDto}. The form itself lives in
 * {@link AbstractAdmissionProspectGroupFormDialog}; this class only creates the group.
 */
public class CreateAdmissionProspectGroupDialog extends AbstractAdmissionProspectGroupFormDialog {

    public CreateAdmissionProspectGroupDialog(AdmissionProspectGroupView parentView,
                                              AdmissionProspectGroupServiceApi service,
                                              AdmissionLookups lookups, Runnable onSuccess) {
        super(I18n.t("admission.group.dialog.create.title"), onSuccess, "admission.group.dialog.create",
                parentView, service, lookups);
        setOkButtonText(I18n.t("admission.group.dialog.create.button"));
        buildForm();
        inquiryDateField.setValue(LocalDate.now());
        // a group is created new: it turns active with its first member
        statusCombo.setValue(IEnumGroupStatus.Types.NEW);
        statusCombo.setEnabled(false);
    }

    @Override
    AdmissionProspectGroupDto target() {
        return new AdmissionProspectGroupDto();
    }

    @Override
    boolean persist(AdmissionProspectGroupDto dto) {
        var response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("admission.group.dialog.create.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
