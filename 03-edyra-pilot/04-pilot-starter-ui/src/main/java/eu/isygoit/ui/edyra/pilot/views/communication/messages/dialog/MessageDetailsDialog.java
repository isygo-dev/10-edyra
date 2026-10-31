package eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Read-only view of a {@link MessageDto}.
 *
 * <p>Tabs: <b>General</b> (title, sender, dates, priority / type / status),
 * <b>Content</b>, <b>Targeting</b> (recipient-group codes + attachments) and
 * the standard <b>Audit</b> tab.
 */
public class MessageDetailsDialog extends PilotDetailsDialog {

    private final MessageDto dto;

    public MessageDetailsDialog(MessageDto dto) {
        super(I18n.t("message.dialog.details.title",
                dto.getTitle() != null ? dto.getTitle() : ""));
        this.dto = dto;
        applyWidth(PilotDialogLayout.WIDTH_M);
        buildContent();
    }

    private static String dateTime(LocalDateTime value) {
        return value != null ? BidiLtr.wrap(LocaleAwareDateFormat.format(value)) : "-";
    }

    private static String joinOrDash(List<String> list) {
        return list == null || list.isEmpty() ? "-" : String.join(", ", list);
    }

    private void buildContent() {
        // General information
        Div infoGrid = createDetailGrid();
        addFieldToGrid(infoGrid, VaadinIcon.TEXT_INPUT, I18n.t("message.field.title"), dash(dto.getTitle()));
        addFieldToGrid(infoGrid, VaadinIcon.USER, I18n.t("message.field.sender"), dash(dto.getSender()));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("message.field.sendDate"), dateTime(dto.getSendDate()));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("message.field.expiryDate"), dateTime(dto.getExpiryDate()));
        PilotEnumTag.addDetailField(infoGrid, VaadinIcon.TAG, I18n.t("message.field.priority"),
                dto.getPriority(), "message.priority");
        PilotEnumTag.addDetailField(infoGrid, VaadinIcon.TAG, I18n.t("message.field.type"),
                dto.getType(), "message.type");
        PilotEnumTag.addDetailField(infoGrid, VaadinIcon.TAG, I18n.t("message.field.status"),
                dto.getStatus(), "message.status");
        addTab(I18n.t("message.dialog.details.section.general"),
                createSection(I18n.t("message.dialog.details.section.general"), infoGrid));

        // Content
        Div contentDiv = new Div();
        contentDiv.setText(dto.getContent() != null ? dto.getContent() : "");
        contentDiv.addClassName("detail-content");
        addTab(I18n.t("message.field.content"),
                createSection(I18n.t("message.field.content"), contentDiv));

        // Targeting
        Div targetGrid = createDetailGrid();
        addFieldToGrid(targetGrid, VaadinIcon.USERS, I18n.t("message.field.targetGroups"),
                joinOrDash(dto.getTargetGroups()));
        addFieldToGrid(targetGrid, VaadinIcon.FILE, I18n.t("calendar.field.documents"),
                joinOrDash(dto.getAttachments()));
        addTab(I18n.t("message.dialog.details.section.targeting"),
                createSection(I18n.t("message.dialog.details.section.targeting"), targetGrid));

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}