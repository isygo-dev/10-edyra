package eu.isygoit.ui.edyra.studio.views.analysis.admissions.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.AdmissionProspectServiceApi;
import eu.isygoit.enums.IEnumProspectConsentType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;

import java.util.List;

/**
 * Records the grant or the withdrawal of a consent of a prospect. Withdrawing the data-processing consent erases
 * the contact details of the prospect.
 */
public class RecordProspectConsentDialog extends AbstractEditionDialog {

    private final AdmissionProspectServiceApi service;
    private final Long prospectId;
    private final ComboBox<IEnumProspectConsentType.Types> typeCombo;
    private final RadioButtonGroup<Boolean> decision =
            new RadioButtonGroup<>(I18n.t("admission.prospect.dialog.consent.decision"));
    private final TextField channelField = new TextField(I18n.t("admission.prospect.dialog.consent.channel"));

    public RecordProspectConsentDialog(AdmissionProspectServiceApi service, Long prospectId, String prospectName,
                                       Runnable onSuccess) {
        super(I18n.t("admission.prospect.dialog.consent.title", prospectName), onSuccess);
        this.service = service;
        this.prospectId = prospectId;
        setOkButtonText(I18n.t("admission.prospect.dialog.consent.button"));
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_S);

        typeCombo = new ComboBox<>(I18n.t("admission.prospect.dialog.consent.type"));
        typeCombo.setItems(IEnumProspectConsentType.Types.values());
        typeCombo.setItemLabelGenerator(type -> I18n.t("admission.consent.type." + type.name()));
        typeCombo.setRequired(true);
        typeCombo.setRequiredIndicatorVisible(true);
        typeCombo.setValue(IEnumProspectConsentType.Types.DATA_PROCESSING);
        decision.setItems(List.of(true, false));
        decision.setItemLabelGenerator(granted -> I18n.t(granted
                ? "admission.prospect.dialog.consent.granted" : "admission.prospect.dialog.consent.withdrawn"));
        decision.setValue(true);
        channelField.setMaxLength(30);

        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(AdmissionFieldHelp.of(typeCombo, "admission.prospect.help.consent.type"), 2);
        form.add(AdmissionFieldHelp.of(decision, "admission.prospect.help.consent.decision"), 2);
        form.add(AdmissionFieldHelp.of(channelField, "admission.prospect.help.consent.channel"), 2);
        add(form);
    }

    @Override
    protected boolean onOk() {
        if (typeCombo.getValue() == null || decision.getValue() == null) {
            append(I18n.t("admission.prospect.error.consent.required"));
            return false;
        }
        try {
            service.recordConsent(prospectId, typeCombo.getValue(), decision.getValue(),
                    channelField.getValue() == null || channelField.getValue().isBlank() ? null
                            : channelField.getValue().trim());
            append(I18n.t("admission.prospect.dialog.consent.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("admission.prospect.dialog.consent.error", e.getMessage()));
            return false;
        }
    }
}
