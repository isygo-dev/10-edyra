package eu.isygoit.ui.edyra.studio.views.analysis.admissions.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.AdmissionProspectServiceApi;
import eu.isygoit.dto.data.AdmissionProspectMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.PinConfirmActionDialog;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionProspectView;

/**
 * Confirms the conversion of a prospect whose application is filed: the server creates the student and its enrollment
 * (status application) with the data the prospect holds - or reuses the student and the enrollment that already
 * exist for the child - and closes the prospect; the rest of the admission (review, offer, seat, deposit,
 * confirmation) continues on the enrollment. Nothing is asked here (no data to edit), so this is a basic confirmation
 * dialog without PIN; the server explains what is missing when it refuses (gender or date of birth not filled, no
 * school year).
 */
public class ConvertProspectDialog extends PinConfirmActionDialog {

    public ConvertProspectDialog(AdmissionProspectView parentView, AdmissionProspectServiceApi service,
                                 AdmissionProspectMinDto prospect, Runnable onSuccess) {
        super(new PinConfirmActionDialog.Texts(
                        I18n.t("admission.prospect.dialog.convert.title", prospect.getFullName()),
                        I18n.t("admission.prospect.dialog.convert.confirmation", prospect.getFullName()),
                        I18n.t("admission.prospect.dialog.convert.button"),
                        I18n.t("admission.prospect.dialog.convert.invalid.code"),
                        I18n.t("admission.prospect.dialog.convert.success"),
                        detail -> I18n.t("admission.prospect.dialog.convert.error", detail)),
                () -> service.convertToStudent(prospect.getId()),
                onSuccess,
                parentView::showLoading,
                null,
                false,
                ButtonVariant.LUMO_SUCCESS);
    }
}
