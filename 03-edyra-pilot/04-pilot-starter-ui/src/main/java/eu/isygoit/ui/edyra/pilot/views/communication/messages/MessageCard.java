package eu.isygoit.ui.edyra.pilot.views.communication.messages;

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
import java.util.List;

public class MessageCard extends BaseCard<MessageView, Void> {

    private final MessageDto message;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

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

    @Override
    protected Component buildTitle() {
        HorizontalLayout header = new HorizontalLayout();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setSpacing(true);
        header.addClassName("card__title-row");

        Icon msgIcon = VaadinIcon.ENVELOPE.create();
        msgIcon.addClassName("message-icon");

        Span titleSpan = buildTitleSpan(message.getTitle(), message.getTitle());
        titleSpan.addClassName("card__title-text");

        // Priority badge
        String priorityKey = "message.priority." + message.getPriority().toLowerCase();
        Span priorityChip = buildStatusChip(I18n.t(priorityKey), message.getPriority());
        priorityChip.addClassName("priority-badge");
        if ("HIGH".equals(message.getPriority())) {
            priorityChip.getElement().getThemeList().add("badge error");
        } else if ("MEDIUM".equals(message.getPriority())) {
            priorityChip.getElement().getThemeList().add("badge warning");
        } else {
            priorityChip.getElement().getThemeList().add("badge contrast");
        }

        // Status badge
        String statusKey = "message.status." + message.getStatus().toLowerCase();
        Span statusChip = buildStatusChip(I18n.t(statusKey), message.getStatus());
        statusChip.addClassName("status-badge");

        header.add(msgIcon, titleSpan, priorityChip, statusChip);
        return header;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("message.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(message));

        // Only allow edit/delete for drafts or unsent messages? We'll allow always for simplicity.
        Button editBtn = createEditButton(I18n.t("message.card.edit.tooltip"), () -> parentView.openUpdateDialog(message));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("message.card.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteMessage(message));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Sender
        bodyContainer.add(createIconRow(VaadinIcon.USER, I18n.t("message.card.sender"), message.getSender()));

        // Send date
        String sendDate = message.getSendDate() != null ? message.getSendDate().format(dateFormatter) : "-";
        bodyContainer.add(createIconRow(VaadinIcon.CALENDAR, I18n.t("message.card.sendDate"), sendDate));

        // Type
        String typeKey = "message.type." + message.getType().toLowerCase();
        bodyContainer.add(createIconRow(VaadinIcon.TAG, I18n.t("message.card.type"), I18n.t(typeKey)));

        // Targets (summarized)
        String targets = message.getTargetProfiles().toString();
        if (!message.getTargetLevels().isEmpty()) {
            targets += " / " + String.join(", ", message.getTargetLevels());
        }
        if (!message.getTargetClasses().isEmpty()) {
            targets += " / " + String.join(", ", message.getTargetClasses());
        }
        bodyContainer.add(createIconRow(VaadinIcon.GROUP, I18n.t("message.card.targets"), targets));

        // Read rate (if sent)
        if ("SENT".equals(message.getStatus())) {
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

            Span progressValue = new Span(String.format("%.0f%% (%d/%d)", rate, message.getReadCount(), message.getTotalRecipients()));
            progressValue.addClassName(LumoUtility.FontSize.XSMALL);
            progressValue.addClassName(LumoUtility.FontWeight.SEMIBOLD);

            progressRow.add(progressIcon, progressLabel, progressBar, progressValue);
            bodyContainer.add(progressRow);
        }

        // Content preview (truncated)
        String preview = message.getContent();
        if (preview.length() > 80) {
            preview = preview.substring(0, 80) + "...";
        }
        bodyContainer.add(createIconRow(VaadinIcon.TEXT_INPUT, I18n.t("message.card.preview"), preview));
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

        Span valueSpan = new Span(value);
        valueSpan.addClassName(LumoUtility.FontSize.XSMALL);
        valueSpan.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}