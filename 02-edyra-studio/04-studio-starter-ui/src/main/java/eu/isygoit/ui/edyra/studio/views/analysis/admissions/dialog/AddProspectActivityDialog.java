package eu.isygoit.ui.edyra.studio.views.analysis.admissions.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.AdmissionProspectActivityServiceApi;
import eu.isygoit.dto.data.AdmissionProspectActivityDto;
import eu.isygoit.enums.IEnumProspectActivityType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;

import java.time.LocalDateTime;

/**
 * Logs an interaction (call, e-mail, meeting, campus visit...) on a prospect or on a group.
 */
public class AddProspectActivityDialog extends AbstractEditionDialog {

    private final AdmissionProspectActivityServiceApi service;
    private final Long prospectId;
    private final Long groupId;
    private final ComboBox<IEnumProspectActivityType.Types> typeCombo;
    private final TextField subjectField = new TextField(I18n.t("admission.prospect.dialog.activity.subject"));
    private final TextArea contentField = new TextArea(I18n.t("admission.prospect.dialog.activity.content"));
    private final DateTimePicker occurredAtField =
            new DateTimePicker(I18n.t("admission.prospect.dialog.activity.occurred.at"));

    /**
     * @param prospectId the prospect the activity is about, or {@code null} for a group
     * @param groupId    the group the activity is about, or {@code null} for a prospect (exactly one is given)
     * @param ownerName  name of the prospect or of the group, shown in the title
     */
    public AddProspectActivityDialog(AdmissionProspectActivityServiceApi service, Long prospectId, Long groupId,
                                     String ownerName, Runnable onSuccess) {
        super(I18n.t("admission.prospect.dialog.activity.title", ownerName), onSuccess);
        this.service = service;
        this.prospectId = prospectId;
        this.groupId = groupId;
        setOkButtonText(I18n.t("admission.prospect.dialog.activity.button"));
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_S);

        typeCombo = new ComboBox<>(I18n.t("admission.prospect.dialog.activity.type"));
        typeCombo.setItems(IEnumProspectActivityType.Types.values());
        typeCombo.setItemLabelGenerator(type -> I18n.t("admission.activity.type." + type.name()));
        typeCombo.setRequired(true);
        typeCombo.setRequiredIndicatorVisible(true);
        typeCombo.setValue(IEnumProspectActivityType.Types.NOTE);
        subjectField.setMaxLength(200);
        contentField.setMaxLength(4000);
        StudioDialogLayout.tall(contentField);
        occurredAtField.setValue(LocalDateTime.now());
        occurredAtField.setMax(LocalDateTime.now().plusMinutes(1));

        FormLayout form = StudioDialogLayout.responsiveForm();
        form.add(AdmissionFieldHelp.of(typeCombo, "admission.prospect.help.activity.type"), AdmissionFieldHelp.of(occurredAtField, "admission.prospect.help.activity.occurred.at"));
        form.add(AdmissionFieldHelp.of(subjectField, "admission.prospect.help.activity.subject"), 2);
        form.add(AdmissionFieldHelp.of(contentField, "admission.prospect.help.activity.content"), 2);
        add(form);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    @Override
    protected boolean onOk() {
        if (typeCombo.getValue() == null) {
            append(I18n.t("admission.prospect.error.activity.type.required"));
            return false;
        }
        try {
            AdmissionProspectActivityDto dto = new AdmissionProspectActivityDto();
            dto.setProspectId(prospectId);
            dto.setGroupId(groupId);
            dto.setActivityType(typeCombo.getValue());
            dto.setSubject(blankToNull(subjectField.getValue()));
            dto.setContent(blankToNull(contentField.getValue()));
            dto.setOccurredAt(occurredAtField.getValue() == null ? LocalDateTime.now() : occurredAtField.getValue());
            var response = service.create(dto);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("admission.prospect.dialog.activity.error", "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t("admission.prospect.dialog.activity.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("admission.prospect.dialog.activity.error", e.getMessage()));
            return false;
        }
    }
}
