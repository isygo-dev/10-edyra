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
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.enums.IEnumSchoolCycle;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.AdministrationView;

import java.util.List;
import java.util.Locale;

public class SchoolLevelCard extends BaseCard<AdministrationView, Void> {

    private final SchoolLevelDto level;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public SchoolLevelCard(AdministrationView parentView, SchoolLevelDto level, Runnable onRefresh) {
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
        boolean active = Boolean.TRUE.equals(level.getActive());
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
        String iconName = level.getIcon();
        VaadinIcon vaadinIcon = null;
        if (iconName != null && !iconName.isBlank()) {
            try {
                vaadinIcon = VaadinIcon.valueOf(iconName);
            } catch (IllegalArgumentException ignored) {
                // Unknown icon name — fall through to the default
            }
        }
        if (vaadinIcon == null) {
            vaadinIcon = VaadinIcon.ACADEMY_CAP;   // sensible default for a school level
        }
        Icon icon = vaadinIcon.create();
        icon.addClassName("card__title-icon");
        icon.getElement().setAttribute("title",
                iconName != null && !iconName.isBlank()
                        ? I18n.t("school.level.field.icon") + ": " + iconName.toLowerCase(Locale.ROOT).replace('_', ' ')
                        : I18n.t("school.level.field.icon"));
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
                level.getActive(),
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
        String ageRange = buildAgeRange();
        if (ageRange != null) {
            bodyContainer.add(createInfoRow(
                    VaadinIcon.USER,
                    I18n.t("school.level.field.ageRange"),
                    ageRange
            ));
        }

        // Capacity — only shown when defined
        if (level.getCapacity() != null) {
            bodyContainer.add(createInfoRow(
                    VaadinIcon.GROUP,
                    I18n.t("school.level.field.capacity"),
                    String.valueOf(level.getCapacity())
            ));
        }

        // Order
        if (level.getOrderIndex() != null) {
            bodyContainer.add(createInfoRow(
                    VaadinIcon.SORT,
                    I18n.t("school.level.field.order"),
                    String.valueOf(level.getOrderIndex())
            ));
        }

        // File count
        bodyContainer.add(createInfoRow(
                VaadinIcon.FILE,
                I18n.t("school.level.files"),
                String.valueOf(getFileCount())
        ));
    }

    // ------------------------------------------------------------------
    // Compact value builders
    // ------------------------------------------------------------------

    /**
     * Compact cycle label: {@code "Compulsory — Middle school (11–15)"}.
     */
    private String buildCompactCycleLabel() {
        IEnumSchoolCycle.Types cycle = level.getCycle();
        if (cycle == null) return "-";

        String groupKey = "school.cycle.group." + cycle.group().name().toLowerCase(Locale.ROOT);
        String cycleKey = "school.cycle." + cycle.name().toLowerCase(Locale.ROOT);

        String groupLabel = I18n.t(groupKey);
        String cycleLabel = I18n.t(cycleKey);

        return groupLabel + " — " + cycleLabel + " (" + cycle.ageRange() + ")";
    }

    /**
     * Compact age range: {@code "6–11"} or {@code "18+"}.
     */
    private String buildAgeRange() {
        Integer min = level.getMinAge();
        Integer max = level.getMaxAge();
        if (min == null && max == null) return null;
        if (min == null) return "–" + max;
        if (max == null) return min + "+";
        return min + "–" + max;
    }

    private int getFileCount() {
        return level.getAdditionalFiles() != null ? level.getAdditionalFiles().size() : 0;
    }

    // ------------------------------------------------------------------
    // Reusable bits
    // ------------------------------------------------------------------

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
        valueSpan.getElement().setAttribute("title", value);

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