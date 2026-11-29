package eu.isygoit.ui.edyra.studio.views.analysis.performance.panels;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.api.PerformanceServiceApi;
import eu.isygoit.dto.data.PerformanceDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.edyra.studio.views.analysis.performance.PerformanceCard;
import eu.isygoit.ui.edyra.studio.views.analysis.performance.dialog.PerformanceDetailsDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * Shared shell for the four performance tabs (ByClass, BySubject, …).
 *
 * <p><b>Initialisation contract.</b> Subclasses call {@link #postConstruct()}
 * at the end of their constructor once their own fields are ready. This base
 * builds the toolbar, the {@link FilterBar}, the loading bar and the cards
 * container, then triggers the first page load.
 *
 * <p><b>Vaadin ComboBox rule.</b> A {@code ComboBox} cannot receive a value
 * before it has items. All combo initialisation in this class respects that
 * order — see {@link #initFilters()}.
 */
public abstract class BasePerformanceListPanel extends VerticalLayout {

    protected final PerformanceServiceApi service;
    protected final Runnable onUpdateStats;

    /**
     * Year filter embedded in the {@link FilterBar}. Kept as a field so
     * subclasses that want to programmatically drive the year selection can
     * reference it — but the actual FilterBar is the source of truth.
     */
    protected final ComboBox<String> yearFilter = new ComboBox<>();

    protected final Div cardsContainer = new Div();
    protected final ProgressBar loadingBar = new ProgressBar();
    protected final Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));
    protected final Button exportButton = new Button(
            I18n.t("performance.export.button"), new Icon(VaadinIcon.DOWNLOAD));

    // Pagination
    protected final ComboBox<Integer> pageSizeSelect = new ComboBox<>();
    /**
     * Numbered page buttons, same look as the shared pagination bar of the paginated views.
     */
    protected final HorizontalLayout paginationBar = new HorizontalLayout();
    protected final Span pageInfoLabel = new Span();
    protected final Span totalCountLabel = new Span();
    protected final Stack<String> previousTokens = new Stack<>();
    protected List<PerformanceDto> currentPageItems = new ArrayList<>();
    protected int pageSize = 10;
    protected String currentNextToken = null;
    protected String currentToken = null;
    protected int currentPage = 1;
    protected int totalPages = 0;
    protected long totalElements = 0;
    protected boolean truncated = false;

    protected String currentYearStr;

    private boolean initialized = false;

    public BasePerformanceListPanel(PerformanceServiceApi service, Runnable onUpdateStats) {
        this.service = service;
        this.onUpdateStats = onUpdateStats;
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("admin-panel");
        addClassName("performance-panel");
    }

    /**
     * Call this method at the end of the subclass constructor, once all
     * subclass fields are ready. Idempotent — safe to call multiple times.
     */
    protected void postConstruct() {
        if (initialized) return;
        initialized = true;

        add(buildToolbar());
        add(buildFilterBar());

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidthFull();
        loadingBar.addClassName("panel__loading");
        add(loadingBar);

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        add(cardsContainer);

        paginationBar.setWidthFull();
        paginationBar.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        paginationBar.setAlignItems(FlexComponent.Alignment.CENTER);
        paginationBar.addClassName("pagination-bar");
        paginationBar.setVisible(false);
        add(paginationBar);

        initFilters();
        refresh();
    }

    public void refresh() {
        resetPaginationAndLoad();
    }

    /* ==================================================================
     * Toolbar — pagination in the middle, actions on the right
     * ================================================================== */

    protected HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setPadding(false);
        toolbar.setSpacing(true);
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");

        // Pagination group
        HorizontalLayout paginationGroup = new HorizontalLayout();
        paginationGroup.setSpacing(true);
        paginationGroup.setAlignItems(FlexComponent.Alignment.CENTER);
        paginationGroup.addClassName("toolbar-left");
        paginationGroup.addClassName("pagination-toolbar-group");

        pageSizeSelect.setItems(10, 20, 30, 50);
        pageSizeSelect.setValue(10);
        pageSizeSelect.setWidth("100px");
        pageSizeSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                pageSize = e.getValue();
                resetPaginationAndLoad();
            }
        });

        pageInfoLabel.addClassName("pagination-page-info");
        totalCountLabel.addClassName("pagination-total-count");

        paginationGroup.add(pageInfoLabel, totalCountLabel, pageSizeSelect);

        // Actions group
        HorizontalLayout rightGroup = new HorizontalLayout();
        rightGroup.setSpacing(true);
        rightGroup.setAlignItems(FlexComponent.Alignment.END);
        rightGroup.addClassName("toolbar-right");

        refreshButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        refreshButton.addClickListener(e -> resetPaginationAndLoad());

        exportButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        exportButton.addClickListener(e -> exportData());

        rightGroup.add(refreshButton, exportButton);

        toolbar.add(paginationGroup, rightGroup);
        return toolbar;
    }

    /* ==================================================================
     * Filter bar — year filter + subclass-specific filters
     * ================================================================== */

    protected Component buildFilterBar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::resetPaginationAndLoad);

        bar.<String>addObjectFilter("performance.filter.year", "common.filter.all",
                        s -> s,
                        v -> {
                            currentYearStr = v;
                            resetPaginationAndLoad();
                        })
                .setItems(service.getAvailableYears());

        addSpecificFilters(bar);
        return bar;
    }

    protected abstract void addSpecificFilters(FilterBar bar);

    protected abstract String getFilterValue();

    protected abstract FilterType getFilterType();

    /* ==================================================================
     * Filter initialisation — Vaadin-safe
     *
     * `yearFilter` is an optional helper kept for subclasses. Its items
     * must be set before any value is assigned. The actual filtering is
     * driven by `currentYearStr`, which is initialised here independently
     * of the combo.
     * ================================================================== */

    protected void initFilters() {
        String defaultYear = service.getDefaultYear();
        List<String> years = service.getAvailableYears();

        // FilterBar is the UI source of truth — this combo is optional and
        // must follow Vaadin's "items before value" contract.
        yearFilter.setItems(years);
        if (defaultYear != null && years != null && years.contains(defaultYear)) {
            yearFilter.setValue(defaultYear);
        } else {
            yearFilter.clear();
        }

        currentYearStr = defaultYear;
    }

    /* ==================================================================
     * Data loading
     * ================================================================== */

    public void resetPaginationAndLoad() {
        previousTokens.clear();
        currentNextToken = null;
        currentToken = null;
        currentPage = 1;
        loadPage(null);
    }

    protected void loadPage(String nextToken) {
        showLoading(true);
        try {
            Integer year = currentYearStr != null ? Integer.valueOf(currentYearStr) : null;
            String filterValue = getFilterValue();
            FilterType type = getFilterType();

            String className = type == FilterType.CLASS ? filterValue : null;
            String subject = type == FilterType.SUBJECT ? filterValue : null;
            totalElements = service.countFiltered(year, className, subject);
            totalPages = (int) Math.ceil((double) totalElements / pageSize);
            if (totalPages == 0) totalPages = 1;

            if (currentPage > totalPages) {
                currentPage = 1;
            }
            int start = (currentPage - 1) * pageSize;
            currentPageItems = service.filterPaginated(year, className, subject, start, pageSize);
            truncated = start + currentPageItems.size() < totalElements;
            currentNextToken = truncated ? "next-" + (currentPage + 1) : null;
            currentToken = nextToken;

            updatePaginationDisplay();
            renderCards();

        } catch (Exception e) {
            Notification.show(I18n.t("performance.load.error", e.getMessage()),
                            5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    protected void renderCards() {
        cardsContainer.removeAll();

        if (currentPageItems.isEmpty()) {
            Div emptyState = new Div();
            emptyState.addClassName(LumoUtility.TextAlignment.CENTER);
            emptyState.addClassName(LumoUtility.Padding.XLARGE);

            Icon emptyIcon = VaadinIcon.CHART.create();
            emptyIcon.setSize("48px");
            emptyIcon.addClassName("empty-state-icon");

            H4 emptyTitle = new H4(I18n.t("performance.empty.title"));
            Paragraph emptyDesc = new Paragraph(I18n.t("performance.empty.description"));
            emptyDesc.addClassName(LumoUtility.TextColor.SECONDARY);

            emptyState.add(emptyIcon, emptyTitle, emptyDesc);
            cardsContainer.add(emptyState);
            return;
        }

        for (PerformanceDto dto : currentPageItems) {
            PerformanceCard card = new PerformanceCard(null, dto, this::openDetailsDialog);
            card.setWidthFull();
            cardsContainer.add(card);
        }

        if (onUpdateStats != null) onUpdateStats.run();
    }

    protected void openDetailsDialog(PerformanceDto dto) {
        new PerformanceDetailsDialog(dto).open();
    }

    protected void updatePaginationDisplay() {
        pageInfoLabel.setText(I18n.t("performance.page.info",
                currentPage, totalPages, currentPageItems.size()));
        totalCountLabel.setText(I18n.t("performance.total.count", totalElements));
        updatePaginationBar();
    }

    /* ==================================================================
     * Pagination bar — same classes/structure as AbstractPaginatedView.PaginationBar
     * ================================================================== */

    protected void updatePaginationBar() {
        paginationBar.removeAll();
        int current = currentPage - 1;   // 0-based
        int total = totalPages;
        if (total <= 1) {
            paginationBar.setVisible(false);
            return;
        }
        paginationBar.setVisible(true);

        paginationBar.add(createNavButton(VaadinIcon.ANGLE_DOUBLE_LEFT, 0, current == 0));
        paginationBar.add(createNavButton(VaadinIcon.ANGLE_LEFT, Math.max(0, current - 1), current == 0));
        for (int p : computePageNumbers(current, total)) {
            paginationBar.add(p == -1 ? createEllipsis() : createPageButton(p, p == current));
        }
        paginationBar.add(createNavButton(VaadinIcon.ANGLE_RIGHT, Math.min(total - 1, current + 1),
                current == total - 1));
        paginationBar.add(createNavButton(VaadinIcon.ANGLE_DOUBLE_RIGHT, total - 1, current == total - 1));
    }

    protected void goToPage(int zeroBasedPage) {
        if (zeroBasedPage + 1 != currentPage) {
            currentPage = zeroBasedPage + 1;
            loadPage(null);
        }
    }

    private Button createNavButton(VaadinIcon icon, int targetPage, boolean disabled) {
        Button btn = new Button(new Icon(icon));
        btn.addClassName("pagination-btn");
        btn.setEnabled(!disabled);
        btn.addClickListener(e -> goToPage(targetPage));
        return btn;
    }

    private Button createPageButton(int page, boolean active) {
        Button btn = new Button(String.valueOf(page + 1));
        btn.addClassName("pagination-btn");
        btn.addClassName("pagination-btn--page");
        if (active) {
            btn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            btn.addClassName("pagination-btn--active");
        }
        btn.addClickListener(e -> goToPage(page));
        return btn;
    }

    private Span createEllipsis() {
        Span span = new Span("…");
        span.addClassName("pagination-ellipsis");
        return span;
    }

    /**
     * Visible page indices (0-based); {@code -1} is an ellipsis.
     */
    private List<Integer> computePageNumbers(int current, int total) {
        final int maxVisible = 5;
        List<Integer> result = new ArrayList<>();
        if (total <= maxVisible) {
            for (int i = 0; i < total; i++) result.add(i);
            return result;
        }
        int start = Math.max(0, current - maxVisible / 2);
        int end = Math.min(total - 1, start + maxVisible - 1);
        if (start > 0) {
            result.add(0);
            if (start > 1) result.add(-1);
        }
        for (int i = start; i <= end; i++) result.add(i);
        if (end < total - 1) {
            if (end < total - 2) result.add(-1);
            result.add(total - 1);
        }
        return result;
    }

    protected void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setClassName("is-loading", show);
        paginationBar.setEnabled(!show);
        refreshButton.setEnabled(!show);
        exportButton.setEnabled(!show);
    }

    protected void exportData() {
        Notification.show(I18n.t("performance.export.success", totalElements),
                        3000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        if (!initialized) {
            postConstruct();
        }
    }

    protected enum FilterType {CLASS, SUBJECT}
}