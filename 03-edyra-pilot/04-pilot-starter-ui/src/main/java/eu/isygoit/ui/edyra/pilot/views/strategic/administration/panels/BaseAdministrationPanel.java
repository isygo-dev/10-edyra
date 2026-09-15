package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.ItemLabelGenerator;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import eu.isygoit.i18n.I18n;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Generic panel for entity management (school years, levels, periods, regulations).
 * <p>
 * Provides a toolbar with search + optional extra filters, a card grid,
 * loading feedback, and a set of helpers shared by every admin panel:
 * <ul>
 *     <li>{@link StatusFilter} enum and {@link #buildStatusFilter} / {@link #applyStatusFilter} helpers</li>
 *     <li>{@link #buildEnumFilter} — nullable enum ComboBox with a clear button</li>
 *     <li>{@link #buildObjectFilter} — nullable non-enum ComboBox with a clear button</li>
 *     <li>{@link #buildFilterBar} — consistent bottom-aligned filter layout</li>
 *     <li>{@link #buildClearFiltersButton} — one-click reset without cascading refreshes</li>
 *     <li>{@link #triggerRefresh} / {@link #withSuppressedRefresh} — refresh batching</li>
 *     <li>{@link #isActive} — required for the status filter</li>
 * </ul>
 * <p>
 * <b>Responsive layout</b>: all widths are controlled by CSS, not by Java.
 * Never call {@code setWidth(...)} on toolbar children — it defeats the
 * flexbox shrink rules. The classes this panel emits are owned by:
 * <ul>
 *     <li>{@code .toolbar-*} / {@code .panel__filters} — {@code components/_toolbar.scss}</li>
 *     <li>{@code .panel__empty} / {@code .panel__loading} — {@code components/_panel.scss}</li>
 *     <li>{@code .cards-grid} — {@code layout/_layout.scss}</li>
 *     <li>{@code .admin-panel} / {@code .administration-toolbar} — {@code views/_administration.scss}</li>
 * </ul>
 *
 * @param <T> the DTO type
 */
public abstract class BaseAdministrationPanel<T> extends VerticalLayout {

    /** Common active/inactive filter used by all admin panels. */
    public enum StatusFilter { ALL, ACTIVE, INACTIVE }

    // ─── Layout ────────────────────────────────────────────────────
    protected final Div cardsContainer = new Div();
    protected final TextField searchField = new TextField();
    protected final ProgressBar loadingBar = new ProgressBar();
    protected final Button addButton;
    protected final Runnable onRefreshCallback;

    // ─── Data ──────────────────────────────────────────────────────
    public List<T> currentItems = new ArrayList<>();
    protected List<T> allItems = new ArrayList<>();

    // ─── Refresh batching ──────────────────────────────────────────
    /** When {@code true}, {@link #triggerRefresh()} becomes a no-op. */
    protected boolean suppressRefresh = false;

    // ==================================================================
    // Constructor
    // ==================================================================

    protected BaseAdministrationPanel(Runnable onRefreshCallback) {
        this.onRefreshCallback = onRefreshCallback;
        setPadding(false);
        setSpacing(false);
        setWidthFull();
        addClassName("admin-panel");

        // Search field — sizing is CSS-only (.toolbar-search); configured
        // before buildToolbar() so the toolbar receives a finished field.
        searchField.addClassName("toolbar-search");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(getSearchPlaceholder());
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterItems());

        // Add button — created before the toolbar, which references it
        addButton = new Button(getAddButtonLabel(), new Icon(VaadinIcon.PLUS_CIRCLE));
        addButton.addClassName("toolbar-add-btn");
        addButton.addClickListener(e -> openCreateDialog());

        add(buildToolbar());

        // Slim progress bar sits directly under the toolbar so the refresh
        // indicator is next to the control that triggered it.
        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidthFull();
        loadingBar.addClassName("panel__loading");
        add(loadingBar);

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        add(cardsContainer);
    }

    // ==================================================================
    // Toolbar
    // ==================================================================

    protected HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setSpacing(false);
        toolbar.setPadding(false);
        toolbar.setAlignItems(Alignment.END);
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");

        // ── Left cluster — search + optional filters ──────────────
        HorizontalLayout left = new HorizontalLayout();
        left.setAlignItems(Alignment.END);
        left.setSpacing(false);
        left.setPadding(false);
        left.addClassName("toolbar-left");
        left.add(searchField);

        Component extra = buildAdditionalFilters();
        if (extra != null) {
            left.add(extra);
        }

        // ── Right cluster — add button ────────────────────────────
        HorizontalLayout right = new HorizontalLayout(addButton);
        right.setAlignItems(Alignment.END);
        right.setSpacing(false);
        right.setPadding(false);
        right.addClassName("toolbar-right");

        toolbar.add(left, right);
        return toolbar;
    }

    /**
     * Hook for extra filter controls. Default: none.
     * <p>
     * Use {@link #buildFilterBar(Component...)} to assemble the returned
     * component so it inherits the shared styling and responsive behaviour.
     */
    protected Component buildAdditionalFilters() {
        return null;
    }

    // ==================================================================
    // Filter helpers — shared by all subclasses
    // ==================================================================

    /**
     * Builds a nullable enum ComboBox with a clear button. Selecting a value
     * (or clearing it) triggers {@code onChange} and a batched refresh.
     * <p>
     * No width is set — the CSS flex rules handle sizing responsively.
     */
    protected <E extends Enum<E>> ComboBox<E> buildEnumFilter(
            String label, E[] values, Consumer<E> onChange) {
        ComboBox<E> combo = new ComboBox<>(label);
        combo.setItems(values);
        combo.setItemLabelGenerator(Enum::name);
        combo.setClearButtonVisible(true);
        combo.addValueChangeListener(e -> {
            onChange.accept(e.getValue());
            triggerRefresh();
        });
        return combo;
    }

    /**
     * Builds a nullable, non-enum ComboBox filter (e.g. a school year, or any
     * object list loaded at runtime) with a clear button. Selecting a value
     * (or clearing it) runs {@code onChange} and a batched refresh.
     * <p>
     * Items are NOT set here — callers populate them via
     * {@code combo.setItems(...)} once the source list is available (either
     * immediately, for static lists, or later for lists loaded async, e.g.
     * {@link AcademicPeriodsPanel#loadSchoolYears()}).
     * <p>
     * No width is set — the CSS flex rules handle sizing responsively. Never
     * call {@code setWidth(...)} on the returned combo.
     */
    protected <E> ComboBox<E> buildObjectFilter(
            String label, String allPlaceholderKey,
            ItemLabelGenerator<E> labelGenerator, Consumer<E> onChange) {
        ComboBox<E> combo = new ComboBox<>(label);
        combo.setItemLabelGenerator(labelGenerator);
        combo.setClearButtonVisible(true);
        combo.setPlaceholder(I18n.t(allPlaceholderKey));
        combo.addValueChangeListener(e -> {
            onChange.accept(e.getValue());
            triggerRefresh();
        });
        return combo;
    }

    /**
     * Builds a status filter (ALL / ACTIVE / INACTIVE) whose labels come from
     * {@link #getStatusI18nPrefix()}.
     */
    protected ComboBox<StatusFilter> buildStatusFilter(Consumer<StatusFilter> onChange) {
        ComboBox<StatusFilter> combo = new ComboBox<>(I18n.t("common.filter.status"));
        combo.setItems(StatusFilter.values());
        combo.setItemLabelGenerator(this::translateStatus);
        combo.setValue(StatusFilter.ALL);
        combo.setClearButtonVisible(false);
        combo.addValueChangeListener(e -> {
            StatusFilter v = e.getValue() != null ? e.getValue() : StatusFilter.ALL;
            onChange.accept(v);
            triggerRefresh();
        });
        return combo;
    }

    /**
     * Applies a status filter to a list, using {@link #isActive(Object)} as the
     * predicate source.
     */
    protected List<T> applyStatusFilter(List<T> items, StatusFilter status) {
        if (status == null || status == StatusFilter.ALL) {
            return items;
        }
        boolean wantActive = status == StatusFilter.ACTIVE;
        return items.stream()
                .filter(i -> wantActive == isActive(i))
                .toList();
    }

    /**
     * Builds a clear-filters button. When clicked it runs {@code onClear}
     * inside {@link #withSuppressedRefresh} then triggers a single refresh.
     */
    protected Button buildClearFiltersButton(Runnable onClear) {
        Button btn = new Button(I18n.t("common.filter.clear"), VaadinIcon.CLOSE_SMALL.create());
        btn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        btn.addClassName("toolbar-clear-filters");
        btn.addClickListener(e -> {
            withSuppressedRefresh(onClear);
            refresh();
        });
        return btn;
    }

    /**
     * Wraps filters in a bottom-aligned {@link HorizontalLayout} with
     * consistent styling. Width and wrapping are handled by
     * {@code .panel__filters} in {@code _administration.scss}.
     */
    protected HorizontalLayout buildFilterBar(Component... components) {
        HorizontalLayout bar = new HorizontalLayout(components);
        bar.setAlignItems(Alignment.END);
        bar.setSpacing(false);
        bar.setPadding(false);
        bar.addClassName("panel__filters");
        return bar;
    }

    // ==================================================================
    // Refresh batching
    // ==================================================================

    /** No-op when {@link #suppressRefresh} is set; otherwise calls {@link #refresh()}. */
    protected void triggerRefresh() {
        if (!suppressRefresh) {
            refresh();
        }
    }

    /** Runs {@code action} with {@link #suppressRefresh} enabled. */
    protected void withSuppressedRefresh(Runnable action) {
        boolean previous = suppressRefresh;
        suppressRefresh = true;
        try {
            action.run();
        } finally {
            suppressRefresh = previous;
        }
    }

    // ==================================================================
    // Refresh & filtering
    // ==================================================================

    public void refresh() {
        showLoading(true);
        try {
            allItems = fetchItems();
            filterItems();
            if (onRefreshCallback != null) {
                onRefreshCallback.run();
            }
        } catch (Exception e) {
            showError(getLoadErrorMessage() + " : " + e.getMessage());
        } finally {
            showLoading(false);
        }
    }

    protected void filterItems() {
        String search = searchField.getValue();
        if (search == null || search.isEmpty()) {
            currentItems = new ArrayList<>(allItems);
        } else {
            String lower = search.toLowerCase();
            currentItems = allItems.stream()
                    .filter(item -> {
                        String key = getSearchKey(item);
                        return key != null && key.toLowerCase().contains(lower);
                    })
                    .collect(Collectors.toList());
        }
        renderCards();
    }

    protected void renderCards() {
        cardsContainer.removeAll();
        if (currentItems.isEmpty()) {
            cardsContainer.add(buildEmptyState());
            return;
        }
        for (T item : currentItems) {
            cardsContainer.add(createCard(item));
        }
    }

    /**
     * Empty-state placeholder. It spans the full grid width via
     * {@code .panel__empty} rather than sitting in the first column.
     */
    protected Component buildEmptyState() {
        Div empty = new Div();
        empty.addClassName("panel__empty");

        Div iconWrap = new Div(VaadinIcon.INBOX.create());
        iconWrap.addClassName("panel__empty__icon");

        H4 title = new H4(I18n.t("common.empty.title"));
        title.addClassName("panel__empty__title");

        Paragraph description = new Paragraph(I18n.t("common.empty.description"));
        description.addClassName("panel__empty__description");

        empty.add(iconWrap, title, description);
        return empty;
    }

    /**
     * Keeps the already-rendered cards in place (dimmed) while a refresh is in
     * flight, so the page height — and the scroll position with it — stays put
     * instead of collapsing and snapping back when the results arrive.
     */
    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setClassName("is-loading", show);
        addButton.setEnabled(!show);
    }

    protected void showError(String message) {
        com.vaadin.flow.component.notification.Notification.show(message, 6000,
                        com.vaadin.flow.component.notification.Notification.Position.BOTTOM_END)
                .addThemeVariants(com.vaadin.flow.component.notification.NotificationVariant.LUMO_ERROR);
    }

    // ==================================================================
    // Status filter translations
    // ==================================================================

    protected String translateStatus(StatusFilter status) {
        String prefix = getStatusI18nPrefix();
        return switch (status) {
            case ALL      -> I18n.t(prefix + ".all");
            case ACTIVE   -> I18n.t(prefix + ".active");
            case INACTIVE -> I18n.t(prefix + ".inactive");
        };
    }

    /** i18n prefix for status filter labels. Override to customize. */
    protected String getStatusI18nPrefix() {
        return "common.status";
    }

    // ==================================================================
    // Abstract contract
    // ==================================================================

    protected abstract String getSearchPlaceholder();

    protected abstract String getAddButtonLabel();

    protected abstract String getLoadErrorMessage();

    protected abstract List<T> fetchItems();

    protected abstract String getSearchKey(T item);

    protected abstract Component createCard(T item);

    protected abstract void openCreateDialog();

    public abstract void deleteItem(T item);

    public abstract void updateItem(T item);

    public abstract void viewItem(T item);

    /**
     * Reads the {@code active} flag of a DTO. Required for the status filter.
     * Panels without an {@code active} field should return {@code true}.
     */
    protected boolean isActive(T item) {
        return true;
    }
}