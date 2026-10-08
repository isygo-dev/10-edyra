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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class CreateMessageDialog extends PilotActionDialog {

    private final MessageView parentView;
    private final MessageServiceApi service;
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

    public CreateMessageDialog(MessageView parentView,
                               MessageServiceApi service,
                               Runnable onSuccess) {
        super(I18n.t("message.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;
        setOkButtonText(I18n.t("message.dialog.create.button"));
        setWidth("750px");
        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        titleField = new TextField(I18n.t("message.field.title"));
        titleField.setRequired(true);
        titleField.setPlaceholder(I18n.t("message.field.title.placeholder"));

        contentField = new TextArea(I18n.t("message.field.content"));
        contentField.setRequired(true);
        contentField.setPlaceholder(I18n.t("message.field.content.placeholder"));
        contentField.setHeight("120px");

        senderField = new TextField(I18n.t("message.field.sender"));
        senderField.setRequired(true);
        senderField.setPlaceholder(I18n.t("message.field.sender.placeholder"));

        sendDatePicker = new DateTimePicker(I18n.t("message.field.sendDate"));
        sendDatePicker.setRequiredIndicatorVisible(true);
        sendDatePicker.setValue(LocalDateTime.now());

        expiryDatePicker = new DateTimePicker(I18n.t("message.field.expiryDate"));
        expiryDatePicker.setValue(LocalDateTime.now().plusDays(7));

        priorityCombo = new ComboBox<>(I18n.t("message.field.priority"));
        priorityCombo.setItems(IEnumMessagePriority.Types.values());
        priorityCombo.setValue(IEnumMessagePriority.Types.MEDIUM);
        priorityCombo.setRequired(true);

        typeCombo = new ComboBox<>(I18n.t("message.field.type"));
        typeCombo.setItems(IEnumMessageType.Types.values());
        typeCombo.setValue(IEnumMessageType.Types.INFO);
        typeCombo.setRequired(true);

        statusCombo = new ComboBox<>(I18n.t("message.field.status"));
        statusCombo.setItems(IEnumMessageStatus.Types.values());
        statusCombo.setValue(IEnumMessageStatus.Types.DRAFT);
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

    private static List<String> parseList(String value) {
        if (value == null || value.isBlank()) {
            return new ArrayList<>();
        }
        return java.util.Arrays.stream(value.split("[,\\r\\n]"))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .toList();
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
            MessageDto newMessage = MessageDto.builder()
                    .title(titleField.getValue().trim())
                    .content(contentField.getValue())
                    .sender(senderField.getValue().trim())
                    .sendDate(sendDatePicker.getValue())
                    .expiryDate(expiryDatePicker.getValue())
                    .priority(priorityCombo.getValue())
                    .type(typeCombo.getValue())
                    .status(statusCombo.getValue())
                    .targetProfiles(toList(profilesCombo.getValue()))
                    .targetLevels(toList(levelsCombo.getValue()))
                    .targetClasses(toList(classesCombo.getValue()))
                    .attachments(parseList(attachmentsField.getValue()))
                    .totalRecipients(0)
                    .readCount(0)
                    .receipts(new ArrayList<>())
                    .attachments(new ArrayList<>())
                    .build();

            service.create(newMessage);
            append(I18n.t("message.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("message.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}