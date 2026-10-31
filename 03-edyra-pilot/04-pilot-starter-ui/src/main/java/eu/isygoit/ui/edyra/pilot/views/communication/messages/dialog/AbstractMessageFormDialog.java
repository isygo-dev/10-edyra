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
import eu.isygoit.api.RecipientGroupServiceApi;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.dto.data.RecipientGroupMinDto;
import eu.isygoit.enums.IEnumMessagePriority;
import eu.isygoit.enums.IEnumMessageStatus;
import eu.isygoit.enums.IEnumMessageType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;
import eu.isygoit.ui.edyra.pilot.views.communication.messages.MessageView;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Shared form of the message create/update dialogs.
 *
 * <p>Every editable {@link MessageDto} field is declared here once.
 * {@code id} and audit fields are never shown. Subclasses only decide how
 * the DTO is persisted.
 *
 * <p>The targeting section leads with {@link RecipientGroupMinDto}s — reusable
 * audiences. Attachments are the only other targeting-related field currently
 * on the model.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
@Slf4j
abstract class AbstractMessageFormDialog extends PilotActionDialog {

    final MessageView parentView;
    final MessageServiceApi service;
    final RecipientGroupServiceApi recipientGroupService;
    private final String messagePrefix;

    TextField titleField;
    TextArea contentField;
    TextField senderField;
    DateTimePicker sendDatePicker;
    DateTimePicker expiryDatePicker;
    ComboBox<IEnumMessagePriority.Types> priorityCombo;
    ComboBox<IEnumMessageType.Types> typeCombo;
    ComboBox<IEnumMessageStatus.Types> statusCombo;

    MultiSelectComboBox<RecipientGroupMinDto> targetGroupsCombo;
    TextArea attachmentsField;

    AbstractMessageFormDialog(String title,
                              Runnable onSuccess,
                              String messagePrefix,
                              MessageView parentView,
                              MessageServiceApi service,
                              RecipientGroupServiceApi recipientGroupService) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.service = service;
        this.recipientGroupService = recipientGroupService;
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

    private static String groupLabel(RecipientGroupMinDto g) {
        if (g == null) return "";
        if (g.getName() != null && !g.getName().isBlank()) return g.getName();
        return g.getCode() != null ? g.getCode() : "";
    }

    /**
     * The DTO that receives the form values on save.
     */
    abstract MessageDto target();

    /**
     * Persists the DTO; returns false after appending an error message.
     */
    abstract boolean persist(MessageDto dto);

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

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

        targetGroupsCombo = new MultiSelectComboBox<>(I18n.t("message.field.targetGroups"));
        targetGroupsCombo.setItems(loadRecipientGroups());
        targetGroupsCombo.setItemLabelGenerator(AbstractMessageFormDialog::groupLabel);
        targetGroupsCombo.setPlaceholder(I18n.t("message.field.targetGroups.placeholder"));
        targetGroupsCombo.setWidthFull();

        attachmentsField = PilotDialogLayout.tall(new TextArea(I18n.t("calendar.field.documents")));
        attachmentsField.setPlaceholder(I18n.t("calendar.field.documents.placeholder"));

        form.add(targetGroupsCombo, 2);
        form.add(attachmentsField, 2);
        section.add(form);
        return section;
    }

    private List<RecipientGroupMinDto> loadRecipientGroups() {
        if (recipientGroupService == null) return List.of();
        try {
            var response = recipientGroupService.findAllList();
            return response != null && response.getBody() != null
                    ? response.getBody()
                    : List.of();
        } catch (Exception e) {
            log.warn("Cannot load recipient groups for the message form", e);
            return List.of();
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO ↔ form
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Fills the form from an existing message.
     */
    final void fillFrom(MessageDto dto) {
        titleField.setValue(dto.getTitle() != null ? dto.getTitle() : "");
        contentField.setValue(dto.getContent() != null ? dto.getContent() : "");
        senderField.setValue(dto.getSender() != null ? dto.getSender() : "");
        sendDatePicker.setValue(dto.getSendDate());
        expiryDatePicker.setValue(dto.getExpiryDate());
        priorityCombo.setValue(dto.getPriority());
        typeCombo.setValue(dto.getType());
        statusCombo.setValue(dto.getStatus());

        selectRecipientGroups(dto.getTargetGroups());

        attachmentsField.setValue(dto.getAttachments() == null
                ? "" : String.join(", ", dto.getAttachments()));
    }

    /**
     * Resolves the stored group codes to picker items. Codes whose group has
     * been archived or deleted are stubbed (code = name) so the assignment
     * round-trips on save instead of being silently dropped.
     */
    private void selectRecipientGroups(List<String> codes) {
        if (codes == null || codes.isEmpty()) {
            targetGroupsCombo.clear();
            return;
        }
        List<RecipientGroupMinDto> items = new ArrayList<>(
                targetGroupsCombo.getListDataView().getItems().toList());
        for (String code : codes) {
            boolean present = items.stream().anyMatch(g -> code.equals(g.getCode()));
            if (!present) {
                items.add(RecipientGroupMinDto.builder().code(code).name(code).build());
            }
        }
        targetGroupsCombo.setItems(items);
        targetGroupsCombo.select(items.stream()
                .filter(g -> codes.contains(g.getCode()))
                .toList());
    }

    /**
     * Copies the form values into the DTO ({@code id} is left untouched).
     */
    private void applyTo(MessageDto dto) {
        dto.setTitle(titleField.getValue().trim());
        dto.setContent(contentField.getValue());
        dto.setSender(senderField.getValue().trim());
        dto.setSendDate(sendDatePicker.getValue());
        dto.setExpiryDate(expiryDatePicker.getValue());
        dto.setPriority(priorityCombo.getValue());
        dto.setType(typeCombo.getValue());
        dto.setStatus(statusCombo.getValue());

        Set<RecipientGroupMinDto> groups = targetGroupsCombo.getValue();
        List<String> codes = groups == null || groups.isEmpty()
                ? new ArrayList<>()
                : new ArrayList<>(new LinkedHashSet<>(groups.stream()
                .map(RecipientGroupMinDto::getCode)
                .filter(Objects::nonNull)
                .toList()));
        dto.setTargetGroups(codes);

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
        if (targetGroupsCombo.getValue() == null || targetGroupsCombo.getValue().isEmpty()) {
            append(I18n.t("message.error.audience.required"));
            return false;
        }
        return true;
    }

    /* ══════════════════════════════════════════════════════════════
     * Save
     * ══════════════════════════════════════════════════════════════ */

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
            log.error("Error saving message", e);
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}