package eu.isygoit.ui.edyra.pilot.views.strategy.administration.annex;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.AnnexDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.AdministrationView;

import java.util.List;

/**
 * Card view of an {@link AnnexDto}.
 *
 * <p>Every DTO field is shown except {@code tenant} (technical) and
 * {@code description} (too long / informational — see the details dialog).
 * The header badge carries {@code tableCode}, the title shows the
 * (translated) display text, and the language chip sits next to it.
 * Body rows list {@code value}, {@code reference} and {@code annexOrder}.
 */
public class AnnexCard extends BaseCard<AdministrationView, Void> {

    private final AnnexDto annex;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public AnnexCard(AdministrationView parentView, AnnexDto annex, Runnable onRefresh) {
        super(parentView, null);
        this.annex = annex;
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

        String title = displayTitle(annex);
        Span nameSpan = buildTitleSpan(title, title);
        nameSpan.addClassName("card__title");

        Span languageChip = annex.getLanguage() != null
                ? PilotEnumTag.of(annex.getLanguage(), "language")
                : PilotEnumTag.ofLabel("-", "UNKNOWN");

        titleRow.add(nameSpan, languageChip);
        titleRow.expand(nameSpan);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("annex.details.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openAnnexDetailsDialog(annex));

        Button editBtn = createEditButton(I18n.t("annex.edit.tooltip"),
                () -> parentView.openAnnexUpdateDialog(annex));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("annex.delete.tooltip"));
        deleteBtn.addClickListener(e -> parentView.deleteAnnex(annex));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Value (the raw stored value / key for this language row)
        bodyContainer.add(createInfoRow(VaadinIcon.TEXT_INPUT,
                I18n.t("annex.field.value"), nz(annex.getValue())));

        // Reference (stable external code, when present)
        if (annex.getReference() != null && !annex.getReference().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.BOOKMARK,
                    I18n.t("annex.field.reference"), annex.getReference()));
        }

        // Order (when present)
        if (annex.getAnnexOrder() != null) {
            bodyContainer.add(createInfoRow(VaadinIcon.SORT,
                    I18n.t("annex.field.annex.order"), String.valueOf(annex.getAnnexOrder())));
        }

        // NOTE: description and tenant are intentionally not shown here — see
        // the details dialog for the full record.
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
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }

    @Override
    protected void buildHeader() {
        super.buildHeader();
        if (annex.getTableCode() != null && !annex.getTableCode().isBlank()) {
            PilotCodeBadge.prepend(headerLeft, annex.getTableCode());
        }
    }

    /**
     * Title chain: {@code translated} first (the human-readable display), then
     * {@code value} as a fallback, then {@code tableCode} as a last resort.
     */
    private static String displayTitle(AnnexDto a) {
        if (a == null) return "-";
        String translated = a.getTranslated();
        if (translated != null && !translated.isBlank()) {
            return translated;
        }
        String value = a.getValue() != null ? a.getValue() : "";
        if (!value.isBlank()) {
            return value.length() > 60 ? value.substring(0, 57) + "…" : value;
        }
        return a.getTableCode() != null ? a.getTableCode() : "-";
    }
}