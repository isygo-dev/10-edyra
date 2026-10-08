package eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.MessageServiceApi;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.enums.IEnumMessagePriority;
import eu.isygoit.enums.IEnumMessageStatus;
import eu.isygoit.enums.IEnumMessageType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.communication.messages.MessageView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UpdateMessageDialog extends PilotActionDialog {

    private final MessageView parentView;
    private final MessageServiceApi service;
    private final MessageDto original;
    private final Runnable onSuccess;

    private TextField titleField;
    private TextArea contentField;
    private TextField senderField;
    private DateTimePicker sendDatePicker;
    private DateTimePicker expiryDatePicker;
    private ComboBox<IEnumMessagePriority.Types> priorityCombo;
    private ComboBox<IEnumMessageType.Types> typeCombo;
    private ComboBox<IEnumMessageStatus.Types> statusCombo;
    private MultiSelectComboBox<String> profilesCombo;
    private MultiSelectComboBox<String> levelsCombo;
    private MultiSelectComboBox<String> classesCombo;
    private TextArea attachmentsField;

    public UpdateMessageDialog(MessageView parentView,
                               MessageServiceApi service,
                               MessageDto original,
                               Runnable onSuccess) {
        super(I18n.t("message.dialog.update.title", original.getTitle()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;
        setOkButtonText(I18n.t("message.dialog.update.button"));
        setWidth("750px");
        buildForm();
        prefillData();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        titleField = new TextField(I18n.t("message.field.title"));
        titleField.setRequired(true);

        contentField = new TextArea(I18n.t("message.field.content"));
        contentField.setRequired(true);
        contentField.setHeight("120px");

        senderField = new TextField(I18n.t("message.field.sender"));
        senderField.setRequired(true);

        sendDatePicker = new DateTimePicker(I18n.t("message.field.sendDate"));
        sendDatePicker.setRequiredIndicatorVisible(true);

        expiryDatePicker = new DateTimePicker(I18n.t("message.field.expiryDate"));

        priorityCombo = new ComboBox<>(I18n.t("message.field.priority"));
        priorityCombo.setItems(IEnumMessagePriority.Types.values());
        priorityCombo.setRequired(true);

        typeCombo = new ComboBox<>(I18n.t("message.field.type"));
        typeCombo.setItems(IEnumMessageType.Types.values());
        typeCombo.setRequired(true);

        statusCombo = new ComboBox<>(I18n.t("message.field.status"));
        statusCombo.setItems(IEnumMessageStatus.Types.values());
        statusCombo.setRequired(true);

        profilesCombo = new MultiSelectComboBox<>(I18n.t("message.field.targetProfiles"));
        profilesCombo.setItems(service.getAvailableProfiles());
        profilesCombo.setPlaceholder(I18n.t("message.field.targetProfiles.placeholder"));
        profilesCombo.setWidthFull();

        levelsCombo = new MultiSelectComboBox<>(I18n.t("message.field.targetLevels"));
        levelsCombo.setItems(service.getAvailableLevels());
        levelsCombo.setPlaceholder(I18n.t("message.field.targetLevels.placeholder"));
        levelsCombo.setWidthFull();

        classesCombo = new MultiSelectComboBox<>(I18n.t("message.field.targetClasses"));
        classesCombo.setItems(service.getAvailableClasses());
        classesCombo.setPlaceholder(I18n.t("message.field.targetClasses.placeholder"));
        classesCombo.setWidthFull();

        attachmentsField = new TextArea(I18n.t("calendar.field.documents"));
        attachmentsField.setPlaceholder(I18n.t("calendar.field.documents.placeholder"));
        attachmentsField.setWidthFull();

        form.add(titleField, contentField, senderField, sendDatePicker, expiryDatePicker,
                priorityCombo, typeCombo, statusCombo, profilesCombo, levelsCombo, classesCombo,
                attachmentsField);

        add(form);
    }

    /* Null-safe conversion of a MultiSelectComboBox value (Set) to List */
    private static List<String> toList(Set<String> values) {
        return values == null ? new ArrayList<>() : new ArrayList<>(values);
    }

    private static Set<String> toSet(List<String> values) {
        return values == null ? new HashSet<>() : new HashSet<>(values);
    }

    private static List<String> parseList(String value) {
        if (value == null || value.isBlank()) {
            return new ArrayList<>();
        }
        return java.util.Arrays.stream(value.split("[,\\r\\n]"))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .toList();
    }

    private void prefillData() {
        titleField.setValue(original.getTitle() != null ? original.getTitle() : "");
        contentField.setValue(original.getContent() != null ? original.getContent() : "");
        senderField.setValue(original.getSender() != null ? original.getSender() : "");
        sendDatePicker.setValue(original.getSendDate());
        expiryDatePicker.setValue(original.getExpiryDate());
        priorityCombo.setValue(original.getPriority());
        typeCombo.setValue(original.getType());
        statusCombo.setValue(original.getStatus());
        profilesCombo.setValue(toSet(original.getTargetProfiles()));
        levelsCombo.setValue(toSet(original.getTargetLevels()));
        classesCombo.setValue(toSet(original.getTargetClasses()));
        attachmentsField.setValue(original.getAttachments() == null
                ? "" : String.join(", ", original.getAttachments()));
    }

    @Override
    protected boolean onOk() {
        if (titleField.getValue() == null || titleField.getValue().isBlank()) {
            append(I18n.t("message.error.title.required"));
            return false;
        }
        if (contentField.getValue() == null || contentField.getValue().isBlank()) {
            append(I18n.t("message.error.content.required"));
            return false;
        }
        if (senderField.getValue() == null || senderField.getValue().isBlank()) {
            append(I18n.t("message.error.sender.required"));
            return false;
        }
        if (sendDatePicker.getValue() == null) {
            append(I18n.t("message.error.sendDate.required"));
            return false;
        }
        if (priorityCombo.getValue() == null) {
            append(I18n.t("message.error.priority.required"));
            return false;
        }
        if (typeCombo.getValue() == null) {
            append(I18n.t("message.error.type.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setTitle(titleField.getValue().trim());
            original.setContent(contentField.getValue());
            original.setSender(senderField.getValue().trim());
            original.setSendDate(sendDatePicker.getValue());
            original.setExpiryDate(expiryDatePicker.getValue());
            original.setPriority(priorityCombo.getValue());
            original.setType(typeCombo.getValue());
            original.setStatus(statusCombo.getValue());
            original.setTargetProfiles(toList(profilesCombo.getValue()));
            original.setTargetLevels(toList(levelsCombo.getValue()));
            original.setTargetClasses(toList(classesCombo.getValue()));
            original.setAttachments(parseList(attachmentsField.getValue()));

            service.create(original);
            append(I18n.t("message.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("message.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}