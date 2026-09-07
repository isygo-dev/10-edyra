package eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DetailsViewDialog;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class MessageDetailsDialog extends DetailsViewDialog {

    private final MessageDto dto;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public MessageDetailsDialog(MessageDto dto) {
        super(I18n.t("message.dialog.details.title", dto.getTitle()));
        this.dto = dto;
        setWidth("700px");
        setMaxWidth("90%");
        setResizable(true);
        buildContent();
    }

    private void buildContent() {
        VerticalLayout content = new VerticalLayout();
        content.setPadding(true);
        content.setSpacing(true);
        content.setWidthFull();

        // ─── General Information ──────────────────────────────────────────
        Div infoGrid = createDetailGrid();
        addFieldToGrid(infoGrid, VaadinIcon.TEXT_INPUT, I18n.t("message.field.title"), dto.getTitle());
        addFieldToGrid(infoGrid, VaadinIcon.USER, I18n.t("message.field.sender"), dto.getSender());
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("message.field.sendDate"),
                dto.getSendDate() != null ? dto.getSendDate().format(dateFormatter) : "-");
        addFieldToGrid(infoGrid, VaadinIcon.CALENDAR, I18n.t("message.field.expiryDate"),
                dto.getExpiryDate() != null ? dto.getExpiryDate().format(dateFormatter) : "-");
        addFieldToGrid(infoGrid, VaadinIcon.TAG, I18n.t("message.field.priority"),
                I18n.t("message.priority." + dto.getPriority().toLowerCase()));
        addFieldToGrid(infoGrid, VaadinIcon.TAG, I18n.t("message.field.type"),
                I18n.t("message.type." + dto.getType().toLowerCase()));
        addFieldToGrid(infoGrid, VaadinIcon.TAG, I18n.t("message.field.status"),
                I18n.t("message.status." + dto.getStatus().toLowerCase()));
        content.add(createSection(I18n.t("message.dialog.details.section.general"), infoGrid));

        // ─── Content ──────────────────────────────────────────────────────
        Div contentDiv = new Div();
        contentDiv.setText(dto.getContent());
        contentDiv.addClassName("detail-content");
        content.add(createSection(I18n.t("message.field.content"), contentDiv));

        // ─── Targeting ────────────────────────────────────────────────────
        Div targetGrid = createDetailGrid();
        addFieldToGrid(targetGrid, VaadinIcon.GROUP, I18n.t("message.field.targetProfiles"),
                dto.getTargetProfiles().isEmpty() ? "-" : String.join(", ", dto.getTargetProfiles()));
        addFieldToGrid(targetGrid, VaadinIcon.GROUP, I18n.t("message.field.targetLevels"),
                dto.getTargetLevels().isEmpty() ? "-" : String.join(", ", dto.getTargetLevels()));
        addFieldToGrid(targetGrid, VaadinIcon.GROUP, I18n.t("message.field.targetClasses"),
                dto.getTargetClasses().isEmpty() ? "-" : String.join(", ", dto.getTargetClasses()));
        content.add(createSection(I18n.t("message.dialog.details.section.targeting"), targetGrid));

        // ─── Read Receipts (if sent) ──────────────────────────────────────
        if ("SENT".equals(dto.getStatus())) {
            Div readGrid = new Div();
            readGrid.setWidthFull();

            // Overall read rate
            double rate = dto.getReadRate();
            ProgressBar bar = new ProgressBar();
            bar.setValue(rate / 100.0);
            bar.setWidthFull();
            com.vaadin.flow.component.html.Span rateLabel = new com.vaadin.flow.component.html.Span(
                    String.format("%.0f%% (%d/%d)", rate, dto.getReadCount(), dto.getTotalRecipients()));
            rateLabel.addClassName("read-rate-label");
            readGrid.add(bar, rateLabel);

            // List of receipts (simplified)
            if (dto.getReceipts() != null && !dto.getReceipts().isEmpty()) {
                Div list = new Div();
                list.addClassName("receipts-list");
                for (MessageDto.ReceiptDto receipt : dto.getReceipts()) {
                    Div item = new Div();
                    item.addClassName("receipt-item");
                    String statusIcon = receipt.isRead() ? "✅" : "⏳";
                    String readDate = receipt.getReadDate() != null ? receipt.getReadDate().format(dateFormatter) : "-";
                    item.setText(statusIcon + " " + receipt.getRecipientName() +
                            " (" + receipt.getRecipientProfile() + ") - " +
                            (receipt.isRead() ? "Lu le " + readDate : "Non lu"));
                    list.add(item);
                }
                readGrid.add(list);
            }
            content.add(createSection(I18n.t("message.dialog.details.section.readReceipts"), readGrid));
        }

        add(content);
    }
}