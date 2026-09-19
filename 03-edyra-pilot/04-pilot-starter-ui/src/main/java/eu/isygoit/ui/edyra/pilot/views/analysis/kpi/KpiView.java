package eu.isygoit.ui.edyra.pilot.views.analysis.kpi;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.api.KpiServiceApi;
import eu.isygoit.dto.data.KpiDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.analysis.kpi.dialog.CreateKpiDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.kpi.dialog.DeleteKpiDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.kpi.dialog.KpiDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.kpi.dialog.UpdateKpiDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;
import java.util.stream.Collectors;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/kpi", layout = EdyraPilotMainLayout.class)
@PageTitle("Indicateurs KPI")
@PermitAll
public class KpiView extends ManagementVerticalView {

    /** Fixed list — mirrors what the mock used to expose. */
    public static final List<String> AVAILABLE_CATEGORIES = List.of(
            "ACADEMIC", "ATTENDANCE", "SATISFACTION", "FINANCIAL", "OPERATIONAL");

    /** Status labels stored as plain strings on {@link KpiDto}. */
    public static final List<String> AVAILABLE_STATUSES = List.of("OK", "WARNING", "CRITICAL");

    private final KpiServiceApi service;

    private final Div cardsContainer = new Div();
    private final Button createButton = new Button(I18n.t("kpi.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));
    private final Button refreshButton = new Button(new Icon(VaadinIcon.REFRESH));
    private final ComboBox<String> categoryFilter = new ComboBox<>();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final Checkbox activeFilter = new Checkbox(I18n.t("kpi.filter.active"));
    private final TextField searchField = new TextField();
    private final ProgressBar loadingBar = new ProgressBar();

    // Pagination
    private final ComboBox<Integer> pageSizeSelect = new ComboBox<>();
    private final Button prevButton = new Button(new Icon(VaadinIcon.CHEVRON_LEFT));
    private final Button nextButton = new Button(new Icon(VaadinIcon.CHEVRON_RIGHT));
    private final Span pageInfoLabel = new Span();
    private final Span totalCountLabel = new Span();
    private final Stack<String> previousTokens = new Stack<>();

    // Stats row
    private final HorizontalLayout statsRow = new HorizontalLayout();
    private final Div statsContainer = new Div();

    // Data
    private List<KpiDto> allKpis = new ArrayList<>();
    private List<KpiDto> currentPageItems = new ArrayList<>();
    private int pageSize = 10;
    private String currentNextToken = null;
    private String currentToken = null;
    private int currentPage = 1;
    private int totalPages = 0;
    private long totalElements = 0;
    private boolean truncated = false;

    // Filter state
    private String currentCategory = null;
    private String currentStatus = null;
    private Boolean currentActive = Boolean.TRUE;   // checkbox default = true
    private String currentSearch = "";

    @Autowired
    public KpiView(KpiServiceApi service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");

        H2 header = new H2(I18n.t("kpi.view.title"));
        header.addClassName(LumoUtility.FontSize.XXLARGE);
        header.addClassName(LumoUtility.Margin.Bottom.NONE);
        add(header);

        buildStatsRow();
        add(statsContainer);

        add(buildToolbar());

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        add(cardsContainer);

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidth("200px");
        add(loadingBar);

        createButton.addClickListener(e -> openCreateDialog());
        refreshButton.addClickListener(e -> resetPaginationAndLoad());

        // Filters — items come from the fixed constants, no service call
        categoryFilter.setItems(AVAILABLE_CATEGORIES);
        categoryFilter.setPlaceholder(I18n.t("kpi.filter.category.placeholder"));
        categoryFilter.setClearButtonVisible(true);
        categoryFilter.addValueChangeListener(e -> {
            currentCategory = e.getValue();
            resetPaginationAndLoad();
        });

        statusFilter.setItems(AVAILABLE_STATUSES);
        statusFilter.setPlaceholder(I18n.t("kpi.filter.status.placeholder"));
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> {
            currentStatus = e.getValue();
            resetPaginationAndLoad();
        });

        activeFilter.setValue(Boolean.TRUE);
        activeFilter.addValueChangeListener(e -> {
            currentActive = e.getValue();
            resetPaginationAndLoad();
        });

        searchField.setPlaceholder(I18n.t("kpi.filter.search.placeholder"));
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> {
            currentSearch = e.getValue() != null ? e.getValue() : "";
            resetPaginationAndLoad();
        });

        pageSizeSelect.setItems(10, 20, 30, 50);
        pageSizeSelect.setValue(10);
        pageSizeSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                pageSize = e.getValue();
                resetPaginationAndLoad();
            }
        });

        prevButton.addClickListener(e -> {
            if (!previousTokens.isEmpty()) loadPage(previousTokens.pop());
        });
        nextButton.addClickListener(e -> {
            if (truncated && currentNextToken != null) {
                previousTokens.push(currentToken);
                loadPage(currentNextToken);
            }
        });

        resetPaginationAndLoad();
    }

    /* ==================================================================
     * Stats — computed client-side from the full list
     * ================================================================== */

    private void buildStatsRow() {
        statsContainer.setWidthFull();
        statsContainer.addClassName("performance-stats");
        statsRow.setWidthFull();
        statsRow.setSpacing(true);
        statsRow.setPadding(false);
        statsRow.setJustifyContentMode(JustifyContentMode.CENTER);
        statsRow.addClassName("stats-row");
        statsContainer.add(statsRow);
        updateStats();
    }

    private void updateStats() {
        statsRow.removeAll();

        long total = allKpis.size();
        long ok = allKpis.stream()
                .filter(k -> "OK".equalsIgnoreCase(k.getStatus()))
                .count();
        long warning = allKpis.stream()
                .filter(k -> "WARNING".equalsIgnoreCase(k.getStatus()))
                .count();
        long critical = allKpis.stream()
                .filter(k -> "CRITICAL".equalsIgnoreCase(k.getStatus()))
                .count();
        double avg = allKpis.stream()
                .mapToDouble(KpiDto::getCurrentValue)
                .average().orElse(0);

        statsRow.add(createStatCard(I18n.t("kpi.stats.total"), String.valueOf(total), VaadinIcon.CHART, "primary"));
        statsRow.add(createStatCard(I18n.t("kpi.stats.ok"), String.valueOf(ok), VaadinIcon.CHECK, "success"));
        statsRow.add(createStatCard(I18n.t("kpi.stats.warning"), String.valueOf(warning), VaadinIcon.WARNING, "warning"));
        statsRow.add(createStatCard(I18n.t("kpi.stats.critical"), String.valueOf(critical), VaadinIcon.EXCLAMATION_CIRCLE, "error"));
        statsRow.add(createStatCard(I18n.t("kpi.stats.average"), String.format("%.1f", avg), VaadinIcon.CHART_LINE, "contrast"));
    }

    private Div createStatCard(String label, String value, VaadinIcon icon, String theme) {
        Div card = new Div();
        card.addClassName("stat-card");
        if (theme != null) card.addClassName("stat-card-" + theme);

        Div iconWrap = new Div(icon.create());
        iconWrap.addClassName("stat-card__icon");

        Div valueDiv = new Div(value);
        valueDiv.addClassName("stat-card__value");

        Div labelDiv = new Div(label);
        labelDiv.addClassName("stat-card__label");

        VerticalLayout layout = new VerticalLayout(iconWrap, valueDiv, labelDiv);
        layout.addClassName("stat-card__content");
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setAlignItems(Alignment.START);
        card.add(layout);
        return card;
    }

    /* ==================================================================
     * Toolbar
     * ================================================================== */

    private HorizontalLayout buildToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setPadding(false);
        toolbar.setSpacing(true);
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("student-toolbar");

        HorizontalLayout leftGroup = new HorizontalLayout();
        leftGroup.setSpacing(true);
        leftGroup.setAlignItems(FlexComponent.Alignment.END);

        searchField.setWidth("200px");
        categoryFilter.setWidth("140px");
        statusFilter.setWidth("120px");
        activeFilter.getStyle().set("padding-top", "8px");

        leftGroup.add(searchField, categoryFilter, statusFilter, activeFilter);

        HorizontalLayout centerGroup = new HorizontalLayout();
        centerGroup.setSpacing(true);
        centerGroup.setAlignItems(FlexComponent.Alignment.CENTER);
        prevButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        pageSizeSelect.setWidth("120px");
        pageInfoLabel.addClassName("page-info-label");
        totalCountLabel.addClassName("total-count-label");
        centerGroup.add(prevButton, pageInfoLabel, nextButton, totalCountLabel, pageSizeSelect);

        HorizontalLayout rightGroup = new HorizontalLayout();
        rightGroup.setSpacing(true);
        rightGroup.setAlignItems(FlexComponent.Alignment.END);
        refreshButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        createButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        rightGroup.add(refreshButton, createButton);

        toolbar.add(leftGroup, centerGroup, rightGroup);
        return toolbar;
    }

    /* ==================================================================
     * Load / Filter / Paginate
     * ================================================================== */

    private void resetPaginationAndLoad() {
        previousTokens.clear();
        currentNextToken = null;
        currentToken = null;
        currentPage = 1;
        loadPage(null);
    }

    private void loadPage(String nextToken) {
        showLoading(true);
        try {
            // IMappedCrudApi.findAllListFull() → ResponseEntity<List<KpiDto>>
            List<KpiDto> body = service.findAllListFull().getBody();
            allKpis = body != null ? body : new ArrayList<>();

            List<KpiDto> filtered = allKpis.stream()
                    .filter(this::matchesFilters)
                    .collect(Collectors.toList());

            totalElements = filtered.size();
            totalPages = (int) Math.ceil((double) totalElements / pageSize);
            if (totalPages == 0) totalPages = 1;

            // Resolve page from token
            if (nextToken != null && nextToken.startsWith("next-")) {
                try {
                    currentPage = Integer.parseInt(nextToken.substring(5));
                } catch (NumberFormatException ignored) {
                    currentPage = 1;
                }
            } else {
                currentPage = 1;
            }
            if (currentPage < 1) currentPage = 1;
            if (currentPage > totalPages) currentPage = totalPages;

            int start = (currentPage - 1) * pageSize;
            int end = Math.min(start + pageSize, (int) totalElements);
            if (start >= totalElements && totalElements > 0) {
                currentPage = 1;
                start = 0;
                end = Math.min(pageSize, (int) totalElements);
            }

            currentPageItems = filtered.subList(start, end);
            truncated = end < totalElements;
            currentNextToken = truncated ? "next-" + (currentPage + 1) : null;
            currentToken = nextToken;

            updatePaginationDisplay();
            renderCards();
            updateStats();

        } catch (Exception e) {
            log.error("Error loading KPIs", e);
            Notification.show(I18n.t("kpi.load.error", e.getMessage()),
                            6000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            showLoading(false);
        }
    }

    private boolean matchesFilters(KpiDto k) {
        if (currentCategory != null && !currentCategory.equalsIgnoreCase(k.getCategory())) return false;
        if (currentStatus != null && !currentStatus.equalsIgnoreCase(k.getStatus())) return false;
        if (currentActive != null && k.isActive() != currentActive) return false;
        if (currentSearch != null && !currentSearch.isBlank()) {
            String s = currentSearch.toLowerCase();
            return containsIgnoreCase(k.getName(), s)
                    || containsIgnoreCase(k.getDescription(), s);
        }
        return true;
    }

    private boolean containsIgnoreCase(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    /* ==================================================================
     * Rendering
     * ================================================================== */

    private void renderCards() {
        cardsContainer.removeAll();

        if (currentPageItems.isEmpty()) {
            Div emptyState = new Div();
            emptyState.addClassName(LumoUtility.TextAlignment.CENTER);
            emptyState.addClassName(LumoUtility.Padding.XLARGE);
            Icon emptyIcon = VaadinIcon.CHART.create();
            emptyIcon.setSize("48px");
            emptyIcon.addClassName("empty-state-icon");
            H4 emptyTitle = new H4(I18n.t("kpi.empty.title"));
            Paragraph emptyDesc = new Paragraph(I18n.t("kpi.empty.description"));
            emptyDesc.addClassName(LumoUtility.TextColor.SECONDARY);
            emptyState.add(emptyIcon, emptyTitle, emptyDesc);
            cardsContainer.add(emptyState);
            return;
        }

        for (KpiDto dto : currentPageItems) {
            cardsContainer.add(new KpiCard(this, dto, this::resetPaginationAndLoad));
        }
    }

    private void updatePaginationDisplay() {
        pageInfoLabel.setText(I18n.t("kpi.page.info", currentPage, totalPages, currentPageItems.size()));
        totalCountLabel.setText(I18n.t("kpi.total.count", totalElements));
        prevButton.setEnabled(!previousTokens.isEmpty());
        nextButton.setEnabled(truncated && currentNextToken != null);
    }

    public void showLoading(boolean show) {
        loadingBar.setVisible(show);
        cardsContainer.setVisible(!show);
        refreshButton.setEnabled(!show);
        createButton.setEnabled(!show);
    }

    /* ==================================================================
     * Actions
     * ================================================================== */

    private void openCreateDialog() {
        new CreateKpiDialog(this, service, this::resetPaginationAndLoad).open();
    }

    public void deleteKpi(KpiDto dto) {
        new DeleteKpiDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }

    public void openDetailsDialog(KpiDto dto) {
        new KpiDetailsDialog(dto).open();
    }

    public void updateKpi(KpiDto dto) {
        new UpdateKpiDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }

    /** Back-compat alias used by {@link KpiCard}. */
    public void openUpdateDialog(KpiDto dto) {
        updateKpi(dto);
    }
}