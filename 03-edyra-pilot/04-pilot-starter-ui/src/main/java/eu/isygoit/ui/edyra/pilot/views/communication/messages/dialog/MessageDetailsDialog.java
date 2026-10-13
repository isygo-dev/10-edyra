package eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.progressbar.ProgressBar;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.dto.data.ReceiptDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

/**
 * Read-only view of a {@link MessageDto}: every DTO field except {@code id}
 * (never displayed) is shown, including the read receipts; audit fields live
 * in their own tab.
 */
public class MessageDetailsDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final MessageDto dto;

    public MessageDetailsDialog(MessageDto dto) {
        super(I18n.t("message.dialog.details.title",
                dto.getTitle() != null ? dto.getTitle() : ""));
        this.dto = dto;
        applyWidth(PilotDialogLayout.WIDTH_M);
        buildContent();
    }

    private static String dateTime(LocalDateTime value) {
        return value != null ? value.format(DATE_FORMATTER) : "-";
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
        addFieldToGrid(infoGrid, VaadinIcon.USERS, I18n.t("message.field.totalRecipients"),
                String.valueOf(dto.getTotalRecipients()));
        addFieldToGrid(infoGrid, VaadinIcon.CHECK, I18n.t("message.field.readCount"),
                String.valueOf(dto.getReadCount()));
        addFieldToGrid(infoGrid, VaadinIcon.CHART_LINE, I18n.t("message.field.readRate"),
                String.format("%.1f%%", dto.getReadRate()));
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
        addFieldToGrid(targetGrid, VaadinIcon.GROUP, I18n.t("message.field.targetProfiles"),
                joinOrDash(dto.getTargetProfiles()));
        addFieldToGrid(targetGrid, VaadinIcon.GROUP, I18n.t("message.field.targetLevels"),
                joinOrDash(dto.getTargetLevels()));
        addFieldToGrid(targetGrid, VaadinIcon.GROUP, I18n.t("message.field.targetClasses"),
                joinOrDash(dto.getTargetClasses()));
        addFieldToGrid(targetGrid, VaadinIcon.FILE, I18n.t("calendar.field.documents"),
                joinOrDash(dto.getAttachments()));
        addTab(I18n.t("message.dialog.details.section.targeting"),
                createSection(I18n.t("message.dialog.details.section.targeting"), targetGrid));

        // Read receipts (server-managed)
        Div readGrid = new Div();
        readGrid.setWidthFull();

        double rate = dto.getReadRate();
        ProgressBar bar = new ProgressBar();
        bar.setValue(rate / 100.0);
        bar.setWidthFull();
        Span rateLabel = new Span(String.format("%.0f%% (%d/%d)",
                rate, dto.getReadCount(), dto.getTotalRecipients()));
        rateLabel.addClassName("read-rate-label");
        readGrid.add(bar, rateLabel);

        List<ReceiptDto> receipts = dto.getReceipts() != null ? dto.getReceipts() : Collections.emptyList();
        if (!receipts.isEmpty()) {
            Div list = new Div();
            list.addClassName("receipts-list");
            for (ReceiptDto receipt : receipts) {
                Div item = new Div();
                item.addClassName("receipt-item");
                String statusIcon = receipt.isRead() ? "✅" : "⏳";
                item.setText(statusIcon + " " + dash(receipt.getRecipientName())
                        + " (" + dash(receipt.getRecipientProfile()) + ") - "
                        + (receipt.isRead()
                        ? I18n.t("message.receipt.readOn", dateTime(receipt.getReadDate()))
                        : I18n.t("message.receipt.unread"))
                        + " - " + I18n.t("common.audit.createdAt") + ": " + dateTime(receipt.getCreateDate())
                        + " - " + I18n.t("common.audit.createdBy") + ": " + dash(receipt.getCreatedBy())
                        + " - " + I18n.t("common.audit.updatedAt") + ": " + dateTime(receipt.getUpdateDate())
                        + " - " + I18n.t("common.audit.updatedBy") + ": " + dash(receipt.getUpdatedBy()));
                list.add(item);
            }
            readGrid.add(list);
        } else {
            readGrid.add(new Span(I18n.t("survey.dialog.details.noData")));
        }
        addTab(I18n.t("message.dialog.details.section.readReceipts"),
                createSection(I18n.t("message.dialog.details.section.readReceipts"), readGrid));

        addAuditTab(dto.getCreatedBy(), dto.getCreateDate(), dto.getUpdatedBy(), dto.getUpdateDate());
    }
}
