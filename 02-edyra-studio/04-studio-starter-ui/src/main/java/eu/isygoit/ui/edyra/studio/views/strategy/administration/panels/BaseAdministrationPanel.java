package eu.isygoit.ui.edyra.studio.views.strategy.administration.panels;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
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
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.StatusFilter;
import eu.isygoit.ui.edyra.studio.views.common.StudioCardTable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
 * <b>Server-side filtering.</b> The filter bar emits a criteria string that
 * is sent verbatim to the backend through {@link #fetchFilteredItems(String)}.
 * The toolbar search box remains client-side, operating on the already-filtered
 * result set.
 */
@Slf4j
public abstract class BaseAdministrationPanel<T> extends VerticalLayout {

    // ─── Layout ────────────────────────────────────────────────────
    protected final Div cardsContainer = new Div();
    /**
     * Cards / table switch; the table exists when {@link #configureTable} returns true.
     */
    protected final StudioCardTable<T> table = new StudioCardTable<>(cardsContainer, getClass().getName());
    protected final TextField searchField = new TextField();
    protected final ProgressBar loadingBar = new ProgressBar();
    protected final Button addButton;
    protected final Runnable onRefreshCallback;
    private final Div filtersSlot = new Div();
    // ─── Data ──────────────────────────────────────────────────────
    public List<T> currentItems = new ArrayList<>();
    protected List<T> allItems = new ArrayList<>();
    /**
     * Criteria string produced by the filter bar; {@code null} when none.
     */
    protected String currentCriteria;
    private boolean filtersBuilt;

    protected BaseAdministrationPanel(Runnable onRefreshCallback) {
        this.onRefreshCallback = onRefreshCallback;
        setPadding(false);
        setSpacing(false);
        setWidthFull();
        addClassName("admin-panel");

        searchField.addClassName("search-field");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(getSearchPlaceholder());
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterItems());

        addButton = new Button(getAddButtonLabel(), new Icon(VaadinIcon.PLUS_CIRCLE));
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClassName("toolbar-add-btn");
        addButton.addClickListener(e -> openCreateDialog());

        // Row 1 — toolbar (search + add button)
        add(buildToolbar());

        // Row 2 — filter bar below the toolbar. It is built on attach, not here: it reads the subclass service
        // field, which is still null while this constructor runs.
        filtersSlot.setWidthFull();
        add(filtersSlot);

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
        add(table.grid());
    }

    /**
     * Concatenates a base criteria string with any number of extra
     * criteria clauses using {@code &}. Blank/null fragments are skipped.
     */
    protected static String mergeCriteria(String base, String... extras) {
        StringBuilder sb = new StringBuilder();
        if (base != null && !base.isBlank()) sb.append(base);
        for (String e : extras) {
            if (e == null || e.isBlank()) continue;
            if (sb.length() > 0) sb.append(" & ");
            sb.append(e);
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        if (!filtersBuilt) {
            filtersBuilt = true;
            table.configure(this::configureTable, this::renderCards);
            renderCards();
            Component filters = buildAdditionalFilters();
            if (filters != null) {
                filtersSlot.add(filters);
            }
        }
    }

    protected HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setSpacing(false);
        toolbar.setPadding(false);
        toolbar.setAlignItems(Alignment.END);
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");

        HorizontalLayout search = new HorizontalLayout(searchField);
        search.setSpacing(false);
        search.setPadding(false);
        search.setAlignItems(Alignment.END);
        search.addClassName("toolbar-left");

        HorizontalLayout actions = new HorizontalLayout(table.modeSwitch(), addButton);
        actions.setSpacing(true);
        actions.setPadding(false);
        actions.setAlignItems(Alignment.END);
        actions.addClassName("toolbar-right");
        toolbar.add(search, actions);
        return toolbar;
    }

    // ==================================================================
    // Server-side filtering
    // ==================================================================

    /**
     * Hook for a {@code FilterBar}. Default: none.
     */
    protected Component buildAdditionalFilters() {
        return null;
    }

    /**
     * Wired to {@code FilterBar.setOnApply}.
     */
    protected void applyCriteria(String criteria) {
        this.currentCriteria = (criteria == null || criteria.isBlank()) ? null : criteria;
        refresh();
    }

    /**
     * Wired to {@code FilterBar.setOnClear}.
     */
    protected void clearCriteria() {
        this.currentCriteria = null;
        clearExtraFilters();
        refresh();
    }

    /**
     * Subclass hook for clearing any pickers that live outside the
     * metadata-driven filter bar (dependent ComboBoxes, etc.).
     */
    protected void clearExtraFilters() {
        // no-op by default
    }

    /**
     * Returns the criteria string that will actually be sent to the
     * backend. Subclasses that keep picker state outside the filter bar
     * should override this to fold those selections in.
     */
    protected String buildEffectiveCriteria() {
        return currentCriteria;
    }

    /**
     * Default fallback: panels that have not yet wired a server-side
     * filter endpoint continue to load everything. Override in the
     * subclass to call {@code service.findAllFilteredByCriteria(...)}.
     */
    protected List<? extends T> fetchFilteredItems(String criteria) {
        return fetchItems();
    }

    /**
     * Fetches a page and unwraps the content list.
     */
    protected <D> List<D> extractContent(ResponseEntity<PaginatedResponseDto<D>> response) {
        if (response == null
                || !response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getContent() == null) {
            return List.of();
        }
        return response.getBody().getContent();
    }

    /**
     * Fetches the criteria metadata for the underlying entity. Default
     * returns an empty map so panels without metadata still render.
     */
    protected Map<String, String> fetchCriteriaMetadata() {
        return Map.of();
    }

    /**
     * Per-field enum hints used to disambiguate enum criterion types.
     * Default: empty.
     */
    protected Map<String, Class<? extends Enum<?>>> getEnumHints() {
        return Map.of();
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
            String criteria = buildEffectiveCriteria();
            List<? extends T> fetched = (criteria == null || criteria.isBlank())
                    ? fetchItems()
                    : fetchFilteredItems(criteria);
            allItems = new ArrayList<>(fetched);   // List<T> from List<? extends T>
            filterItems();
            if (onRefreshCallback != null) onRefreshCallback.run();
        } catch (Exception e) {
            log.error("Panel refresh failed", e);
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
        table.render(currentItems, this::createCard, buildEmptyState());
    }

    /**
     * Optional table mode: declare the columns and return {@code true} to offer a Cards / Table switch. Use
     * {@code table.cardActionsColumn(this::createCard)} for the row actions (they are the card's own).
     */
    protected boolean configureTable(com.vaadin.flow.component.grid.Grid<T> grid) {
        return false;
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