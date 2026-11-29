package eu.isygoit.ui.edyra.studio.views.analysis.admissions.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.AdmissionProspectServiceApi;
import eu.isygoit.dto.data.AdmissionProspectMinDto;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionProspectView;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;

/**
 * Moves an open prospect forward to a later stage of the pipeline. Only the stages after the current one are
 * offered; the server checks the move again and writes the history row.
 */
public class ChangeProspectStageDialog extends AbstractEditionDialog {

    private final AdmissionProspectView parentView;
    private final AdmissionProspectServiceApi service;
    private final AdmissionProspectMinDto prospect;
    private final ComboBox<IEnumAdmissionStage.Types> stageCombo;
    private final TextField reasonField = new TextField(I18n.t("admission.prospect.dialog.stage.reason"));

    public ChangeProspectStageDialog(AdmissionProspectView parentView, AdmissionProspectServiceApi service,
                                     AdmissionProspectMinDto prospect, Runnable onSuccess) {
        this(parentView, service, prospect, onSuccess, null);
    }

    /**
     * @param initialStage stage to select when the dialog opens (e.g. the column a card was dropped on), or
     *                     {@code null} for the next stage; ignored when the pipeline does not allow it
     */
    public ChangeProspectStageDialog(AdmissionProspectView parentView, AdmissionProspectServiceApi service,
                                     AdmissionProspectMinDto prospect, Runnable onSuccess,
                                     IEnumAdmissionStage.Types initialStage) {
        super(I18n.t("admission.prospect.dialog.stage.title", prospect.getFullName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.prospect = prospect;
        setOkButtonText(I18n.t("admission.prospect.dialog.stage.button"));
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_S);

        stageCombo = new ComboBox<>(I18n.t("admission.prospect.dialog.stage.target"));
        stageCombo.setItems(IEnumAdmissionStage.nextStages(prospect.getCurrentStage()));
        stageCombo.setItemLabelGenerator(stage -> I18n.t("admission.stage." + stage.name()));
        stageCombo.setRequired(true);
        stageCombo.setRequiredIndicatorVisible(true);
        // The usual move is to the very next stage.
        if (initialStage != null && IEnumAdmissionStage.canTransition(prospect.getCurrentStage(), initialStage)) {
            stageCombo.setValue(initialStage);
        } else {
            IEnumAdmissionStage.nextStages(prospect.getCurrentStage()).stream().findFirst()
                    .ifPresent(stageCombo::setValue);
        }
        reasonField.setMaxLength(500);

        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(AdmissionFieldHelp.of(stageCombo, "admission.prospect.help.stage.target"), 2);
        form.add(AdmissionFieldHelp.of(reasonField, "admission.prospect.help.stage.reason"), 2);
        add(form);
    }

    @Override
    protected boolean onOk() {
        if (stageCombo.getValue() == null) {
            append(I18n.t("admission.prospect.error.stage.required"));
            return false;
        }
        parentView.showLoading(true);
        try {
            service.changeStage(prospect.getId(), stageCombo.getValue(),
                    reasonField.getValue() == null || reasonField.getValue().isBlank() ? null
                            : reasonField.getValue().trim());
            append(I18n.t("admission.prospect.dialog.stage.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("admission.prospect.dialog.stage.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}
