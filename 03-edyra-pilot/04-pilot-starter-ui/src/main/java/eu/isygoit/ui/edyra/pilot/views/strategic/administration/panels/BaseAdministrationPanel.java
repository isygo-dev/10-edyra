package eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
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
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.filters.StatusFilter;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Generic panel for entity management.
 * <p>
 * Layout, top to bottom:
 * <ol>
 *     <li>Toolbar — search field (left) and add button (right).</li>
 *     <li>Filter bar — its own full-width row, below the toolbar. Subclasses
 *         provide it via {@link #buildAdditionalFilters()}.</li>
 *     <li>Loading bar.</li>
 *     <li>Card grid.</li>
 * </ol>
 * Subclasses only declare their filters (returning a {@code FilterBar}) and
 * implement the abstract contract; everything about filter lifecycle lives
 * in {@code FilterBar}.
 * <p>
 * <b>Responsive layout:</b> widths are CSS-only. Never call
 * {@code setWidth(...)} on toolbar children — it defeats the flexbox
 * shrink rules.
 */
public abstract class BaseAdministrationPanel<T> extends VerticalLayout {

    // ─── Layout ────────────────────────────────────────────────────
    protected final Div cardsContainer = new Div();
    protected final TextField searchField = new TextField();
    protected final ProgressBar loadingBar = new ProgressBar();
    protected final Button addButton;
    protected final Runnable onRefreshCallback;

    // ─── Data ──────────────────────────────────────────────────────
    public List<T> currentItems = new ArrayList<>();
    protected List<T> allItems = new ArrayList<>();

    protected BaseAdministrationPanel(Runnable onRefreshCallback) {
        this.onRefreshCallback = onRefreshCallback;
        setPadding(false);
        setSpacing(false);
        setWidthFull();
        addClassName("admin-panel");

        searchField.addClassName("toolbar-search");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(getSearchPlaceholder());
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterItems());

        addButton = new Button(getAddButtonLabel(), new Icon(VaadinIcon.PLUS_CIRCLE));
        addButton.addClassName("toolbar-add-btn");
        addButton.addClickListener(e -> openCreateDialog());

        // Row 1 — filter bar on its own full-width row, below the toolbar
        Component filters = buildAdditionalFilters();
        if (filters != null) {
            add(filters);
        }

        // Row 2 — search + add button
        add(buildToolbar());

        // Row 3 — slim progress indicator
        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidthFull();
        loadingBar.addClassName("panel__loading");
        add(loadingBar);

        // Row 4 — card grid
        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        add(cardsContainer);
    }

    protected HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setSpacing(false);
        toolbar.setPadding(false);
        toolbar.setAlignItems(Alignment.END);
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");

        toolbar.add(searchField, addButton);
        return toolbar;
    }

    /**
     * Hook for a {@code FilterBar}. Default: none.
     */
    protected Component buildAdditionalFilters() {
        return null;
    }

    // ==================================================================
    // Status helpers
    // ==================================================================

    protected List<T> applyStatusFilter(List<T> items, StatusFilter status) {
        if (status == null || status == StatusFilter.ALL) return items;
        boolean wantActive = status == StatusFilter.ACTIVE;
        return items.stream()
                .filter(i -> wantActive == isActive(i))
                .toList();
    }

    /**
     * i18n prefix for status filter labels. Override to customize.
     */
    protected String getStatusI18nPrefix() {
        return "common.status";
    }

    // ==================================================================
    // Refresh & filtering
    // ==================================================================

    public void refresh() {
        showLoading(true);
        try {
            allItems = fetchItems();
            filterItems();
            if (onRefreshCallback != null) onRefreshCallback.run();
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

    protected boolean isActive(T item) {
        return true;
    }
}