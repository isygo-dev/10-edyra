package eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.dto.data.ReceiptDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;

import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

public class MessageDetailsDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final MessageDto dto;

    public MessageDetailsDialog(MessageDto dto) {
        super(I18n.t("message.dialog.details.title",
                dto.getTitle() != null ? dto.getTitle() : ""));
        this.dto = dto;
        setWidth("700px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private void buildContent() {
        // ─── General Information ──────────────────────────────────────────
        Div infoGrid = createDetailGrid();
        addFieldToGrid(infoGrid, VaadinIcon.TEXT_INPUT, I18n.t("message.field.title"), nz(dto.getTitle()));
        addFieldToGrid(infoGrid, VaadinIcon.USER, I18n.t("message.field.sender"), nz(dto.getSender()));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("message.field.sendDate"),
                dto.getSendDate() != null ? dto.getSendDate().format(DATE_FORMATTER) : "-");
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("message.field.expiryDate"),
                dto.getExpiryDate() != null ? dto.getExpiryDate().format(DATE_FORMATTER) : "-");
        addFieldToGrid(infoGrid, VaadinIcon.USERS, "Total recipients", String.valueOf(dto.getTotalRecipients()));
        addFieldToGrid(infoGrid, VaadinIcon.CHECK, "Read count", String.valueOf(dto.getReadCount()));
        addFieldToGrid(infoGrid, VaadinIcon.CHART_LINE, "Read rate", String.format("%.1f%%", dto.getReadRate()));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("common.audit.createdAt"),
                dto.getCreateDate() != null ? dto.getCreateDate().format(DATE_FORMATTER) : "-");
        addFieldToGrid(infoGrid, VaadinIcon.USER, I18n.t("common.audit.createdBy"), nz(dto.getCreatedBy()));
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("common.audit.updatedAt"),
                dto.getUpdateDate() != null ? dto.getUpdateDate().format(DATE_FORMATTER) : "-");
        addFieldToGrid(infoGrid, VaadinIcon.USER, I18n.t("common.audit.updatedBy"), nz(dto.getUpdatedBy()));
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(infoGrid, VaadinIcon.TAG, I18n.t("message.field.priority"),
                dto.getPriority(), "message.priority");
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(infoGrid, VaadinIcon.TAG, I18n.t("message.field.type"),
                dto.getType(), "message.type");
        eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.addDetailField(infoGrid, VaadinIcon.TAG, I18n.t("message.field.status"),
                dto.getStatus(), "message.status");
        addTab(I18n.t("message.dialog.details.section.general"),
                createSection(I18n.t("message.dialog.details.section.general"), infoGrid));

        // ─── Content ──────────────────────────────────────────────────────
        Div contentDiv = new Div();
        contentDiv.setText(dto.getContent() != null ? dto.getContent() : "");
        contentDiv.addClassName("detail-content");
        addTab(I18n.t("message.field.content"),
                createSection(I18n.t("message.field.content"), contentDiv));

        // ─── Targeting ────────────────────────────────────────────────────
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

        // ─── Read Receipts ────────────────────────────────────────────────
        {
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
                    String readDate = receipt.getReadDate() != null
                            ? receipt.getReadDate().format(DATE_FORMATTER)
                            : "-";
                    item.setText(statusIcon + " " + nz(receipt.getRecipientName())
                            + " (" + nz(receipt.getRecipientProfile()) + ") - "
                            + I18n.t("message.field.title") + ": " + nz(dto.getTitle()) + " - "
                            + (receipt.isRead() ? "Lu le " + readDate : "Non lu")
                            + " - " + I18n.t("common.audit.createdAt") + ": "
                            + (receipt.getCreateDate() != null ? receipt.getCreateDate().format(DATE_FORMATTER) : "-")
                            + " - " + I18n.t("common.audit.createdBy") + ": " + nz(receipt.getCreatedBy())
                            + " - " + I18n.t("common.audit.updatedAt") + ": "
                            + (receipt.getUpdateDate() != null ? receipt.getUpdateDate().format(DATE_FORMATTER) : "-")
                            + " - " + I18n.t("common.audit.updatedBy") + ": " + nz(receipt.getUpdatedBy()));
                    list.add(item);
                }
                readGrid.add(list);
            } else {
                readGrid.add(new Span(I18n.t("survey.dialog.details.noData")));
            }
            addTab(I18n.t("message.dialog.details.section.readReceipts"),
                    createSection(I18n.t("message.dialog.details.section.readReceipts"), readGrid));
        }
    }

    private String joinOrDash(List<String> list) {
        return list == null || list.isEmpty() ? "-" : String.join(", ", list);
    }
}