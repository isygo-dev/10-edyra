package eu.isygoit.ui.edyra.studio.views.analysis.admissions.dialog;

import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.data.value.ValueChangeMode;
import eu.isygoit.api.AdmissionProspectGroupServiceApi;
import eu.isygoit.dto.data.AdmissionGroupBulkResultDto;
import eu.isygoit.dto.data.AdmissionGroupLineErrorDto;
import eu.isygoit.dto.data.AdmissionProspectGroupMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.notification.AppNotifications;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionProspectGroupView;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.util.AdmissionGroupMemberLines;

import java.util.ArrayList;
import java.util.List;

/**
 * Registers several prospects in a group at once: one person per line, {@code last name; first name; e-mail; phone}
 * (the last two optional), 200 lines at most. A live count tells how many lines are usable. The cohort, source,
 * campaign, inquiry date and owner come from the group; a person already registered for the cohort is skipped, an
 * unusable line is reported and the others are created. The consent is not collected here: it stays individual.
 */
public class AddGroupMembersDialog extends AbstractEditionDialog {

    private static final int SHOWN_ERRORS = 5;

    private final AdmissionProspectGroupView parentView;
    private final AdmissionProspectGroupServiceApi service;
    private final AdmissionProspectGroupMinDto group;
    private final TextArea linesField = new TextArea(I18n.t("admission.group.dialog.members.lines"));
    private final Span preview = new Span();

    public AddGroupMembersDialog(AdmissionProspectGroupView parentView, AdmissionProspectGroupServiceApi service,
                                 AdmissionProspectGroupMinDto group, Runnable onSuccess) {
        super(I18n.t("admission.group.dialog.members.title", group.getGroupName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.group = group;
        setOkButtonText(I18n.t("admission.group.dialog.members.button"));
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_M);

        linesField.setPlaceholder(I18n.t("admission.group.dialog.members.placeholder"));
        linesField.setHelperText(I18n.t("admission.group.dialog.members.help", AdmissionGroupMemberLines.MAX_LINES));
        linesField.setValueChangeMode(ValueChangeMode.LAZY);
        linesField.setRequired(true);
        linesField.setRequiredIndicatorVisible(true);
        StudioDialogLayout.tall(linesField);
        linesField.addValueChangeListener(event -> updatePreview());
        updatePreview();

        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(linesField, 2);
        form.add(preview, 2);
        add(form);
    }

    private void updatePreview() {
        AdmissionGroupMemberLines.Parsed parsed = AdmissionGroupMemberLines.parse(linesField.getValue());
        preview.setText(I18n.t("admission.group.dialog.members.preview", parsed.lines().size(),
                parsed.errors().size()));
    }

    @Override
    protected boolean onOk() {
        AdmissionGroupMemberLines.Parsed parsed = AdmissionGroupMemberLines.parse(linesField.getValue());
        if (parsed.lines().isEmpty()) {
            append(I18n.t("admission.group.error.members.empty"));
            return false;
        }
        parentView.showLoading(true);
        try {
            AdmissionGroupBulkResultDto result = service.addMembers(group.getId(), parsed.lines());
            List<AdmissionGroupLineErrorDto> errors = new ArrayList<>(parsed.errors());
            if (result.getErrors() != null) {
                errors.addAll(result.getErrors());
            }
            String summary = I18n.t("admission.group.dialog.members.result", result.getCreated(),
                    result.getDuplicates(), errors.size());
            if (errors.isEmpty()) {
                AppNotifications.success(summary);
            } else {
                StringBuilder detail = new StringBuilder(summary);
                errors.stream().limit(SHOWN_ERRORS).forEach(error -> detail.append("\n")
                        .append(I18n.t("admission.group.dialog.members.error.line", error.getLine(),
                                I18n.t("admission.group.bulk.error." + error.getCause()))));
                if (errors.size() > SHOWN_ERRORS) {
                    detail.append("\n").append(I18n.t("admission.group.dialog.members.error.more",
                            errors.size() - SHOWN_ERRORS));
                }
                AppNotifications.warning(detail.toString());
            }
            return true;
        } catch (Exception e) {
            append(I18n.t("admission.group.dialog.members.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}
