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
 * <p>Header: code badge + name (only — the kind / scope chips that used to
 * sit next to the title duplicated the body rows and are gone).
 * Body: one line per {@code kind} / {@code scope}, each rendered as a
 * {@link PilotEnumTag} chip — so the two enum values are shown <b>once</b>,
 * on their own lines.
 *
 * <p>The full audience list (levels / classes / emails) is on the details
 * dialog; the min DTO does not carry it.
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

    /* ══════════════════════════════════════════════════════════════
     * Header — name only
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("card__title-row");

        String title = nz(group.getName());
        Span nameSpan = buildTitleSpan(title, title);
        nameSpan.addClassName("card__title");

        titleRow.add(nameSpan);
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

    /* ══════════════════════════════════════════════════════════════
     * Body — kind / scope, one tag per row
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        bodyContainer.add(createTagRow(VaadinIcon.TAG,
                I18n.t("recipient.group.field.kind"),
                group.getKind() != null
                        ? PilotEnumTag.of(group.getKind(), "recipient.group.kind")
                        : PilotEnumTag.ofLabel("-", "UNKNOWN")));

        bodyContainer.add(createTagRow(VaadinIcon.FILTER,
                I18n.t("recipient.group.field.scope"),
                group.getScope() != null
                        ? PilotEnumTag.of(group.getScope(), "recipient.group.scope")
                        : PilotEnumTag.ofLabel("-", "UNKNOWN")));
    }

    /**
     * Builds a {@code [icon] label: [tag]} row. The {@code tag} is placed as
     * the row's value; {@code expand(tag)} gives it the remaining width so
     * that a long tag never pushes the label off the card.
     */
    private HorizontalLayout createTagRow(VaadinIcon icon, String label, Component tag) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.addClassName("card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName("card__row-label");

        tag.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, tag);
        row.expand(tag);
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