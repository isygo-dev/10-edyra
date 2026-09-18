package eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.edyra.mock.mock.MessageMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.communication.messages.MessageView;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class CreateMessageDialog extends BaseActionDialog {

    private final MessageView parentView;
    private final MessageMockService service;
    private final Runnable onSuccess;

    private TextField titleField;
    private TextArea contentField;
    private TextField senderField;
    private DateTimePicker sendDatePicker;
    private DateTimePicker expiryDatePicker;
    private ComboBox<String> priorityCombo;
    private ComboBox<String> typeCombo;
    private ComboBox<String> statusCombo;
    private MultiSelectComboBox<String> profilesCombo;
    private MultiSelectComboBox<String> levelsCombo;
    private MultiSelectComboBox<String> classesCombo;

    public CreateMessageDialog(MessageView parentView, MessageMockService service, Runnable onSuccess) {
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
        priorityCombo.setItems(service.getAvailablePriorities());
        priorityCombo.setValue("MEDIUM");
        priorityCombo.setRequired(true);

        typeCombo = new ComboBox<>(I18n.t("message.field.type"));
        typeCombo.setItems(service.getAvailableTypes());
        typeCombo.setValue("INFO");
        typeCombo.setRequired(true);

        statusCombo = new ComboBox<>(I18n.t("message.field.status"));
        statusCombo.setItems(service.getAvailableStatuses());
        statusCombo.setValue("DRAFT");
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

        form.add(titleField, contentField, senderField, sendDatePicker, expiryDatePicker,
                priorityCombo, typeCombo, statusCombo, profilesCombo, levelsCombo, classesCombo);

        add(form);
    }

    @Override
    protected boolean onOk() {
        if (titleField.getValue().isBlank()) {
            append(I18n.t("message.error.title.required"));
            return false;
        }
        if (contentField.getValue().isBlank()) {
            append(I18n.t("message.error.content.required"));
            return false;
        }
        if (senderField.getValue().isBlank()) {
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
                    .targetProfiles(new ArrayList<>(profilesCombo.getValue()))
                    .targetLevels(new ArrayList<>(levelsCombo.getValue()))
                    .targetClasses(new ArrayList<>(classesCombo.getValue()))
                    .totalRecipients(0) // will be computed in real system
                    .readCount(0)
                    .attachments(new ArrayList<>())
                    .build();

            service.save(newMessage);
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