package eu.isygoit.ui.edyra.studio.views.communication.messages;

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
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.MessageMinDto;
import eu.isygoit.enums.IEnumMessageStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;

import java.util.ArrayList;
import java.util.List;

/**
 * Card view of a {@link MessageMinDto}.
 *
 * <p>Header: envelope icon + <b>code chip</b> + title + priority badge + status badge.
 * The code sits at the top of the card, right after the leading icon — the same
 * slot {@code StudentCard} uses to surface the student code, so the two card
 * types stay visually aligned.
 *
 * <p>Body: sender, send date, type. The sender is resolved by the parent view
 * ({@link MessageView#senderName(String)}) so the card always shows
 * {@code firstName lastName (CODE)} even though the DTO stores the code.
 */
public class MessageCard extends BaseCard<MessageView, Void> {

    private final MessageMinDto message;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public MessageCard(MessageView parentView, MessageMinDto message, Runnable onRefresh) {
        super(parentView, null);
        this.message = message;
        this.onRefresh = onRefresh;
        bodyContainer.addClassName("card__body");
        add(bodyContainer);
        initCard();
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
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

        // Code chip at the top of the card — same slot as StudentCard (code
        // next to the leading icon, before the title).
        Span codeSpan = new Span(nz(message.getCode()));
        codeSpan.addClassName("card__code");

        Span titleSpan = buildTitleSpan(nz(message.getTitle()), nz(message.getTitle()));
        titleSpan.addClassName("card__title-text");

        Span priorityChip = eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag.of(
                message.getPriority(), "message.priority");
        priorityChip.addClassName("priority-badge");

        Span statusChip = eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag.of(
                message.getStatus(), "message.status");
        statusChip.addClassName("status-badge");

        // shown at the left of the footer, not in the title
        footerStatusTag = statusChip;
        header.add(msgIcon, codeSpan, titleSpan, priorityChip);
        return header;
    }

    @Override
    protected List<Button> buildActionButtons() {
        List<Button> buttons = new ArrayList<>();

        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("message.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(message));
        buttons.add(detailsBtn);

        if (message.getStatus() == IEnumMessageStatus.Types.READY) {
            Button sendEmailBtn = createIconButton(VaadinIcon.PAPERPLANE, I18n.t("message.card.sendEmail.tooltip"));
            sendEmailBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
            sendEmailBtn.addClickListener(e -> parentView.sendMessageEmail(message, onRefresh));
            buttons.add(sendEmailBtn);
        }

        Button editBtn = createEditButton(I18n.t("message.card.edit.tooltip"),
                () -> parentView.openUpdateDialog(message));
        buttons.add(editBtn);

        Button deleteBtn = createDeleteButton(I18n.t("message.card.delete.tooltip"),
                () -> parentView.deleteMessage(message));
        buttons.add(deleteBtn);

        return buttons;
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Sender — resolved via parentView so cards show firstName lastName (CODE).
        String senderDisplay = parentView.senderName(message.getSender());
        bodyContainer.add(createIconRow(VaadinIcon.USER, I18n.t("message.card.sender"),
                nz(senderDisplay)));

        String sendDate = message.getSendDate() != null
                ? BidiLtr.wrap(LocaleAwareDateFormat.format(message.getSendDate()))
                : "-";
        bodyContainer.add(createIconRow(VaadinIcon.CALENDAR, I18n.t("message.card.sendDate"), sendDate));

        bodyContainer.add(createIconRow(VaadinIcon.TAG, I18n.t("message.card.type"),
                eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag.of(
                        message.getType(), "message.type")));
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, String value) {
        return createIconRow(icon, label, new Span(value != null ? value : ""));
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, Component value) {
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

        value.addClassName(LumoUtility.FontSize.XSMALL);
        value.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, value);
        row.expand(value);
        return row;
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }
}