package eu.isygoit.ui.edyra.studio.views.analysis.admissions.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import eu.isygoit.api.AdmissionProspectServiceApi;
import eu.isygoit.dto.data.AdmissionProspectMinDto;
import eu.isygoit.enums.IEnumProspectLostReason;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionProspectView;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;

/**
 * Closes an open prospect as lost. The reason is mandatory: it feeds the analysis of why families do not enroll.
 */
public class MarkProspectLostDialog extends AbstractEditionDialog {

    private final AdmissionProspectView parentView;
    private final AdmissionProspectServiceApi service;
    private final AdmissionProspectMinDto prospect;
    private final ComboBox<IEnumProspectLostReason.Types> reasonCombo;
    private final TextArea commentField = new TextArea(I18n.t("admission.prospect.dialog.lose.comment"));

    public MarkProspectLostDialog(AdmissionProspectView parentView, AdmissionProspectServiceApi service,
                                  AdmissionProspectMinDto prospect, Runnable onSuccess) {
        super(I18n.t("admission.prospect.dialog.lose.title", prospect.getFullName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.prospect = prospect;
        setOkButtonText(I18n.t("admission.prospect.dialog.lose.button"));
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_S);

        reasonCombo = new ComboBox<>(I18n.t("admission.prospect.dialog.lose.reason"));
        reasonCombo.setItems(IEnumProspectLostReason.Types.values());
        reasonCombo.setItemLabelGenerator(reason -> I18n.t("admission.lost.reason." + reason.name()));
        reasonCombo.setRequired(true);
        reasonCombo.setRequiredIndicatorVisible(true);
        commentField.setMaxLength(400);
        StudioDialogLayout.tall(commentField);

        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(AdmissionFieldHelp.of(reasonCombo, "admission.prospect.help.lose.reason"), 2);
        form.add(AdmissionFieldHelp.of(commentField, "admission.prospect.help.lose.comment"), 2);
        add(form);
    }

    @Override
    protected boolean onOk() {
        if (reasonCombo.getValue() == null) {
            append(I18n.t("admission.prospect.error.lost.reason.required"));
            return false;
        }
        parentView.showLoading(true);
        try {
            service.markAsLost(prospect.getId(), reasonCombo.getValue(),
                    commentField.getValue() == null || commentField.getValue().isBlank() ? null
                            : commentField.getValue().trim());
            append(I18n.t("admission.prospect.dialog.lose.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("admission.prospect.dialog.lose.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}
