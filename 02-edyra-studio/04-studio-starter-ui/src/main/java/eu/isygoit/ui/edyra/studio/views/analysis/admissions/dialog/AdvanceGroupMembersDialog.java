package eu.isygoit.ui.edyra.studio.views.analysis.admissions.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.AdmissionProspectGroupServiceApi;
import eu.isygoit.dto.data.AdmissionGroupBulkStageResultDto;
import eu.isygoit.dto.data.AdmissionProspectGroupMinDto;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.notification.AppNotifications;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionProspectGroupView;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;

import java.util.Arrays;

/**
 * Moves every open member of a group to a later stage in one go (typically to "visit" after a visit day). Members
 * already at or beyond the stage are left; from the application stage on, members without gender or date of birth are
 * left and named in the result.
 */
public class AdvanceGroupMembersDialog extends AbstractEditionDialog {

    private final AdmissionProspectGroupView parentView;
    private final AdmissionProspectGroupServiceApi service;
    private final AdmissionProspectGroupMinDto group;
    private final ComboBox<IEnumAdmissionStage.Types> stageCombo;
    private final TextField reasonField = new TextField(I18n.t("admission.group.dialog.advance.reason"));

    public AdvanceGroupMembersDialog(AdmissionProspectGroupView parentView, AdmissionProspectGroupServiceApi service,
                                     AdmissionProspectGroupMinDto group, Runnable onSuccess) {
        super(I18n.t("admission.group.dialog.advance.title", group.getGroupName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.group = group;
        setOkButtonText(I18n.t("admission.group.dialog.advance.button"));
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_S);

        // every stage after the first one: nobody can be moved to the stage everyone starts in
        stageCombo = new ComboBox<>(I18n.t("admission.group.dialog.advance.target"));
        stageCombo.setItems(Arrays.stream(IEnumAdmissionStage.Types.values()).filter(stage -> stage != IEnumAdmissionStage.INITIAL)
                .toList());
        stageCombo.setItemLabelGenerator(stage -> I18n.t("admission.stage." + stage.name()));
        stageCombo.setRequired(true);
        stageCombo.setRequiredIndicatorVisible(true);
        stageCombo.setValue(IEnumAdmissionStage.Types.VISIT);
        reasonField.setMaxLength(400);

        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(StudioDialogLayout.help(I18n.t("admission.group.dialog.advance.help")));
        form.add(AdmissionFieldHelp.of(stageCombo, "admission.group.help.advance.target"), 2);
        form.add(AdmissionFieldHelp.of(reasonField, "admission.group.help.advance.reason"), 2);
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
            AdmissionGroupBulkStageResultDto result = service.advanceMembers(group.getId(), stageCombo.getValue(),
                    reasonField.getValue() == null || reasonField.getValue().isBlank() ? null
                            : reasonField.getValue().trim());
            String summary = I18n.t("admission.group.dialog.advance.result", result.getMoved(),
                    result.getAlreadyBeyond(), result.getMissingIdentity().size());
            if (result.getMissingIdentity().isEmpty()) {
                AppNotifications.success(summary);
            } else {
                AppNotifications.warning(summary + "\n" + I18n.t("admission.group.dialog.advance.missing",
                        String.join(", ", result.getMissingIdentity())));
            }
            return true;
        } catch (Exception e) {
            append(I18n.t("admission.group.dialog.advance.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}
