package eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation;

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
import eu.isygoit.dto.data.RegulationMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RegulationCard extends BaseCard<AdministrationView, Void> {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final RegulationMinDto regulation;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public RegulationCard(AdministrationView parentView,
                          RegulationMinDto regulation,
                          Runnable onRefresh) {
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

        Span keySpan = buildTitleSpan(safeText(regulation.getKey()), regulation.getKey());
        keySpan.addClassName("card__title");

        Span categorySpan = new Span(safeText(enumName(regulation.getCategory())));
        categorySpan.getStyle()
                .set("font-size", "var(--lumo-font-size-xs)")
                .set("color", "var(--lumo-secondary-text-color)");

        Span modeChip = buildModeChip(regulation);

        String activeLabel = Boolean.TRUE.equals(regulation.getActive())
                ? I18n.t("common.active")
                : I18n.t("common.inactive");
        Span activeChip = buildActiveChip(activeLabel, Boolean.TRUE.equals(regulation.getActive()));

        titleRow.add(keySpan, categorySpan, modeChip, activeChip);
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

        // Value type (INTEGER, BOOLEAN, JSON…)
        bodyContainer.add(createInfoRow(
                VaadinIcon.TEXT_LABEL,
                I18n.t("regulation.field.valueType"),
                safeText(enumName(regulation.getValueType()))));

        // Scope (TYPE + optional ref)
        bodyContainer.add(createInfoRow(
                VaadinIcon.CROSSHAIRS,
                I18n.t("regulation.field.scope"),
                buildScopeLabel()));

        // Effective window
        bodyContainer.add(createInfoRow(
                VaadinIcon.CALENDAR,
                I18n.t("regulation.field.effective"),
                buildEffectiveLabel()));

        // Description
        bodyContainer.add(createInfoRow(
                VaadinIcon.COMMENT,
                I18n.t("regulation.field.description"),
                regulation.getDescription() != null && !regulation.getDescription().isBlank()
                        ? regulation.getDescription()
                        : "-"));
    }

    // ==================================================================
    // Helpers
    // ==================================================================

    private Span buildModeChip(RegulationMinDto r) {
        Span chip = new Span(safeText(enumName(r.getMode())));
        chip.addClassName("status-chip");
        boolean script = r.getMode() != null && "SCRIPT".equals(r.getMode().name());
        chip.addClassName(script ? "status-chip--script" : "status-chip--value");
        return chip;
    }

    private Span buildActiveChip(String label, boolean active) {
        Span chip = new Span(label);
        chip.getElement().setAttribute("title", label);
        chip.addClassName("status-chip");
        chip.addClassName(active ? "status-chip--active" : "status-chip--inactive");
        return chip;
    }

    private String buildScopeLabel() {
        String type = safeText(enumName(regulation.getScopeType()));
        String ref  = regulation.getScopeRef();
        return (ref != null && !ref.isBlank()) ? type + " · " + ref : type;
    }

    private String buildEffectiveLabel() {
        LocalDate from = regulation.getEffectiveFrom();
        LocalDate to   = regulation.getEffectiveTo();
        if (from == null && to == null) return I18n.t("regulation.field.effective.always");
        StringBuilder sb = new StringBuilder();
        sb.append(from != null ? from.format(DATE_FMT) : "…");
        sb.append(" → ");
        sb.append(to != null ? to.format(DATE_FMT) : "∞");
        return sb.toString();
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

        Span valueSpan = new Span(safeText(value));
        valueSpan.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    private static String enumName(Enum<?> e) {
        return e == null ? null : e.name();
    }

    private static String safeText(String value) {
        return value != null && !value.isBlank() ? value : "-";
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }
}