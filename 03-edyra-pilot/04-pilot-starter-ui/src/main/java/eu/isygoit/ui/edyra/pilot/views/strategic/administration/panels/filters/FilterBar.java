package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.filters;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ItemLabelGenerator;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.i18n.I18n;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Jira-style filter bar rendered as a card.
 * <p>
 * Layout:
 * <pre>
 *   ┌─ card ──────────────────────────────────────────────────────┐
 *   │                          ( ⌃ )                              │  ← collapse handle, top-center
 *   │  ⚙ Filters                                                  │  ← header
 *   │  ─────────────────────────────────────────────────────────  │
 *   │  [ Group ▾ ]   [ Cycle ▾ ]   [ Status ▾ ]                   │  ← controls
 *   │  ─────────────────────────────────────────────────────────  │
 *   │  ACTIVE   [Group: Primary ✕] [Status: Active ✕]   Clear all │  ← chips + link-style clear
 *   └─────────────────────────────────────────────────────────────┘
 * </pre>
 * The chips row hides itself entirely when no filter is set, so a card with
 * no active filters stays compact.
 * <p>
 * The controls + chips block lives in a {@code .filter-card__body} wrapper
 * that can be collapsed. The toggle is absolutely positioned at the top
 * center of the card, straddling the top edge like a pill-shaped handle,
 * so the header keeps its left-aligned icon + title and nothing competes
 * for horizontal space. Collapsing hides the body only — the header, and
 * therefore the way back, stays put.
 * <p>
 * Layout, shadows, radii, and hover states all live in the {@code _filter}
 * SCSS partial. This class only emits structure.
 * <p>
 * A panel only declares its filters; the bar takes care of chips, the
 * "clear all" link, collapsing, and batching the resulting refresh into
 * one call.
 */
public class FilterBar extends Div {

    private final Div controls = new Div();
    private final Div chipsRow = new Div();
    private final Div chipsList = new Div();
    private final Div body = new Div();
    private final Button collapseToggle;
    private final Button clearAllButton;
    private final List<FilterRegistration<?>> registrations = new ArrayList<>();

    private Runnable onRefresh = () -> {
    };
    private boolean suppressRefresh = false;
    private boolean collapsed = false;

    public FilterBar() {
        this(true);
    }

    /**
     * @param startCollapsed when {@code true}, the bar renders with its
     *                       controls and chips already hidden
     */
    public FilterBar(boolean startCollapsed) {
        addClassName("filter-card");

        // ---- collapse handle (top-center, absolutely positioned) ----
        collapseToggle = new Button();
        collapseToggle.setIcon(VaadinIcon.CHEVRON_UP.create());
        collapseToggle.addThemeVariants(
                ButtonVariant.LUMO_TERTIARY_INLINE,
                ButtonVariant.LUMO_SMALL);
        collapseToggle.addClassName("filter-card__collapse");
        collapseToggle.getElement().setAttribute("aria-expanded", "true");
        collapseToggle.getElement().setAttribute("aria-label",
                I18n.t("common.filter.collapse"));
        collapseToggle.addClickListener(e -> toggleCollapsed());

        // ---- header (icon + title, left-aligned) --------------------
        Div header = new Div();
        header.addClassName("filter-card__header");

        Icon filterIcon = VaadinIcon.FILTER.create();
        filterIcon.addClassName("filter-card__icon");

        Span title = new Span(I18n.t("common.filter.title"));
        title.addClassName("filter-card__title");

        header.add(filterIcon, title);

        // ---- body (controls + chips, hidden when collapsed) --------
        controls.addClassName("filter-card__controls");

        chipsRow.addClassName("filter-card__chips");
        chipsRow.setVisible(false);

        Span chipsLabel = new Span(I18n.t("common.filter.active"));
        chipsLabel.addClassName("filter-card__chips-label");

        chipsList.addClassName("filter-card__chips-list");

        // Jira-style "Clear all" — rendered as a text link.
        // Theme variants provide the semantic "low-emphasis" role;
        // the SCSS partial strips the chrome so it reads as a link.
        clearAllButton = new Button(I18n.t("common.filter.clear"));
        clearAllButton.addThemeVariants(
                ButtonVariant.LUMO_TERTIARY_INLINE,
                ButtonVariant.LUMO_SMALL);
        clearAllButton.addClassName("filter-card__clear");
        clearAllButton.addClickListener(e -> clearAll());

        chipsRow.add(chipsLabel, chipsList, clearAllButton);

        body.addClassName("filter-card__body");
        body.add(controls, chipsRow);

        // Order matters visually only for the in-flow items; the handle
        // is positioned absolutely so it can be added first.
        add(collapseToggle, header, body);

        if (startCollapsed) {
            setCollapsed(true);
        }
    }

    // ==============================================================
    // Public API
    // ==============================================================

    private static String translateStatus(String prefix, StatusFilter status) {
        return switch (status) {
            case ALL -> I18n.t(prefix + ".all");
            case ACTIVE -> I18n.t(prefix + ".active");
            case INACTIVE -> I18n.t(prefix + ".inactive");
        };
    }

    public void setOnRefresh(Runnable onRefresh) {
        this.onRefresh = onRefresh != null ? onRefresh : () -> {
        };
    }

    public boolean isCollapsed() {
        return collapsed;
    }

    /**
     * Collapses or expands the controls + chips block.
     */
    public void setCollapsed(boolean collapsed) {
        this.collapsed = collapsed;

        body.setVisible(!collapsed);

        collapseToggle.setIcon((collapsed
                ? VaadinIcon.CHEVRON_DOWN
                : VaadinIcon.CHEVRON_UP).create());
        collapseToggle.getElement().setAttribute("aria-expanded",
                String.valueOf(!collapsed));
        collapseToggle.getElement().setAttribute("aria-label",
                I18n.t(collapsed ? "common.filter.expand" : "common.filter.collapse"));

        setClassName("filter-card--collapsed", collapsed);
    }

    public void toggleCollapsed() {
        setCollapsed(!collapsed);
    }

    /**
     * Adds an enum-backed filter using {@link Enum#name()} as the item label.
     */
    public <E extends Enum<E>> ComboBox<E> addEnumFilter(
            String labelKey, E[] values, Consumer<E> onChange) {
        return addEnumFilter(labelKey, values, Enum::name, onChange);
    }

    /**
     * Adds an enum-backed filter with a custom i18n label generator.
     */
    public <E extends Enum<E>> ComboBox<E> addEnumFilter(
            String labelKey, E[] values,
            ItemLabelGenerator<E> labelGenerator, Consumer<E> onChange) {
        ComboBox<E> combo = new ComboBox<>(I18n.t(labelKey));
        combo.setItems(values);
        register(combo, I18n.t(labelKey), labelGenerator, onChange,
                v -> v != null,
                null);
        return combo;
    }

    /**
     * Adds a nullable object filter (school year, level, free-text key, …).
     * <p>
     * The label generator is declared {@code Function<? super E, String>}
     * rather than {@code ItemLabelGenerator<E>} on purpose. With the latter,
     * a polymorphic label generator like {@link Function#identity()} or a
     * bare {@code s -> s} gives the compiler no way to pin {@code E} from
     * the arguments alone, and it falls back to {@code Object}; the consumer
     * lambda then sees its parameter as the raw type variable {@code E} and
     * the assignment to a concrete field fails with
     * {@code Required: String, Provided: E}.
     * <p>
     * The wildcard gives inference the lower bound it needs: any function
     * that accepts {@code E} or one of its supertypes and returns
     * {@code String} satisfies the parameter, so callers can pass
     * {@code Function.identity()}, {@code String::valueOf},
     * {@code s -> s}, or a concrete method reference such as
     * {@code this::translateCycle} without a type witness or annotations.
     *
     * @param labelKey          i18n key for the filter's placeholder
     * @param allPlaceholderKey i18n key for the "no filter" placeholder
     * @param labelGenerator    maps an item to its display label
     * @param onChange          invoked on every value change; receives the
     *                          new selection (possibly {@code null} on clear)
     * @return the ComboBox, so callers can populate a dynamic item list later
     */
    public <E> ComboBox<E> addObjectFilter(
            String labelKey, String allPlaceholderKey,
            Function<? super E, String> labelGenerator, Consumer<E> onChange) {
        ComboBox<E> combo = new ComboBox<>(I18n.t(labelKey));
        combo.setPlaceholder(I18n.t(allPlaceholderKey));
        // Adapt the contravariant generator to the exact ItemLabelGenerator<E>
        // the ComboBox requires. labelGenerator::apply accepts any ? super E,
        // hence any E, and returns String — a valid ItemLabelGenerator<E>.
        ItemLabelGenerator<E> adapted = labelGenerator::apply;
        register(combo, I18n.t(labelKey), adapted, onChange,
                v -> v != null,
                null);
        return combo;
    }

    /**
     * Adds a {@link StatusFilter} whose labels come from {@code i18nPrefix.*}.
     */
    public ComboBox<StatusFilter> addStatusFilter(
            String i18nPrefix, Consumer<StatusFilter> onChange) {
        ComboBox<StatusFilter> combo = new ComboBox<>(I18n.t("common.filter.status"));
        combo.setItems(StatusFilter.values());
        combo.setValue(StatusFilter.ALL);
        register(combo, I18n.t("common.filter.status"),
                s -> translateStatus(i18nPrefix, s),
                v -> onChange.accept(v != null ? v : StatusFilter.ALL),
                v -> v != null && v != StatusFilter.ALL,
                StatusFilter.ALL);
        return combo;
    }

    /**
     * Registers an arbitrary custom control (e.g. a date range picker).
     */
    public void addControl(Component c) {
        controls.add(c);
    }

    // ==============================================================
    // Internals
    // ==============================================================

    /**
     * Clears every filter in one shot and triggers a single refresh.
     */
    public void clearAll() {
        suppressRefresh = true;
        try {
            for (FilterRegistration<?> reg : registrations) {
                reg.clear();
            }
            rebuildChips();
        } finally {
            suppressRefresh = false;
        }
        onRefresh.run();
    }

    private <T> void register(ComboBox<T> combo,
                              String label,
                              ItemLabelGenerator<T> generator,
                              Consumer<T> onChange,
                              Predicate<T> isActiveValue,
                              T clearedValue) {
        combo.setItemLabelGenerator(generator);
        combo.setClearButtonVisible(clearedValue == null);
        combo.addClassName("filter-select");

        FilterRegistration<T> reg = new FilterRegistration<>(
                combo, label, generator, isActiveValue, clearedValue);
        registrations.add(reg);

        combo.addValueChangeListener(e -> {
            onChange.accept(e.getValue());
            rebuildChips();
            if (!suppressRefresh) onRefresh.run();
        });

        controls.add(combo);
    }

    private void rebuildChips() {
        chipsList.removeAll();

        boolean any = false;
        for (FilterRegistration<?> reg : registrations) {
            if (reg.isActive()) {
                chipsList.add(reg.toChip(this::clearAll));
                any = true;
            }
        }
        chipsRow.setVisible(any);

        // Lets the SCSS hint "there are filters" while collapsed.
        setClassName("filter-card--has-active", any);
    }

    private static final class FilterRegistration<T> {
        final ComboBox<T> combo;
        final String label;
        final ItemLabelGenerator<T> labelGenerator;
        final Predicate<T> isActiveValue;
        final T clearedValue;

        FilterRegistration(ComboBox<T> combo,
                           String label,
                           ItemLabelGenerator<T> generator,
                           Predicate<T> isActiveValue,
                           T clearedValue) {
            this.combo = combo;
            this.label = label;
            this.labelGenerator = generator;
            this.isActiveValue = isActiveValue;
            this.clearedValue = clearedValue;
        }

        boolean isActive() {
            return isActiveValue.test(combo.getValue());
        }

        void clear() {
            combo.setValue(clearedValue);
        }

        FilterChip toChip(Runnable onClearAll) {
            T v = combo.getValue();
            String text = labelGenerator != null ? labelGenerator.apply(v) : String.valueOf(v);
            return new FilterChip(label, text, onClearAll);
        }
    }
}