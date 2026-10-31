package eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.MessageServiceApi;
import eu.isygoit.api.RecipientGroupServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.dto.data.RecipientGroupMinDto;
import eu.isygoit.dto.data.StaffMinDto;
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
 * {@code id} and audit fields are never shown.
 *
 * <p>The form is organized into <b>three tabs</b> — <em>Content</em>
 * (title, sender picker, body), <em>Delivery</em> (send / expiry dates,
 * priority / type / status) and <em>Targeting</em> (recipient groups +
 * attachments).
 *
 * <p>The <b>sender</b> is picked from the existing staff list
 * ({@link StaffFacadeServiceApi#findAllList()}). The picker stores the
 * staff {@code code} on {@link MessageDto#getSender()} — a stable identifier
 * that survives renames; the display form {@code firstName lastName (CODE)}
 * is re-resolved in the card and details dialogs.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
@Slf4j
abstract class AbstractMessageFormDialog extends PilotActionDialog {

    final MessageView parentView;
    final MessageServiceApi service;
    final RecipientGroupServiceApi recipientGroupService;
    final StaffFacadeServiceApi staffService;
    private final String messagePrefix;

    TextField titleField;
    TextArea contentField;
    ComboBox<StaffMinDto> senderCombo;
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
                              RecipientGroupServiceApi recipientGroupService,
                              StaffFacadeServiceApi staffService) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.service = service;
        this.recipientGroupService = recipientGroupService;
        this.staffService = staffService;
    }

    private static List<String> parseList(String value) {
        if (value == null || value.isBlank()) return new ArrayList<>();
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

    /** {@code firstName lastName (CODE)} — falls back gracefully when any piece is missing. */
    private static String staffLabel(StaffMinDto s) {
        if (s == null) return "";
        String first = s.getFirstName() == null ? "" : s.getFirstName();
        String last = s.getLastName() == null ? "" : s.getLastName();
        String name = (first + " " + last).trim();
        String code = s.getCode() == null || s.getCode().isBlank() ? null : s.getCode();
        if (name.isEmpty() && code == null) return s.getId() == null ? "" : "#" + s.getId();
        if (name.isEmpty()) return code;
        if (code == null) return name;
        return name + " (" + code + ")";
    }

    abstract MessageDto target();

    abstract boolean persist(MessageDto dto);

    /* ══════════════════════════════════════════════════════════════
     * Layout — one tab per section
     * ══════════════════════════════════════════════════════════════ */

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);

        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("message.tab.content")), buildContentSection());
        tabs.add(new Tab(I18n.t("message.tab.delivery")), buildDeliverySection());
        tabs.add(new Tab(I18n.t("message.tab.targeting")), buildTargetingSection());
        add(tabs);
    }

    private Component buildContentSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("message.dialog.details.section.general"), VaadinIcon.ENVELOPE);
        FormLayout form = PilotDialogLayout.responsiveForm();

        titleField = new TextField(I18n.t("message.field.title"));
        titleField.setRequired(true);
        titleField.setRequiredIndicatorVisible(true);
        titleField.setPlaceholder(I18n.t("message.field.title.placeholder"));
        titleField.setWidthFull();

        senderCombo = new ComboBox<>(I18n.t("message.field.sender"));
        senderCombo.setItems(loadStaff());
        senderCombo.setItemLabelGenerator(AbstractMessageFormDialog::staffLabel);
        senderCombo.setRequired(true);
        senderCombo.setRequiredIndicatorVisible(true);
        senderCombo.setPlaceholder(I18n.t("message.field.sender.placeholder"));
        senderCombo.setWidthFull();

        contentField = PilotDialogLayout.tall(new TextArea(I18n.t("message.field.content")));
        contentField.setRequired(true);
        contentField.setRequiredIndicatorVisible(true);
        contentField.setPlaceholder(I18n.t("message.field.content.placeholder"));

        form.add(titleField, senderCombo);
        form.add(contentField, 2);
        form.setColspan(contentField, 2);
        section.add(form);
        return section;
    }

    private Component buildDeliverySection() {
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

    private Component buildTargetingSection() {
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

    /* ══════════════════════════════════════════════════════════════
     * Lookups
     * ══════════════════════════════════════════════════════════════ */

    private List<RecipientGroupMinDto> loadRecipientGroups() {
        if (recipientGroupService == null) return List.of();
        try {
            var response = recipientGroupService.findAllList();
            return response != null && response.getBody() != null ? response.getBody() : List.of();
        } catch (Exception e) {
            log.warn("Cannot load recipient groups for the message form", e);
            return List.of();
        }
    }

    private List<StaffMinDto> loadStaff() {
        if (staffService == null) return List.of();
        try {
            var response = staffService.findAllList();
            return response != null && response.getBody() != null ? response.getBody() : List.of();
        } catch (Exception e) {
            log.warn("Cannot load staff for the message form", e);
            return List.of();
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO ↔ form
     * ══════════════════════════════════════════════════════════════ */

    final void fillFrom(MessageDto dto) {
        titleField.setValue(dto.getTitle() != null ? dto.getTitle() : "");
        contentField.setValue(dto.getContent() != null ? dto.getContent() : "");
        sendDatePicker.setValue(dto.getSendDate());
        expiryDatePicker.setValue(dto.getExpiryDate());
        priorityCombo.setValue(dto.getPriority());
        typeCombo.setValue(dto.getType());
        statusCombo.setValue(dto.getStatus());

        selectSender(dto.getSender());
        selectRecipientGroups(dto.getTargetGroups());

        attachmentsField.setValue(dto.getAttachments() == null
                ? "" : String.join(", ", dto.getAttachments()));
    }

    private void selectSender(String code) {
        if (code == null || code.isBlank()) {
            senderCombo.clear();
            return;
        }
        StaffMinDto match = senderCombo.getListDataView().getItems()
                .filter(s -> code.equals(s.getCode()))
                .findFirst()
                .orElse(null);
        if (match == null) {
            // Historic row with a raw value (name / id) — stub so it round-trips.
            match = StaffMinDto.builder().code(code).build();
            List<StaffMinDto> items = new ArrayList<>(senderCombo.getListDataView().getItems().toList());
            items.add(match);
            senderCombo.setItems(items);
        }
        senderCombo.setValue(match);
    }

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

    private void applyTo(MessageDto dto) {
        dto.setTitle(titleField.getValue().trim());
        dto.setContent(contentField.getValue());
        dto.setSendDate(sendDatePicker.getValue());
        dto.setExpiryDate(expiryDatePicker.getValue());
        dto.setPriority(priorityCombo.getValue());
        dto.setType(typeCombo.getValue());
        dto.setStatus(statusCombo.getValue());

        StaffMinDto sender = senderCombo.getValue();
        dto.setSender(sender == null ? null : sender.getCode());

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
        if (senderCombo.getValue() == null) {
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

    @Override
    protected final boolean onOk() {
        if (!isValid()) return false;

        parentView.showLoading(true);
        try {
            MessageDto dto = target();
            applyTo(dto);
            if (!persist(dto)) return false;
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