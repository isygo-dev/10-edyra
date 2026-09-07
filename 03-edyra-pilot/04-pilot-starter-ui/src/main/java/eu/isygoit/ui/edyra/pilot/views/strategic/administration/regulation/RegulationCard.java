package eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;

import java.util.List;

public class RegulationCard extends BaseCard<AdministrationView, Void> {

    private final RegulationDto regulation;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public RegulationCard(AdministrationView parentView, RegulationDto regulation, Runnable onRefresh) {
        super(parentView, null);
        this.regulation = regulation;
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
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("card__title-row");

        Span keySpan = buildTitleSpan(regulation.getKey(), regulation.getKey());
        keySpan.addClassName("card__title");

        Span categorySpan = new Span(regulation.getCategory());
        categorySpan.getStyle().set("font-size", "var(--lumo-font-size-xs)")
                .set("color", "var(--lumo-secondary-text-color)");

        String activeLabel = regulation.getActive() ? I18n.t("common.active") : I18n.t("common.inactive");
        Span activeChip = buildActiveChip(activeLabel, regulation.getActive());

        titleRow.add(keySpan, categorySpan, activeChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("regulation.details.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(regulation));

        Button editBtn = createEditButton(I18n.t("regulation.edit.tooltip"),
                () -> parentView.openRegulationUpdateDialog(regulation));
        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("regulation.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteRegulation(regulation));
        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        bodyContainer.add(createInfoRow(VaadinIcon.TEXT_LABEL, I18n.t("regulation.field.value"), regulation.getValue()));
        bodyContainer.add(createInfoRow(VaadinIcon.COMMENT, I18n.t("regulation.field.description"),
                regulation.getDescription() != null ? regulation.getDescription() : "-"));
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

        Span valueSpan = new Span(value);
        valueSpan.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    private Span buildActiveChip(String label, boolean active) {
        Span chip = new Span(label);
        chip.getElement().setAttribute("title", label);
        chip.addClassName("status-chip");
        chip.addClassName(active ? "status-chip--active" : "status-chip--inactive");
        return chip;
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}