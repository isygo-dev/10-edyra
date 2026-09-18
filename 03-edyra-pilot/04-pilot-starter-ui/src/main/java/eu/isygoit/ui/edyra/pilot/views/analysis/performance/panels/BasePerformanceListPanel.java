package eu.isygoit.ui.edyra.pilot.views.analysis.performance.panels;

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
import eu.isygoit.dto.data.PerformanceDto;
import eu.isygoit.edyra.mock.mock.PerformanceMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.analysis.performance.PerformanceCard;
import eu.isygoit.ui.edyra.pilot.views.analysis.performance.dialog.PerformanceDetailsDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public abstract class BasePerformanceListPanel extends VerticalLayout {

    protected final PerformanceMockService service;
    protected final Runnable onUpdateStats;

    protected final ComboBox<String> yearFilter = new ComboBox<>();
    protected final Div cardsContainer = new Div();
    protected final ProgressBar loadingBar = new ProgressBar();
    protected final Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));
    protected final Button exportButton = new Button(I18n.t("performance.export.button"), new Icon(VaadinIcon.DOWNLOAD));

    // Pagination
    protected final ComboBox<Integer> pageSizeSelect = new ComboBox<>();
    protected final Button prevButton = new Button(new Icon(VaadinIcon.CHEVRON_LEFT));
    protected final Button nextButton = new Button(new Icon(VaadinIcon.CHEVRON_RIGHT));
    protected final Span pageInfoLabel = new Span();
    protected final Span totalCountLabel = new Span();
    protected final Stack<String> previousTokens = new Stack<>();
    protected List<PerformanceDto> allItems = new ArrayList<>();
    protected List<PerformanceDto> currentPageItems = new ArrayList<>();
    protected int pageSize = 10;
    protected String currentNextToken = null;
    protected String currentToken = null;
    protected int currentPage = 1;
    protected int totalPages = 0;
    protected long totalElements = 0;
    protected boolean truncated = false;

    protected String currentYearStr;

    // Flag to prevent double initialization
    private boolean initialized = false;

    public BasePerformanceListPanel(PerformanceMockService service, Runnable onUpdateStats) {
        this.service = service;
        this.onUpdateStats = onUpdateStats;
        setPadding(true);
        setSpacing(true);
        setWidthFull();
        addClassName("compliance-list-panel");

        // Only set up the container; actual UI built in postConstruct()
    }

    /**
     * Call this method after the subclass constructor has fully initialized its fields.
     * It builds the toolbar, cards container, and loads the initial data.
     */
    protected void postConstruct() {
        if (initialized) return;
        initialized = true;

        // Build toolbar
        HorizontalLayout toolbar = buildToolbar();
        add(toolbar);

        // Cards container
        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        add(cardsContainer);

        // Loading bar
        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidth("200px");
        add(loadingBar);

        // Init filters and load
        initFilters();
        refresh();
    }

    public void refresh() {
        resetPaginationAndLoad();
    }

    protected HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setPadding(false);
        toolbar.setSpacing(true);
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("student-toolbar");

        // Left: filters
        HorizontalLayout leftGroup = new HorizontalLayout();
        leftGroup.setSpacing(true);
        leftGroup.setAlignItems(FlexComponent.Alignment.END);

        yearFilter.setLabel(I18n.t("performance.filter.year"));
        yearFilter.setItems(service.getAvailableYears());
        yearFilter.setPlaceholder(I18n.t("performance.filter.year.placeholder"));
        yearFilter.setClearButtonVisible(true);
        yearFilter.addValueChangeListener(e -> {
            currentYearStr = e.getValue();
            resetPaginationAndLoad();
        });

        // Add specific filter (class or subject) from subclass
        Component specificFilter = buildSpecificFilter();
        if (specificFilter != null) {
            leftGroup.add(specificFilter);
        }
        leftGroup.add(yearFilter);

        // Center: pagination
        HorizontalLayout centerGroup = new HorizontalLayout();
        centerGroup.setSpacing(true);
        centerGroup.setAlignItems(FlexComponent.Alignment.CENTER);
        prevButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        pageSizeSelect.setItems(10, 20, 30, 50);
        pageSizeSelect.setValue(10);
        pageSizeSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                pageSize = e.getValue();
                resetPaginationAndLoad();
            }
        });
        pageSizeSelect.setWidth("120px");
        pageInfoLabel.addClassName("page-info-label");
        totalCountLabel.addClassName("total-count-label");
        centerGroup.add(prevButton, pageInfoLabel, nextButton, totalCountLabel, pageSizeSelect);

        // Right: actions
        HorizontalLayout rightGroup = new HorizontalLayout();
        rightGroup.setSpacing(true);
        rightGroup.setAlignItems(FlexComponent.Alignment.END);
        refreshButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        refreshButton.addClickListener(e -> resetPaginationAndLoad());
        exportButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        exportButton.addClickListener(e -> exportData());
        rightGroup.add(refreshButton, exportButton);

        toolbar.add(leftGroup, centerGroup, rightGroup);
        return toolbar;
    }

    // ---- Abstract methods to be implemented by subclasses ----
    protected abstract Component buildSpecificFilter();

    protected abstract String getFilterValue();

    protected abstract FilterType getFilterType();

    // ---- Initialization ----
    protected void initFilters() {
        String defaultYear = service.getDefaultYear();
        yearFilter.setValue(defaultYear);
        currentYearStr = defaultYear;
    }

    // ---- Data loading ----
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

            allItems = service.filter(year,
                    type == FilterType.CLASS ? filterValue : null,
                    type == FilterType.SUBJECT ? filterValue : null);

            totalElements = allItems.size();
            totalPages = (int) Math.ceil((double) totalElements / pageSize);
            if (totalPages == 0) totalPages = 1;

            int start = (currentPage - 1) * pageSize;
            int end = Math.min(start + pageSize, (int) totalElements);

            if (start >= totalElements) {
                currentPage = 1;
                start = 0;
                end = Math.min(pageSize, (int) totalElements);
            }

            currentPageItems = allItems.subList(start, end);
            truncated = end < totalElements;
            currentNextToken = truncated ? "next-" + (currentPage + 1) : null;
            currentToken = nextToken;

            updatePaginationDisplay();
            renderCards();

        } catch (Exception e) {
            Notification.show(I18n.t("performance.load.error", e.getMessage()), 5000, Notification.Position.BOTTOM_END)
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
        pageInfoLabel.setText(I18n.t("performance.page.info", currentPage, totalPages, currentPageItems.size()));
        totalCountLabel.setText(I18n.t("performance.total.count", totalElements));
        prevButton.setEnabled(!previousTokens.isEmpty());
        nextButton.setEnabled(truncated && currentNextToken != null);
    }

    protected void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setVisible(!show);
        refreshButton.setEnabled(!show);
        exportButton.setEnabled(!show);
    }

    protected void exportData() {
        // Simple CSV export simulation
        Notification.show(I18n.t("performance.export.success", allItems.size()), 3000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        // Ensure UI is built if not already (e.g., when added later)
        if (!initialized) {
            postConstruct();
        } else {
            refresh();
        }
    }

    protected enum FilterType {CLASS, SUBJECT}
}