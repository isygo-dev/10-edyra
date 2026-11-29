package eu.isygoit.ui.edyra.studio.views.communication.recipientgroup;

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
import eu.isygoit.ui.common.card.BaseCodeAssignableCard;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

import java.util.List;

/**
 * Card view of a {@link RecipientGroupMinDto}.
 *
 * <p><b>Header</b> — code badge + name.
 *
 * <p><b>Body</b> — a shared {@code .wams-card__facts-grid} lays out
 * {@code [icon] [label:] [tag]} as three columns. Because all facts
 * contribute their cells to the <b>same grid container</b>, the label column
 * sizes itself to the widest label across all rows and the tag column starts
 * at exactly the same x-position on every row.
 *
 * <p>Facts: <b>kind</b>, <b>scope</b>, and — for LEVEL / CLASS scopes — the
 * <b>school year</b> the group is pinned to. The school year is shown by its
 * <b>display name</b> (resolved through
 * {@link RecipientGroupView#schoolYearName(String)}), falling back to the raw
 * code when the year is not in the catalogue. The full audience list
 * (levels / classes / emails) is on the details dialog; the min DTO does not
 * carry it.
 */
public class RecipientGroupCard extends BaseCodeAssignableCard<RecipientGroupView, Void, RecipientGroupMinDto> {

    private final RecipientGroupMinDto group;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public RecipientGroupCard(RecipientGroupView parentView,
                              RecipientGroupMinDto group,
                              Runnable onRefresh) {
        super(parentView, null, group);
        this.group = group;
        this.onRefresh = onRefresh;

        bodyContainer.addClassName("card__body");
        add(bodyContainer);
        initCard();
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    /* ══════════════════════════════════════════════════════════════
     * Header — name only
     * ══════════════════════════════════════════════════════════════ */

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

        Button deleteBtn = createDeleteButton(I18n.t("recipient.group.delete.tooltip"),
                () -> parentView.deleteRecipientGroup(group));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    /* ══════════════════════════════════════════════════════════════
     * Body — one grid, tags aligned across rows
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        VerticalLayout facts = new VerticalLayout();
        facts.setPadding(false);
        facts.setSpacing(false);
        facts.setWidthFull();
        facts.addClassName("wams-card__facts-grid");

        addFactCells(facts, VaadinIcon.TAG,
                I18n.t("recipient.group.field.kind"),
                group.getKind() != null
                        ? StudioEnumTag.of(group.getKind(), "recipient.group.kind")
                        : StudioEnumTag.ofLabel("-", "UNKNOWN"));

        addFactCells(facts, VaadinIcon.FILTER,
                I18n.t("recipient.group.field.scope"),
                group.getScope() != null
                        ? StudioEnumTag.of(group.getScope(), "recipient.group.scope")
                        : StudioEnumTag.ofLabel("-", "UNKNOWN"));

        // School year is part of the targeting for LEVEL and CLASS scopes.
        // Show its display name (resolved by the view), falling back to the
        // raw code when the year is not in the catalogue.
        if (group.getSchoolYear() != null && !group.getSchoolYear().isBlank()) {
            String yearName = parentView.schoolYearName(group.getSchoolYear());
            addFactCells(facts, VaadinIcon.CALENDAR,
                    I18n.t("recipient.group.field.school.year"),
                    new Span(nz(yearName)));
        }

        bodyContainer.add(facts);
    }

    /**
     * Appends one fact row's three cells ({@code [icon] [label:] [value]})
     * to the shared grid container. The container owns the column layout,
     * so the value column lines up across all rows automatically.
     */
    private void addFactCells(VerticalLayout facts, VaadinIcon icon, String label, Component value) {
        Icon iconComponent = icon.create();
        iconComponent.addClassName("wams-card__fact-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName("wams-card__fact-label");

        value.addClassName("wams-card__fact-value");

        facts.add(iconComponent, labelSpan, value);
    }

    @Override
    protected String codeOf(RecipientGroupMinDto object) {
        return object.getCode();
    }
}