package eu.isygoit.ui.edyra.studio.views.analysis.admissions.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import eu.isygoit.api.AdmissionProspectGroupServiceApi;
import eu.isygoit.dto.data.AdmissionProspectGroupMinDto;
import eu.isygoit.enums.IEnumGroupStatus;
import eu.isygoit.enums.IEnumProspectLostReason;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionProspectGroupView;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;

import java.util.List;

/**
 * Closes a group as cancelled (the school cancelled the visit) or lost (the group chose elsewhere). Its open
 * members are closed as lost with it: the dialog says how many, "cancelled" gives them the reason "program
 * cancelled" and "lost" needs a reason. A closed group is read-only and cannot be reopened.
 */
public class CloseAdmissionProspectGroupDialog extends AbstractEditionDialog {

    private final AdmissionProspectGroupView parentView;
    private final AdmissionProspectGroupServiceApi service;
    private final AdmissionProspectGroupMinDto group;
    private final ComboBox<IEnumGroupStatus.Types> statusCombo;
    private final ComboBox<IEnumProspectLostReason.Types> reasonCombo;
    private final TextArea commentField = new TextArea(I18n.t("admission.group.dialog.close.comment"));

    public CloseAdmissionProspectGroupDialog(AdmissionProspectGroupView parentView,
                                             AdmissionProspectGroupServiceApi service,
                                             AdmissionProspectGroupMinDto group, Runnable onSuccess) {
        super(I18n.t("admission.group.dialog.close.title", group.getGroupName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.group = group;
        setOkButtonText(I18n.t("admission.group.dialog.close.button"));
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_S);

        statusCombo = new ComboBox<>(I18n.t("admission.group.dialog.close.status"));
        statusCombo.setItems(List.of(IEnumGroupStatus.Types.CANCELLED, IEnumGroupStatus.Types.LOST));
        statusCombo.setItemLabelGenerator(status -> I18n.t("admission.group.status." + status.name()));
        statusCombo.setRequired(true);
        statusCombo.setRequiredIndicatorVisible(true);
        reasonCombo = new ComboBox<>(I18n.t("admission.group.dialog.close.reason"));
        reasonCombo.setItems(IEnumProspectLostReason.Types.values());
        reasonCombo.setItemLabelGenerator(reason -> I18n.t("admission.lost.reason." + reason.name()));
        reasonCombo.setEnabled(false);
        statusCombo.addValueChangeListener(event -> onStatusChanged(event.getValue()));
        statusCombo.setValue(IEnumGroupStatus.Types.CANCELLED);
        commentField.setMaxLength(400);
        StudioDialogLayout.tall(commentField);

        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(StudioDialogLayout.help(I18n.t("admission.group.dialog.close.help",
                group.getOpenMemberCount() == null ? 0 : group.getOpenMemberCount())));
        form.add(AdmissionFieldHelp.of(statusCombo, "admission.group.help.close.status"), 2);
        form.add(AdmissionFieldHelp.of(reasonCombo, "admission.group.help.close.reason"), 2);
        form.add(AdmissionFieldHelp.of(commentField, "admission.group.help.close.comment"), 2);
        add(form);
    }

    private void onStatusChanged(IEnumGroupStatus.Types status) {
        boolean lost = status == IEnumGroupStatus.Types.LOST;
        reasonCombo.setEnabled(lost);
        reasonCombo.setRequired(lost);
        reasonCombo.setRequiredIndicatorVisible(lost);
        reasonCombo.setValue(lost ? null : IEnumProspectLostReason.Types.PROGRAM_CANCELLED);
    }

    @Override
    protected boolean onOk() {
        if (statusCombo.getValue() == null) {
            append(I18n.t("admission.group.error.close.status.required"));
            return false;
        }
        if (statusCombo.getValue() == IEnumGroupStatus.Types.LOST && reasonCombo.getValue() == null) {
            append(I18n.t("admission.prospect.error.lost.reason.required"));
            return false;
        }
        parentView.showLoading(true);
        try {
            service.close(group.getId(), statusCombo.getValue(), reasonCombo.getValue(),
                    commentField.getValue() == null || commentField.getValue().isBlank() ? null
                            : commentField.getValue().trim());
            append(I18n.t("admission.group.dialog.close.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("admission.group.dialog.close.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}
