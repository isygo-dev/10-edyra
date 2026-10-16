package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumSchoolCycle;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;

import java.util.List;

public class SchoolLevelCard extends BaseCard<AdministrationView, Void> {

    private final SchoolLevelMinDto level;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public SchoolLevelCard(AdministrationView parentView, SchoolLevelMinDto level, Runnable onRefresh) {
        super(parentView, null);
        this.level = level;
        this.onRefresh = onRefresh;

        bodyContainer.addClassName("card__body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    // ------------------------------------------------------------------
    // Title — icon + name + code chip + active chip
    // ------------------------------------------------------------------

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("card__title-row");

        // Level icon (from the entity), rendered before the name
        Icon levelIcon = buildLevelIcon();
        if (levelIcon != null) {
            titleRow.add(levelIcon);
        }

        // Name
        Span nameSpan = buildTitleSpan(level.getName(), level.getName());
        nameSpan.addClassName("card__title");

        // Code chip (compact, e.g. "COL")
        if (level.getCode() != null && !level.getCode().isBlank()) {
            Span codeChip = new Span(level.getCode());
            codeChip.addClassName("status-chip");
            codeChip.addClassName("status-chip--neutral");
            codeChip.getElement().setAttribute("title", I18n.t("school.level.field.code"));
            titleRow.add(nameSpan, codeChip);
        } else {
            titleRow.add(nameSpan);
        }

        // Active chip
        boolean active = level.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED;
        String activeLabel = active
                ? I18n.t("school.level.active")
                : I18n.t("school.level.inactive");
        Span activeChip = buildActiveChip(activeLabel, active);

        titleRow.add(activeChip);
        titleRow.expand(nameSpan);
        return titleRow;
    }

    /**
     * Builds the leading icon from the level's {@code icon} field.
     * <p>
     * The field stores a {@link VaadinIcon} constant name (e.g. {@code "SCHOOL"},
     * {@code "CHILD_CARE"}). If the name is missing or doesn't match a valid
     * constant, a neutral fallback is used so the title always keeps its layout.
     */
    private Icon buildLevelIcon() {
        VaadinIcon vaadinIcon = VaadinIcon.ACADEMY_CAP;
        Icon icon = vaadinIcon.create();
        icon.addClassName("card__title-icon");
        String cycleLabel = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.label(
                level.getCycle(), "school.cycle");
        icon.getElement().setAttribute("title", I18n.t("school.level.field.icon")
                + (level.getCycle() != null ? ": " + cycleLabel : ""));
        return icon;
    }

    // ------------------------------------------------------------------
    // Actions
    // ------------------------------------------------------------------

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("school.level.details.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(level));

        Button editBtn = createEditButton(I18n.t("school.level.edit.tooltip"),
                () -> parentView.openLevelUpdateDialog(level));

        Button toggleBtn = createToggleButton(
                level.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED,
                I18n.t("school.level.toggle.enable.tooltip"),
                I18n.t("school.level.toggle.disable.tooltip"),
                () -> parentView.toggleActiveSchoolLevel(level)
        );

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("school.level.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteLevel(level));

        return List.of(detailsBtn, editBtn, toggleBtn, deleteBtn);
    }

    // ------------------------------------------------------------------
    // Body — key data
    // ------------------------------------------------------------------

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Cycle — compact group → cycle label with age range
        bodyContainer.add(createInfoRow(
                VaadinIcon.SITEMAP,
                I18n.t("school.level.field.cycle"),
                buildCompactCycleLabel()
        ));

        // Age range — compact, only shown when defined
        // Order
        if (level.getOrderIndex() != null) {
            bodyContainer.add(createInfoRow(
                    VaadinIcon.SORT,
                    I18n.t("school.level.field.order"),
                    String.valueOf(level.getOrderIndex())
            ));
        }

    }

    // ------------------------------------------------------------------
    // Compact value builders
    // ------------------------------------------------------------------

    /**
     * Compact cycle label: {@code "Compulsory — Middle school (11–15)"}.
     */
    private Component buildCompactCycleLabel() {
        IEnumSchoolCycle.Types cycle = level.getCycle();
        if (cycle == null) {
            return eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel("-", "UNKNOWN");
        }
        HorizontalLayout values = new HorizontalLayout(
                eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                        cycle.group(), "school.cycle.group"),
                eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(cycle, "school.cycle"),
                new Span("(" + cycle.ageRange() + ")"));
        values.setAlignItems(FlexComponent.Alignment.CENTER);
        values.setSpacing(true);
        return values;
    }

    // ------------------------------------------------------------------
    // Reusable bits
    // ------------------------------------------------------------------

    private HorizontalLayout createInfoRow(VaadinIcon icon, String label, String value) {
        return createInfoRow(icon, label, new Span(value));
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

    private Span buildActiveChip(String label, boolean active) {
        return eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel(
                label, active ? "ACTIVE" : "INACTIVE");
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }

    /**
     * Business code as the primary line of the card, with a copy button.
     */
    @Override
    protected void buildHeader() {
        super.buildHeader();
        eu.isygoit.ui.edyra.pilot.views.common.PilotCodeBadge.prepend(headerLeft, level.getCode());
    }
}
