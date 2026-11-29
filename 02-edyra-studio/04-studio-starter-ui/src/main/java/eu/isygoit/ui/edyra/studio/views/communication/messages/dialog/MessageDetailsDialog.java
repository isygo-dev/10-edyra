package eu.isygoit.ui.edyra.studio.views.communication.messages.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.api.MessageFacadeServiceApi;
import eu.isygoit.api.MessageServiceApi;
import eu.isygoit.api.RecipientGroupServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.dto.data.RecipientGroupMinDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.component.RichTextViewer;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.studio.views.common.StudioDetailsDialog;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Read-only view of a {@link MessageDto}.
 *
 * <p>Tabs: <b>General</b>, <b>Content</b>, <b>Targeting</b>, <b>Files</b>,
 * <b>Audit</b>.
 *
 * <p>{@code sender} (a staff code) and {@code targetGroups} (recipient-group
 * codes) are both rendered as <b>{@code Name (CODE)}</b>, resolved lazily via
 * {@link StaffFacadeServiceApi} / {@link RecipientGroupServiceApi}. A code
 * that has no matching record (historic / archived) falls back to the raw
 * value so the dialog always shows something meaningful.
 *
 * <p>{@code additionalFiles} is rendered through the read-only
 * {@link AdditionalFilesManager}; download goes through
 * {@link MessageFacadeServiceApi#download(Long, Long, Long)}.
 */
@Slf4j
public class MessageDetailsDialog extends StudioDetailsDialog {

    private final MessageDto dto;
    private final MessageFacadeServiceApi service;
    private final StaffFacadeServiceApi staffService;
    private final RecipientGroupServiceApi recipientGroupService;

    /* Lazy-loaded code → name maps. */
    private Map<String, StaffMinDto> staffByCode = Map.of();
    private Map<String, String> groupNameByCode = Map.of();

    public MessageDetailsDialog(MessageDto dto,
                                MessageFacadeServiceApi service,
                                StaffFacadeServiceApi staffService,
                                RecipientGroupServiceApi recipientGroupService) {
        super(I18n.t("message.dialog.details.title",
                dto.getTitle() != null ? dto.getTitle() : ""));
        this.dto = dto;
        this.service = service;
        this.staffService = staffService;
        this.recipientGroupService = recipientGroupService;
        applyWidth(StudioDialogLayout.WIDTH_M);
        ensureLookups();
        buildContent();
    }

    /* ══════════════════════════════════════════════════════════════
     * Lookups
     * ══════════════════════════════════════════════════════════════ */

    private static String dateTime(LocalDateTime value) {
        return value != null ? BidiLtr.wrap(LocaleAwareDateFormat.format(value)) : "-";
    }

    private void ensureLookups() {
        if (staffService != null) {
            try {
                var r = staffService.findAllList();
                if (r != null && r.getBody() != null) {
                    staffByCode = r.getBody().stream()
                            .filter(s -> s.getCode() != null)
                            .collect(Collectors.toMap(StaffMinDto::getCode, s -> s, (a, b) -> a));
                }
            } catch (Exception e) {
                log.warn("Cannot load staff for the message details dialog", e);
            }
        }
        if (recipientGroupService != null) {
            try {
                var r = recipientGroupService.findAllList();
                if (r != null && r.getBody() != null) {
                    groupNameByCode = r.getBody().stream()
                            .filter(g -> g.getCode() != null)
                            .collect(Collectors.toMap(
                                    RecipientGroupMinDto::getCode,
                                    g -> g.getName() != null ? g.getName() : "",
                                    (a, b) -> a));
                }
            } catch (Exception e) {
                log.warn("Cannot load recipient groups for the message details dialog", e);
            }
        }
    }

    private String formatStaff(String code) {
        if (code == null || code.isBlank()) return "-";
        StaffMinDto s = staffByCode.get(code);
        if (s == null) return code;
        String first = s.getFirstName() == null ? "" : s.getFirstName();
        String last = s.getLastName() == null ? "" : s.getLastName();
        String name = (first + " " + last).trim();
        return name.isEmpty() ? code : name + " (" + code + ")";
    }

    private String formatGroup(String code) {
        if (code == null || code.isBlank()) return "-";
        String name = groupNameByCode.get(code);
        return (name != null && !name.isBlank()) ? name + " (" + code + ")" : code;
    }

    private String formatGroups(List<String> codes) {
        if (codes == null || codes.isEmpty()) return "-";
        return codes.stream().map(this::formatGroup).collect(Collectors.joining(", "));
    }

    /* ══════════════════════════════════════════════════════════════
     * Content — already tab-based
     * ══════════════════════════════════════════════════════════════ */

    private void buildContent() {
        // General
        Div infoGrid = createDetailGrid();
        addFieldToGrid(infoGrid, VaadinIcon.TEXT_INPUT, I18n.t("message.field.title"), dash(dto.getTitle()));
        addFieldToGrid(infoGrid, VaadinIcon.USER, I18n.t("message.field.sender"),
                formatStaff(dto.getSender()));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("message.field.sendDate"), dateTime(dto.getSendDate()));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("message.field.expiryDate"), dateTime(dto.getExpiryDate()));
        StudioEnumTag.addDetailField(infoGrid, VaadinIcon.TAG, I18n.t("message.field.priority"),
                dto.getPriority(), "message.priority");
        StudioEnumTag.addDetailField(infoGrid, VaadinIcon.TAG, I18n.t("message.field.type"),
                dto.getType(), "message.type");
        StudioEnumTag.addDetailField(infoGrid, VaadinIcon.TAG, I18n.t("message.field.status"),
                dto.getStatus(), "message.status");
        addTab(I18n.t("message.dialog.details.section.general"),
                createSection(I18n.t("message.dialog.details.section.general"), infoGrid));

        // Content
        RichTextViewer contentDiv = new RichTextViewer(dto.getContent());
        addTab(I18n.t("message.field.content"),
                createSection(I18n.t("message.field.content"), contentDiv));

        // Targeting
        Div targetGrid = createDetailGrid();
        addFieldToGrid(targetGrid, VaadinIcon.USERS, I18n.t("message.field.targetGroups"),
                formatGroups(dto.getTargetGroups()));
        addTab(I18n.t("message.dialog.details.section.targeting"),
                createSection(I18n.t("message.dialog.details.section.targeting"), targetGrid));

        // Files (read-only)
        addTab(I18n.t("message.dialog.details.section.files"),
                createSection(I18n.t("message.dialog.details.section.files"), buildFilesSection()));

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }

    /**
     * Read-only attachment manager: every file row offers a download link
     * proxied through {@link MessageServiceApi#download(Long, Long, Long)}.
     */
    private Component buildFilesSection() {
        return AdditionalFilesManager.from(dto.getAdditionalFiles())
                .emptyMessage(I18n.t("message.dialog.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> service.download(dto.getId(), fileId, version))
                .build();
    }
}