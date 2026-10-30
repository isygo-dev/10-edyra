package eu.isygoit.ui.edyra.pilot.views.communication.recipientgroup;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.RecipientGroupMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;

import java.util.List;

/**
 * Card view of a {@link RecipientGroupMinDto}.
 *
 * <p>Header: code badge + name + {@code kind} / {@code scope} chips.
 * Body: kind / scope summary — the audience lists are not on the min DTO
 * (see {@link eu.isygoit.ui.edyra.pilot.views.communication.recipientgroup.dialog.RecipientGroupDetailsViewDialog}
 * for the full audience).
 */
public class RecipientGroupCard extends BaseCard<RecipientGroupView, Void> {

    private final RecipientGroupMinDto group;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public RecipientGroupCard(RecipientGroupView parentView,
                              RecipientGroupMinDto group,
                              Runnable onRefresh) {
        super(parentView, null);
        this.group = group;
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
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("card__title-row");

        String title = nz(group.getName());
        Span nameSpan = buildTitleSpan(title, title);
        nameSpan.addClassName("card__title");

        Span kindChip = group.getKind() != null
                ? PilotEnumTag.of(group.getKind(), "recipient.group.kind")
                : PilotEnumTag.ofLabel("-", "UNKNOWN");

        Span scopeChip = group.getScope() != null
                ? PilotEnumTag.of(group.getScope(), "recipient.group.scope")
                : PilotEnumTag.ofLabel("-", "UNKNOWN");

        titleRow.add(nameSpan, kindChip, scopeChip);
        titleRow.expand(nameSpan);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("recipient.group.details.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(group));

        Button editBtn = createEditButton(I18n.t("recipient.group.edit.tooltip"),
                () -> parentView.openUpdateDialog(group));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("recipient.group.delete.tooltip"));
        deleteBtn.addClickListener(e -> parentView.deleteRecipientGroup(group));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        bodyContainer.add(createInfoRow(VaadinIcon.TAG,
                I18n.t("recipient.group.field.kind"),
                group.getKind() != null
                        ? I18n.t("recipient.group.kind." + group.getKind().name()) : "-"));

        bodyContainer.add(createInfoRow(VaadinIcon.FILTER,
                I18n.t("recipient.group.field.scope"),
                group.getScope() != null
                        ? I18n.t("recipient.group.scope." + group.getScope().name()) : "-"));
    }

    private HorizontalLayout createInfoRow(VaadinIcon icon, String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.addClassName("card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName("card__row-label");

        Span valueSpan = new Span(value == null ? "-" : value);
        valueSpan.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    @Override
    protected void buildHeader() {
        super.buildHeader();
        if (group.getCode() != null && !group.getCode().isBlank()) {
            PilotCodeBadge.prepend(headerLeft, group.getCode());
        }
    }
}