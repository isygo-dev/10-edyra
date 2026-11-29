package eu.isygoit.ui.edyra.studio.views.analysis.admissions.dialog;

import eu.isygoit.api.AdmissionProspectServiceApi;
import eu.isygoit.dto.data.AdmissionProspectDto;
import eu.isygoit.enums.IEnumAdmissionContactPreference;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionLookups;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionProspectView;

import java.time.LocalDate;

/**
 * Create dialog for {@link AdmissionProspectDto}. The form itself lives in
 * {@link AbstractAdmissionProspectFormDialog}; this class only registers the prospect (always in the first stage,
 * open: the server decides).
 */
public class CreateAdmissionProspectDialog extends AbstractAdmissionProspectFormDialog {

    public CreateAdmissionProspectDialog(AdmissionProspectView parentView,
                                         AdmissionProspectServiceApi service,
                                         AdmissionLookups lookups,
                                         Runnable onSuccess) {
        super(I18n.t("admission.prospect.dialog.create.title"), onSuccess, "admission.prospect.dialog.create",
                parentView, service, lookups, true);
        setOkButtonText(I18n.t("admission.prospect.dialog.create.button"));
        buildForm();
        inquiryDateField.setValue(LocalDate.now());
        contactPreferenceCombo.setValue(IEnumAdmissionContactPreference.Types.NONE);
    }

    @Override
    AdmissionProspectDto target() {
        return new AdmissionProspectDto();
    }

    @Override
    boolean persist(AdmissionProspectDto dto) {
        var response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("admission.prospect.dialog.create.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
