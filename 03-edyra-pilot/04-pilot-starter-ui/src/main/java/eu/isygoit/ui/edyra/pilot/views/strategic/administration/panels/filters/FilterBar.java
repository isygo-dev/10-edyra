package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.filters;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ItemLabelGenerator;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.i18n.I18n;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Composable filter bar.
 * <p>
 * Layout (all widths/gaps owned by {@code .filter-bar*} in the stylesheet):
 * <pre>
 *   ┌ controls ──────────────────────────────────────────────┐
 *   │ [ Filter 1 ]  [ Filter 2 ]  [ Status ]                 │
 *   ├ chips (auto-hidden when empty) ────────────────────────┤
 *   │ ⚙ Status: Active ✕   Type: Final ✕        Clear all   │
 *   └────────────────────────────────────────────────────────┘
 * </pre>
 * A panel only declares its filters here; the bar takes care of chips,
 * the "clear all" button, and batching the resulting refresh into one call.
 */
public class FilterBar extends VerticalLayout {

    private final HorizontalLayout controls = new HorizontalLayout();
    private final HorizontalLayout chipsRow = new HorizontalLayout();
    private final Button clearAllButton;
    private final List<FilterRegistration<?>> registrations = new ArrayList<>();

    private Runnable onRefresh = () -> {};
    private boolean suppressRefresh = false;

    public FilterBar() {
        setPadding(false);
        setSpacing(false);
        setWidthFull();
        addClassName("filter-bar");

        controls.setPadding(false);
        controls.setSpacing(false);
        controls.setAlignItems(Alignment.END);
        controls.setWrap(true);
        controls.addClassName("filter-bar__controls");

        chipsRow.setPadding(false);
        chipsRow.setSpacing(false);
        chipsRow.setAlignItems(Alignment.CENTER);
        chipsRow.addClassName("filter-bar__chips");
        chipsRow.setVisible(false);

        clearAllButton = new Button(I18n.t("common.filter.clear"), VaadinIcon.CLOSE_SMALL.create());
        clearAllButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
        clearAllButton.addClassName("filter-bar__clear");
        clearAllButton.addClickListener(e -> clearAll());

        add(controls, chipsRow);
    }

    // ==============================================================
    // Public API
    // ==============================================================

    public void setOnRefresh(Runnable onRefresh) {
        this.onRefresh = onRefresh != null ? onRefresh : () -> {};
    }

    /** Adds an enum-backed filter using {@link Enum#name()} as the item label. */
    public <E extends Enum<E>> ComboBox<E> addEnumFilter(
            String labelKey, E[] values, Consumer<E> onChange) {
        return addEnumFilter(labelKey, values, Enum::name, onChange);
    }

    /** Adds an enum-backed filter with a custom i18n label generator. */
    public <E extends Enum<E>> ComboBox<E> addEnumFilter(
            String labelKey, E[] values,
            ItemLabelGenerator<E> labelGenerator, Consumer<E> onChange) {
        ComboBox<E> combo = new ComboBox<>(I18n.t(labelKey));
        combo.setItems(values);
        register(combo, I18n.t(labelKey), labelGenerator, onChange,
                v -> v != null,        // any selected value counts as active
                null);                 // cleared = null
        return combo;
    }

    /** Adds a nullable object filter (school year, level, etc.). */
    public <E> ComboBox<E> addObjectFilter(
            String labelKey, String allPlaceholderKey,
            ItemLabelGenerator<E> labelGenerator, Consumer<E> onChange) {
        ComboBox<E> combo = new ComboBox<>(I18n.t(labelKey));
        combo.setPlaceholder(I18n.t(allPlaceholderKey));
        register(combo, I18n.t(labelKey), labelGenerator, onChange,
                v -> v != null,
                null);
        return combo;
    }

    /** Adds a {@link StatusFilter} whose labels come from {@code i18nPrefix.*}. */
    public ComboBox<StatusFilter> addStatusFilter(String i18nPrefix, Consumer<StatusFilter> onChange) {
        ComboBox<StatusFilter> combo = new ComboBox<>(I18n.t("common.filter.status"));
        combo.setItems(StatusFilter.values());
        combo.setValue(StatusFilter.ALL);
        register(combo, I18n.t("common.filter.status"),
                s -> translateStatus(i18nPrefix, s),
                v -> onChange.accept(v != null ? v : StatusFilter.ALL),
                v -> v != null && v != StatusFilter.ALL,  // ALL is "not filtering"
                StatusFilter.ALL);                        // cleared = ALL
        return combo;
    }

    /** Registers an arbitrary custom control (e.g. a date range picker). */
    public void addControl(Component c) {
        controls.add(c);
    }

    /** Clears every filter in one shot and triggers a single refresh. */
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

    // ==============================================================
    // Internals
    // ==============================================================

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
        chipsRow.removeAll();

        Icon icon = VaadinIcon.FILTER.create();
        icon.addClassName("filter-bar__chips-icon");
        chipsRow.add(icon);

        boolean any = false;
        for (FilterRegistration<?> reg : registrations) {
            if (reg.isActive()) {
                chipsRow.add(reg.toChip(this::clearAll));
                any = true;
            }
        }
        if (any) {
            chipsRow.add(clearAllButton);
        }
        chipsRow.setVisible(any);
    }

    private static String translateStatus(String prefix, StatusFilter status) {
        return switch (status) {
            case ALL      -> I18n.t(prefix + ".all");
            case ACTIVE   -> I18n.t(prefix + ".active");
            case INACTIVE -> I18n.t(prefix + ".inactive");
        };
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