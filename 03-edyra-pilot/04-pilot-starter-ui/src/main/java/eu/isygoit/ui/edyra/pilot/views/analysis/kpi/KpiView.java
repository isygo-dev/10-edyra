package eu.isygoit.ui.edyra.pilot.views.analysis.kpi;

import com.vaadin.flow.component.Component;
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
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.api.KpiServiceApi;
import eu.isygoit.dto.data.KpiDto;
import eu.isygoit.dto.data.KpiMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumKpiCategory;
import eu.isygoit.enums.IEnumKpiType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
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
import java.util.List;
import java.util.Stack;
import java.util.stream.Collectors;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/kpi", layout = EdyraPilotMainLayout.class)
@PermitAll
public class KpiView extends ManagementVerticalView implements HasDynamicTitle {

    /** Fixed list — mirrors what the mock used to expose. */
    public static final List<IEnumKpiCategory.Types> AVAILABLE_CATEGORIES = List.of(
            IEnumKpiCategory.Types.ACADEMIC, IEnumKpiCategory.Types.ATTENDANCE, IEnumKpiCategory.Types.SATISFACTION, IEnumKpiCategory.Types.FINANCIAL);

    /**
     * Status labels stored as plain strings on {@link KpiMinDto}.
     */
    public static final List<IEnumKpiType.Types> AVAILABLE_TYPES = List.of(IEnumKpiType.Types.OK, IEnumKpiType.Types.WARNING, IEnumKpiType.Types.CRITICAL);

    private final KpiServiceApi service;

    private final Div cardsContainer = new Div();
    private final ProgressBar loadingBar = new ProgressBar();
    private final TextField searchField = new TextField();
    private final Button createBtn = new Button(I18n.t("kpi.view.create.button"), new Icon(VaadinIcon.PLUS_CIRCLE));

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
    private List<KpiMinDto> allKpis = new ArrayList<>();
    private List<KpiMinDto> currentPageItems = new ArrayList<>();
    private int pageSize = 10;
    private String currentNextToken = null;
    private String currentToken = null;
    private int currentPage = 1;
    private int totalPages = 0;
    private long totalElements = 0;
    private boolean truncated = false;

    // Filter state
    private IEnumKpiCategory.Types currentCategory = null;
    private IEnumKpiType.Types currentType = null;
    private IEnumEnabledBinaryStatus.Types currentActive = IEnumEnabledBinaryStatus.Types.ENABLED;   // checkbox default = true

    @Autowired
    public KpiView(KpiServiceApi service) {
        this.service = service;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("kpi-view");

        // ─── Header ───────────────────────────────────────────────────
        Div headerBlock = new Div();
        headerBlock.addClassName("administration-header");
        H2 header = new H2(I18n.t("kpi.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("kpi.view.subtitle"));
        subtitle.addClassName("administration-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // Stats Row (before the main panel)
        buildStatsRow();
        add(statsContainer);

        // ─── Panel shell ────────────────────────────────────────────
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.setSpacing(false);
        panel.setWidthFull();
        panel.addClassName("admin-panel");

        panel.add(buildToolbar());
        panel.add(buildFilterBar());

        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidthFull();
        loadingBar.addClassName("panel__loading");
        panel.add(loadingBar);

        cardsContainer.setWidthFull();
        cardsContainer.addClassName("cards-grid");
        panel.add(cardsContainer);

        add(panel);

        resetPaginationAndLoad();
    }

    // ==================================================================
    // Toolbar
    // ==================================================================

    private Component buildToolbar() {
        searchField.addClassName("toolbar-search");
        searchField.setLabel(I18n.t("common.filter.search"));
        searchField.setPlaceholder(I18n.t("kpi.filter.search.placeholder"));
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> resetPaginationAndLoad());

        // Pagination controls in toolbar
        HorizontalLayout paginationGroup = new HorizontalLayout();
        paginationGroup.setSpacing(true);
        paginationGroup.setAlignItems(FlexComponent.Alignment.CENTER);
        prevButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        nextButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        prevButton.addClickListener(e -> {
            if (!previousTokens.isEmpty()) loadPage(previousTokens.pop());
        });
        nextButton.addClickListener(e -> {
            if (truncated && currentNextToken != null) {
                previousTokens.push(currentToken);
                loadPage(currentNextToken);
            }
        });

        pageSizeSelect.setWidth("100px");
        pageSizeSelect.setItems(10, 20, 30, 50);
        pageSizeSelect.setValue(10);
        pageSizeSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                pageSize = e.getValue();
                resetPaginationAndLoad();
            }
        });

        pageInfoLabel.addClassName("page-info-label");
        totalCountLabel.addClassName("total-count-label");
        paginationGroup.add(prevButton, pageInfoLabel, nextButton, totalCountLabel, pageSizeSelect);

        createBtn.addClassName("toolbar-add-btn");
        createBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        createBtn.addClickListener(e -> openCreateDialog());

        HorizontalLayout toolbar = new HorizontalLayout(searchField, paginationGroup, createBtn);
        toolbar.setWidthFull();
        toolbar.setSpacing(true);
        toolbar.setPadding(false);
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassName("administration-toolbar");
        return toolbar;
    }

    private Component buildFilterBar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::resetPaginationAndLoad);

        bar.<IEnumKpiCategory.Types>addEnumFilter("kpi.filter.category", IEnumKpiCategory.Types.values(),
                s -> I18n.t("kpi.category." + s.name()),
                v -> {
                    currentCategory = v;
                    resetPaginationAndLoad();
                }).setItems(AVAILABLE_CATEGORIES);

        bar.<IEnumKpiType.Types>addEnumFilter("kpi.filter.status", IEnumKpiType.Types.values(),
                s -> I18n.t("kpi.type." + s.name()),
                v -> {
                    currentType = v;
                    resetPaginationAndLoad();
                }).setItems(AVAILABLE_TYPES);

        Checkbox activeCheck = new Checkbox(I18n.t("kpi.filter.active"));
        activeCheck.setValue(Boolean.TRUE);
        activeCheck.addValueChangeListener(e -> {
            currentActive = e.getValue() ? IEnumEnabledBinaryStatus.Types.ENABLED : IEnumEnabledBinaryStatus.Types.DISABLED;
            resetPaginationAndLoad();
        });
        bar.addControl(activeCheck);

        return bar;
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
                .filter(k -> IEnumKpiType.Types.OK.equals(k.getType()))
                .count();
        long warning = allKpis.stream()
                .filter(k -> IEnumKpiType.Types.WARNING.equals(k.getType()))
                .count();
        long critical = allKpis.stream()
                .filter(k -> IEnumKpiType.Types.CRITICAL.equals(k.getType()))
                .count();
        double avg = allKpis.stream()
                .mapToDouble(KpiMinDto::getCurrentValue)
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
            List<KpiMinDto> body = service.findAllList().getBody();
            allKpis = body != null ? body : new ArrayList<>();

            List<KpiMinDto> filtered = allKpis.stream()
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

    private boolean matchesFilters(KpiMinDto k) {
        if (currentCategory != null && !currentCategory.equals(k.getCategory())) return false;
        if (currentType != null && !currentType.equals(k.getType())) return false;
        if (currentActive != null && k.getStatus() != currentActive) return false;

        String search = searchField.getValue();
        if (search != null && !search.isBlank()) {
            String s = search.toLowerCase();
            return containsIgnoreCase(k.getName(), s)
                    || containsIgnoreCase(k.getCategory().name(), s);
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

        for (KpiMinDto dto : currentPageItems) {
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
        cardsContainer.setClassName("is-loading", show);
        createBtn.setEnabled(!show);
    }

    /* ==================================================================
     * Actions
     * ================================================================== */

    private void openCreateDialog() {
        new CreateKpiDialog(this, service, this::resetPaginationAndLoad).open();
    }

    public void deleteKpi(KpiMinDto dto) {
        new DeleteKpiDialog(this, service, dto, this::resetPaginationAndLoad).open();
    }

    public void openDetailsDialog(KpiMinDto dto) {
        new KpiDetailsDialog(fetchFull(dto)).open();
    }

    public void updateKpi(KpiMinDto dto) {
        new UpdateKpiDialog(this, service, fetchFull(dto), this::resetPaginationAndLoad).open();
    }

    /** Back-compat alias used by {@link KpiCard}. */
    public void openUpdateDialog(KpiMinDto dto) {
        updateKpi(dto);
    }

    private KpiDto fetchFull(KpiMinDto dto) {
        try {
            var response = service.findById(dto.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load kpi {} details", dto.getId(), e);
        }
        return null;
    }

    @Override
    public String getPageTitle() {
        return I18n.t("kpi.view.title");
    }
}