package eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.MessageServiceApi;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.enums.IEnumMessagePriority;
import eu.isygoit.enums.IEnumMessageStatus;
import eu.isygoit.enums.IEnumMessageType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;
import eu.isygoit.ui.edyra.pilot.views.communication.messages.MessageView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Shared form of the message create/update dialogs: every editable
 * {@link MessageDto} field is declared here once. {@code id} and audit fields
 * are never shown; {@code totalRecipients}, {@code readCount}, {@code readRate}
 * and {@code receipts} are server-managed (details dialog only). Subclasses
 * only decide how the DTO is persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
abstract class AbstractMessageFormDialog extends PilotActionDialog {

    final MessageView parentView;
    final MessageServiceApi service;
    private final String messagePrefix;

    TextField titleField;
    TextArea contentField;
    TextField senderField;
    DateTimePicker sendDatePicker;
    DateTimePicker expiryDatePicker;
    ComboBox<IEnumMessagePriority.Types> priorityCombo;
    ComboBox<IEnumMessageType.Types> typeCombo;
    ComboBox<IEnumMessageStatus.Types> statusCombo;
    MultiSelectComboBox<String> profilesCombo;
    MultiSelectComboBox<String> levelsCombo;
    MultiSelectComboBox<String> classesCombo;
    TextArea attachmentsField;

    AbstractMessageFormDialog(String title,
                              Runnable onSuccess,
                              String messagePrefix,
                              MessageView parentView,
                              MessageServiceApi service) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.service = service;
    }

    /** The DTO that receives the form values on save. */
    abstract MessageDto target();

    /** Persists the DTO; returns false after appending an error message. */
    abstract boolean persist(MessageDto dto);

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(buildContentSection(), buildDeliverySection(), buildTargetingSection());
        add(root);
    }

    private VerticalLayout buildContentSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("message.dialog.details.section.general"), VaadinIcon.ENVELOPE);
        FormLayout form = PilotDialogLayout.responsiveForm();

        titleField = new TextField(I18n.t("message.field.title"));
        titleField.setRequired(true);
        titleField.setRequiredIndicatorVisible(true);
        titleField.setPlaceholder(I18n.t("message.field.title.placeholder"));
        titleField.setWidthFull();

        senderField = new TextField(I18n.t("message.field.sender"));
        senderField.setRequired(true);
        senderField.setRequiredIndicatorVisible(true);
        senderField.setPlaceholder(I18n.t("message.field.sender.placeholder"));
        senderField.setWidthFull();

        contentField = PilotDialogLayout.tall(new TextArea(I18n.t("message.field.content")));
        contentField.setRequired(true);
        contentField.setRequiredIndicatorVisible(true);
        contentField.setPlaceholder(I18n.t("message.field.content.placeholder"));

        form.add(titleField, senderField, contentField);
        form.setColspan(contentField, 2);
        section.add(form);
        return section;
    }

    private VerticalLayout buildDeliverySection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("message.dialog.section.delivery"), VaadinIcon.CALENDAR_CLOCK);
        FormLayout form = PilotDialogLayout.responsiveForm();

        sendDatePicker = new DateTimePicker(I18n.t("message.field.sendDate"));
        sendDatePicker.setRequiredIndicatorVisible(true);

        expiryDatePicker = new DateTimePicker(I18n.t("message.field.expiryDate"));

        priorityCombo = new ComboBox<>(I18n.t("message.field.priority"));
        priorityCombo.setItems(IEnumMessagePriority.Types.values());
        priorityCombo.setItemLabelGenerator(p -> PilotEnumTag.label(p, "message.priority"));
        priorityCombo.setRequired(true);
        priorityCombo.setRequiredIndicatorVisible(true);
        priorityCombo.setWidthFull();

        typeCombo = new ComboBox<>(I18n.t("message.field.type"));
        typeCombo.setItems(IEnumMessageType.Types.values());
        typeCombo.setItemLabelGenerator(t -> PilotEnumTag.label(t, "message.type"));
        typeCombo.setRequired(true);
        typeCombo.setRequiredIndicatorVisible(true);
        typeCombo.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("message.field.status"));
        statusCombo.setItems(IEnumMessageStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> PilotEnumTag.label(s, "message.status"));
        statusCombo.setRequired(true);
        statusCombo.setRequiredIndicatorVisible(true);
        statusCombo.setWidthFull();

        form.add(sendDatePicker, expiryDatePicker, priorityCombo, typeCombo, statusCombo);
        section.add(form);
        return section;
    }

    private VerticalLayout buildTargetingSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("message.dialog.details.section.targeting"), VaadinIcon.GROUP);
        FormLayout form = PilotDialogLayout.responsiveForm();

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

        attachmentsField = PilotDialogLayout.tall(new TextArea(I18n.t("calendar.field.documents")));
        attachmentsField.setPlaceholder(I18n.t("calendar.field.documents.placeholder"));

        form.add(profilesCombo, levelsCombo, classesCombo, attachmentsField);
        form.setColspan(classesCombo, 2);
        form.setColspan(attachmentsField, 2);
        section.add(form);
        return section;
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
        return Arrays.stream(value.split("[,\\r\\n]"))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .toList();
    }

    /** Fills the form from an existing message. */
    final void fillFrom(MessageDto dto) {
        titleField.setValue(dto.getTitle() != null ? dto.getTitle() : "");
        contentField.setValue(dto.getContent() != null ? dto.getContent() : "");
        senderField.setValue(dto.getSender() != null ? dto.getSender() : "");
        sendDatePicker.setValue(dto.getSendDate());
        expiryDatePicker.setValue(dto.getExpiryDate());
        priorityCombo.setValue(dto.getPriority());
        typeCombo.setValue(dto.getType());
        statusCombo.setValue(dto.getStatus());
        profilesCombo.setValue(toSet(dto.getTargetProfiles()));
        levelsCombo.setValue(toSet(dto.getTargetLevels()));
        classesCombo.setValue(toSet(dto.getTargetClasses()));
        attachmentsField.setValue(dto.getAttachments() == null
                ? "" : String.join(", ", dto.getAttachments()));
    }

    /** Copies the form values into the DTO ({@code id} is left untouched). */
    private void applyTo(MessageDto dto) {
        dto.setTitle(titleField.getValue().trim());
        dto.setContent(contentField.getValue());
        dto.setSender(senderField.getValue().trim());
        dto.setSendDate(sendDatePicker.getValue());
        dto.setExpiryDate(expiryDatePicker.getValue());
        dto.setPriority(priorityCombo.getValue());
        dto.setType(typeCombo.getValue());
        dto.setStatus(statusCombo.getValue());
        dto.setTargetProfiles(toList(profilesCombo.getValue()));
        dto.setTargetLevels(toList(levelsCombo.getValue()));
        dto.setTargetClasses(toList(classesCombo.getValue()));
        dto.setAttachments(parseList(attachmentsField.getValue()));
    }

    private boolean isValid() {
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
        return true;
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        parentView.showLoading(true);
        try {
            MessageDto dto = target();
            applyTo(dto);
            if (!persist(dto)) {
                return false;
            }
            append(I18n.t(messagePrefix + ".success"));
            return true;
        } catch (Exception e) {
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}
