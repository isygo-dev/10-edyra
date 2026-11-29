package eu.isygoit.ui.edyra.studio.views.communication.messages.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.ComboBoxVariant;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.MessageFacadeServiceApi;
import eu.isygoit.api.RecipientGroupServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.dto.data.MessageLinkedFileDto;
import eu.isygoit.dto.data.RecipientGroupMinDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.enums.IEnumMessagePriority;
import eu.isygoit.enums.IEnumMessageStatus;
import eu.isygoit.enums.IEnumMessageType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.RichTextEditor;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.studio.views.common.AnnexPickers;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;
import eu.isygoit.ui.edyra.studio.views.common.StudioUploads;
import eu.isygoit.ui.edyra.studio.views.communication.messages.MessageView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Shared form of the message create/update dialogs.
 *
 * <p>The form is organized into four tabs — <em>Content</em> (title, sender
 * picker, rich-text body), <em>Delivery</em> (dates, priority / type / status),
 * <em>Targeting</em> (recipient groups) and <em>Files</em> (attachments).
 *
 * <p>The content field is a {@link RichTextEditor}: the value round-trips as
 * HTML, so bold / underline / colors / font sizes survive save + reload. The
 * editor validates on the <b>plain-text</b> projection — a body containing
 * only empty tags is rejected as missing content.
 *
 * <p>Subclasses implement {@link #persist(MessageDto)} to return the stored
 * message id (create) or the existing id (update). After a successful persist,
 * pending attachments staged in {@link #additionalFilesManager} are uploaded against the
 * returned id — the same pattern used by {@code AbstractStudentFormDialog}.
 *
 * <p>Attachment categories are backed by the annex table
 * {@value #MESSAGE_FILE_CATEGORY_TABLE} (see {@link #fileCategoryEditor()}):
 * the user picks an existing value or types a new one, which is inserted into
 * the annex with the current UI language. Rows fall back to a plain text field
 * when the annex service is unreachable.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
abstract class AbstractMessageFormDialog extends AbstractEditionDialog {

    /**
     * Annex table that stores the message attachment categories.
     */
    private static final String MESSAGE_FILE_CATEGORY_TABLE = "MSGFILECAT";

    final MessageView parentView;
    final MessageFacadeServiceApi service;
    final RecipientGroupServiceApi recipientGroupService;
    final StaffFacadeServiceApi staffService;
    private final String messagePrefix;

    TextField titleField;
    RichTextEditor contentField;
    ComboBox<StaffMinDto> senderCombo;
    DateTimePicker sendDatePicker;
    DateTimePicker expiryDatePicker;
    ComboBox<IEnumMessagePriority.Types> priorityCombo;
    ComboBox<IEnumMessageType.Types> typeCombo;
    ComboBox<IEnumMessageStatus.Types> statusCombo;

    MultiSelectComboBox<RecipientGroupMinDto> targetGroupsCombo;

    /* Files */
    AdditionalFilesManager<MessageLinkedFileDto> additionalFilesManager;

    /**
     * Resolved lazily so a missing bean does not break dialog construction.
     */
    private AnnexServiceApi annexServiceApi;

    AbstractMessageFormDialog(String title,
                              Runnable onSuccess,
                              String messagePrefix,
                              MessageView parentView,
                              MessageFacadeServiceApi service,
                              RecipientGroupServiceApi recipientGroupService,
                              StaffFacadeServiceApi staffService) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.service = service;
        this.recipientGroupService = recipientGroupService;
        this.staffService = staffService;
    }

    private static String groupLabel(RecipientGroupMinDto g) {
        if (g == null) return "";
        if (g.getName() != null && !g.getName().isBlank()) return g.getName();
        return g.getCode() != null ? g.getCode() : "";
    }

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

    /**
     * Persists the DTO and returns its stored id, or {@code null} after
     * appending an error. Called before attachments are uploaded.
     */
    abstract Long persist(MessageDto dto);

    /* ══════════════════════════════════════════════════════════════
     * Layout — one tab per section
     * ══════════════════════════════════════════════════════════════ */

    final void buildForm() {
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_L);

        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("message.tab.content")), buildContentSection());
        tabs.add(new Tab(I18n.t("message.tab.delivery")), buildDeliverySection());
        tabs.add(new Tab(I18n.t("message.tab.targeting")), buildTargetingSection());
        tabs.add(new Tab(I18n.t("message.tab.files")), buildFilesSection());
        add(tabs);
    }

    private Component buildContentSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("message.dialog.details.section.general"), VaadinIcon.ENVELOPE);
        FormLayout form = StudioDialogLayout.responsiveForm();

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

        contentField = new RichTextEditor();
        contentField.setLabel(I18n.t("message.field.content"));
        contentField.setPlaceholder(I18n.t("message.field.content.placeholder"));
        contentField.setMinHeight("260px");
        contentField.setMaxHeight("480px");
        contentField.setRequiredIndicatorVisible(true);
        contentField.setAllowInlineImages(true);
        contentField.setMaxImageBytes(1_000_000L);
        contentField.setWidthFull();

        form.add(titleField, senderCombo);
        form.add(contentField, 2);
        form.setColspan(contentField, 2);
        section.add(form);
        return section;
    }

    private Component buildDeliverySection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("message.dialog.section.delivery"), VaadinIcon.CALENDAR_CLOCK);
        FormLayout form = StudioDialogLayout.responsiveForm();

        sendDatePicker = new DateTimePicker(I18n.t("message.field.sendDate"));
        sendDatePicker.setRequiredIndicatorVisible(true);

        expiryDatePicker = new DateTimePicker(I18n.t("message.field.expiryDate"));

        priorityCombo = new ComboBox<>(I18n.t("message.field.priority"));
        priorityCombo.setItems(IEnumMessagePriority.Types.values());
        priorityCombo.setItemLabelGenerator(p -> StudioEnumTag.label(p, "message.priority"));
        priorityCombo.setRequired(true);
        priorityCombo.setRequiredIndicatorVisible(true);
        priorityCombo.setWidthFull();

        typeCombo = new ComboBox<>(I18n.t("message.field.type"));
        typeCombo.setItems(IEnumMessageType.Types.values());
        typeCombo.setItemLabelGenerator(t -> StudioEnumTag.label(t, "message.type"));
        typeCombo.setRequired(true);
        typeCombo.setRequiredIndicatorVisible(true);
        typeCombo.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("message.field.status"));
        statusCombo.setItems(IEnumMessageStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> StudioEnumTag.label(s, "message.status"));
        statusCombo.setRequired(true);
        statusCombo.setRequiredIndicatorVisible(true);
        statusCombo.setWidthFull();

        form.add(sendDatePicker, expiryDatePicker, priorityCombo, typeCombo, statusCombo);
        section.add(form);
        return section;
    }

    private Component buildTargetingSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("message.dialog.details.section.targeting"), VaadinIcon.GROUP);
        FormLayout form = StudioDialogLayout.responsiveForm();

        targetGroupsCombo = new MultiSelectComboBox<>(I18n.t("message.field.targetGroups"));
        targetGroupsCombo.setItems(loadRecipientGroups());
        targetGroupsCombo.setItemLabelGenerator(AbstractMessageFormDialog::groupLabel);
        targetGroupsCombo.setPlaceholder(I18n.t("message.field.targetGroups.placeholder"));
        targetGroupsCombo.setWidthFull();

        form.add(targetGroupsCombo, 2);
        section.add(form);
        return section;
    }

    private Component buildFilesSection() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("message.dialog.section.files"), VaadinIcon.FILE);

        additionalFilesManager = customizeMultiFile(AdditionalFilesManager.<MessageLinkedFileDto>empty()
                .dropLabel(I18n.t("message.upload.drop.multi"))
                .staging(true)
                .maxFileSize(StudioUploads.MAX_FILE_BYTES)
                .acceptedMimeTypes(StudioUploads.DOCUMENT_MIME_TYPES)
                .categoryEditor(fileCategoryEditor()))
                .build();

        section.add(StudioDialogLayout.help(I18n.t("message.field.files.help")), additionalFilesManager);
        return section;
    }

    /**
     * Lets the subclass wire download / delete handlers and a callback into the
     * DTO (needed on update, no-op on create).
     */
    AdditionalFilesManager<MessageLinkedFileDto> customizeMultiFile(
            AdditionalFilesManager<MessageLinkedFileDto> manager) {
        return manager;
    }

    /* ══════════════════════════════════════════════════════════════
     * File category editor (annex-backed)
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Resolves {@link AnnexServiceApi} on first use; a failure here degrades
     * the file-category cells to plain text fields rather than breaking the
     * whole dialog.
     */
    private AnnexServiceApi annexService() {
        if (annexServiceApi == null) {
            try {
                annexServiceApi = SpringContextUtil.getBean(AnnexServiceApi.class);
            } catch (Exception e) {
                log.warn("AnnexServiceApi unavailable; message file categories will stay free-text", e);
            }
        }
        return annexServiceApi;
    }

    /**
     * Factory that turns the category cell of every linked-file row into an
     * annex-backed picker fed from {@value #MESSAGE_FILE_CATEGORY_TABLE}.
     * Free text is allowed: a value not already in the annex is inserted with
     * the current UI language (see {@link AnnexPickers}).
     *
     * <p>Returns {@code null} when the annex service cannot be resolved, so
     * callers keep the default text-field behaviour.
     */
    private BiFunction<String, Consumer<String>, Component> fileCategoryEditor() {
        AnnexServiceApi svc = annexService();
        if (svc == null) {
            return null;
        }
        return (currentValue, onChange) -> {
            ComboBox<String> picker = AnnexPickers.pickerWithoutLabel(
                    "files.category.placeholder",
                    MESSAGE_FILE_CATEGORY_TABLE,
                    svc,
                    AnnexPickers.currentLanguage());
            picker.addThemeVariants(ComboBoxVariant.LUMO_SMALL);
            picker.setAriaLabel(I18n.t("files.category.placeholder"));
            picker.setWidthFull();
            // Seed the value before the listener so the initial set does not fire
            // onChange (which, for a committed file, would hit the backend).
            AnnexPickers.select(picker, currentValue);
            picker.addValueChangeListener(e -> onChange.accept(e.getValue()));
            return picker;
        };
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
                ? List.of()
                : groups.stream()
                .map(RecipientGroupMinDto::getCode)
                .filter(Objects::nonNull)
                .toList();
        dto.setTargetGroups(codes);
    }

    /* ══════════════════════════════════════════════════════════════
     * Validation & save (mirror of AbstractStudentFormDialog)
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Validation of the required fields. Content is checked on the plain
     * text projection so a body containing only empty tags is rejected.
     */
    private boolean isValid() {
        if (titleField.getValue() == null || titleField.getValue().isBlank()) {
            append(I18n.t("message.error.title.required"));
            return false;
        }
        if (senderCombo.getValue() == null) {
            append(I18n.t("message.error.sender.required"));
            return false;
        }
        if (contentField.getValue() == null || contentField.getValue().isBlank()) {
            append(I18n.t("message.error.content.required"));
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
        if (statusCombo.getValue() == null) {
            append(I18n.t("message.error.status.required"));
            return false;
        }
        return true;
    }

    /**
     * Save flow: validate → copy to the target DTO → persist (create/update)
     * → upload staged attachments against the persisted id → report. Mirrors
     * {@code AbstractStudentFormDialog.onOk()}.
     */
    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        parentView.showLoading(true);
        try {
            MessageDto dto = target();
            applyTo(dto);

            Long messageId = persist(dto);
            if (messageId == null) {
                return false;
            }

            int failures = uploadAttachments(messageId);
            if (failures == 0) {
                append(I18n.t(messagePrefix + ".success"));
            } else {
                append(I18n.t(messagePrefix + ".success.with.warnings", failures));
            }
            return true;
        } catch (Exception e) {
            log.error("Error saving message", e);
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    /**
     * Uploads the staged attachments against the persisted message id and
     * returns the number of failures. Messages have no single primary document
     * nor profile photo, so only the multi-file manager contributes here.
     */
    private int uploadAttachments(Long messageId) {
        int failures = 0;
        for (PendingFile pending : additionalFilesManager.getPendingFiles()) {
            try {
                ResponseEntity<List<MessageLinkedFileDto>> response =
                        service.uploadAdditionalFile(messageId, pending.toMultipartFile());
                pending.storeCategory(response, (fid, cat) -> service.updateAdditionalFileCategory(messageId, fid, cat));
                if (response == null || !response.getStatusCode().is2xxSuccessful()) {
                    failures++;
                    String reason = response == null
                            ? "no response"
                            : "HTTP " + response.getStatusCode().value();
                    append(I18n.t("message.upload.error", reason));
                }
            } catch (Exception ex) {
                failures++;
                log.error("Multi-file upload failed for message {}", messageId, ex);
                append(I18n.t("message.upload.error", ex.getMessage()));
            }
        }
        additionalFilesManager.clearPendingFiles();
        return failures;
    }
}