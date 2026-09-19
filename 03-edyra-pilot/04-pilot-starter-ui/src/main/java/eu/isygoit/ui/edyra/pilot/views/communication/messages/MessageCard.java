package eu.isygoit.ui.edyra.pilot.views.communication.messages;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

public class MessageCard extends BaseCard<MessageView, Void> {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final MessageDto message;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public MessageCard(MessageView parentView, MessageDto message, Runnable onRefresh) {
        super(parentView, null);
        this.message = message;
        this.onRefresh = onRefresh;
        bodyContainer.addClassName("card__body");
        add(bodyContainer);
        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    /* ==================================================================
     * Small formatters / null-safe helpers
     * ================================================================== */

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private static String lowerSafe(String s) {
        return s == null ? "" : s.toLowerCase();
    }

    /* ==================================================================
     * Header
     * ================================================================== */

    @Override
    protected Component buildTitle() {
        HorizontalLayout header = new HorizontalLayout();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setSpacing(true);
        header.addClassName("card__title-row");

        Icon msgIcon = VaadinIcon.ENVELOPE.create();
        msgIcon.addClassName("message-icon");

        Span titleSpan = buildTitleSpan(nz(message.getTitle()), nz(message.getTitle()));
        titleSpan.addClassName("card__title-text");

        // Priority badge — null-safe
        String priorityRaw = message.getPriority();
        String priorityKey = "message.priority." + lowerSafe(priorityRaw);
        Span priorityChip = buildStatusChip(I18n.t(priorityKey), priorityRaw != null ? priorityRaw : "UNKNOWN");
        priorityChip.addClassName("priority-badge");
        if ("HIGH".equalsIgnoreCase(priorityRaw)) {
            priorityChip.getElement().getThemeList().add("badge error");
        } else if ("MEDIUM".equalsIgnoreCase(priorityRaw)) {
            priorityChip.getElement().getThemeList().add("badge warning");
        } else {
            priorityChip.getElement().getThemeList().add("badge contrast");
        }

        // Status badge — null-safe
        String statusRaw = message.getStatus();
        String statusKey = "message.status." + lowerSafe(statusRaw);
        Span statusChip = buildStatusChip(I18n.t(statusKey), statusRaw != null ? statusRaw : "UNKNOWN");
        statusChip.addClassName("status-badge");

        header.add(msgIcon, titleSpan, priorityChip, statusChip);
        return header;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("message.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(message));

        Button editBtn = createEditButton(I18n.t("message.card.edit.tooltip"),
                () -> parentView.openUpdateDialog(message));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("message.card.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteMessage(message));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    /* ==================================================================
     * Body
     * ================================================================== */

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Sender
        bodyContainer.add(createIconRow(VaadinIcon.USER, I18n.t("message.card.sender"),
                nz(message.getSender())));

        // Send date
        String sendDate = message.getSendDate() != null
                ? message.getSendDate().format(DATE_FORMATTER)
                : "-";
        bodyContainer.add(createIconRow(VaadinIcon.CALENDAR, I18n.t("message.card.sendDate"), sendDate));

        // Type
        String typeKey = "message.type." + lowerSafe(message.getType());
        bodyContainer.add(createIconRow(VaadinIcon.TAG, I18n.t("message.card.type"), I18n.t(typeKey)));

        // Targets (summarised)
        String targets = buildTargetsSummary();
        bodyContainer.add(createIconRow(VaadinIcon.GROUP, I18n.t("message.card.targets"), targets));

        // Read rate (only for SENT)
        if ("SENT".equalsIgnoreCase(message.getStatus())) {
            bodyContainer.add(buildReadRateRow());
        }

        // Content preview
        String content = message.getContent() != null ? message.getContent() : "";
        String preview = content.length() > 80 ? content.substring(0, 80) + "..." : content;
        bodyContainer.add(createIconRow(VaadinIcon.TEXT_INPUT, I18n.t("message.card.preview"), nz(preview)));
    }

    private String buildTargetsSummary() {
        List<String> profiles = message.getTargetProfiles() != null
                ? message.getTargetProfiles() : Collections.emptyList();
        List<String> levels = message.getTargetLevels() != null
                ? message.getTargetLevels() : Collections.emptyList();
        List<String> classes = message.getTargetClasses() != null
                ? message.getTargetClasses() : Collections.emptyList();

        StringBuilder sb = new StringBuilder();
        if (!profiles.isEmpty()) sb.append(String.join(", ", profiles));
        if (!levels.isEmpty()) {
            if (sb.length() > 0) sb.append(" / ");
            sb.append(String.join(", ", levels));
        }
        if (!classes.isEmpty()) {
            if (sb.length() > 0) sb.append(" / ");
            sb.append(String.join(", ", classes));
        }
        return sb.length() == 0 ? "-" : sb.toString();
    }

    private HorizontalLayout buildReadRateRow() {
        double rate = message.getReadRate();

        HorizontalLayout progressRow = new HorizontalLayout();
        progressRow.setAlignItems(FlexComponent.Alignment.CENTER);
        progressRow.setSpacing(true);
        progressRow.setWidthFull();
        progressRow.addClassName("meta-row");

        Icon progressIcon = VaadinIcon.CHART_LINE.create();
        progressIcon.addClassName("card__row-icon");

        Span progressLabel = new Span(I18n.t("message.card.readRate") + ":");
        progressLabel.addClassName(LumoUtility.FontWeight.SEMIBOLD);
        progressLabel.addClassName(LumoUtility.FontSize.XSMALL);
        progressLabel.addClassName("card__row-label");

        ProgressBar progressBar = new ProgressBar();
        progressBar.setValue(rate / 100.0);
        progressBar.setWidth("100px");
        progressBar.addClassName("progress-bar-small");

        Span progressValue = new Span(String.format("%.0f%% (%d/%d)",
                rate, message.getReadCount(), message.getTotalRecipients()));
        progressValue.addClassName(LumoUtility.FontSize.XSMALL);
        progressValue.addClassName(LumoUtility.FontWeight.SEMIBOLD);

        progressRow.add(progressIcon, progressLabel, progressBar, progressValue);
        return progressRow;
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.addClassName("card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName(LumoUtility.FontWeight.SEMIBOLD);
        labelSpan.addClassName(LumoUtility.FontSize.XSMALL);
        labelSpan.addClassName("card__row-label");

        Span valueSpan = new Span(value != null ? value : "");
        valueSpan.addClassName(LumoUtility.FontSize.XSMALL);
        valueSpan.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }
}