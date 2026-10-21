package eu.isygoit.ui.edyra.pilot.views.strategy.administration.regulation;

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
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.AdministrationView;

import java.time.LocalDate;
import java.util.List;

public class RegulationCard extends BaseCard<AdministrationView, Void> {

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

    private static String safeText(String value) {
        return value != null && !value.isBlank() ? value : "-";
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

        Span categorySpan = regulation.getCategory() != null
                ? eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                regulation.getCategory(), "regulation.category")
                : eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel("-", "UNKNOWN");

        Span modeChip = buildModeChip(regulation);

        String activeLabel = regulation.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED
                ? I18n.t("common.active")
                : I18n.t("common.inactive");
        Span activeChip = buildActiveChip(activeLabel, regulation.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED);

        titleRow.add(keySpan, categorySpan, modeChip, activeChip);
        return titleRow;
    }

    // ==================================================================
    // Helpers
    // ==================================================================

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
                regulation.getValueType() != null
                        ? eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                        regulation.getValueType(), "regulation.valueType")
                        : eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel("-", "UNKNOWN")));

        // Scope (TYPE + optional ref)
        bodyContainer.add(createInfoRow(
                VaadinIcon.CROSSHAIRS,
                I18n.t("regulation.field.scope"),
                buildScopeValue()));

        // Effective window
        bodyContainer.add(createInfoRow(
                VaadinIcon.CALENDAR,
                I18n.t("regulation.field.effective"),
                buildEffectiveLabel()));

    }

    private Span buildModeChip(RegulationMinDto r) {
        return eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofOrUnknown(
                r.getMode(), "regulation.mode");
    }

    private Span buildActiveChip(String label, boolean active) {
        return eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel(
                label, active ? "ACTIVE" : "INACTIVE");
    }

    private Component buildScopeValue() {
        Span type = regulation.getScopeType() != null
                ? eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                regulation.getScopeType(), "regulation.scopeType")
                : eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel("-", "UNKNOWN");
        String ref = regulation.getScopeRef();
        if (ref == null || ref.isBlank()) {
            return type;
        }
        HorizontalLayout scope = new HorizontalLayout(type, new Span("· " + ref));
        scope.setAlignItems(FlexComponent.Alignment.CENTER);
        scope.setSpacing(true);
        return scope;
    }

    private String buildEffectiveLabel() {
        LocalDate from = regulation.getEffectiveFrom();
        LocalDate to = regulation.getEffectiveTo();
        if (from == null && to == null) return I18n.t("regulation.field.effective.always");
        StringBuilder sb = new StringBuilder();
        sb.append(from != null ? BidiLtr.wrap(LocaleAwareDateFormat.format(from)) : "…");
        sb.append(" → ");
        sb.append(to != null ? BidiLtr.wrap(LocaleAwareDateFormat.format(to)) : "∞");
        return sb.toString();
    }

    private HorizontalLayout createInfoRow(VaadinIcon icon, String label, String value) {
        return createInfoRow(icon, label, new Span(safeText(value)));
    }

    private HorizontalLayout createInfoRow(VaadinIcon icon, String label, Component value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.addClassName("card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName("card__row-label");

        value.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, value);
        row.expand(value);
        return row;
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }

    /**
     * Business code as the primary line of the card, with a copy button.
     */
    @Override
    protected void buildHeader() {
        super.buildHeader();
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, regulation.getCode());
    }
}
