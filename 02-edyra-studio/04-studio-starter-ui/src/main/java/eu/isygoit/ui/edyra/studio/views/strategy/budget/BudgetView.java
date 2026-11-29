package eu.isygoit.ui.edyra.studio.views.strategy.budget;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.BudgetAllocationFacadeServiceApi;
import eu.isygoit.api.BudgetFacadeServiceApi;
import eu.isygoit.api.BudgetLineFacadeServiceApi;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.dto.data.BudgetMinDto;
import eu.isygoit.enums.IEnumBudgetStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.filters.FilterBar;
import eu.isygoit.ui.common.view.AbstractPaginatedView;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudioGridColumns;
import eu.isygoit.ui.edyra.studio.views.strategy.budget.dialog.BudgetDetailsViewDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.budget.dialog.CreateBudgetDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.budget.dialog.DeleteBudgetDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.budget.dialog.UpdateBudgetDialog;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * EDYRA Studio — Budget (pagination côté serveur).
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/budget", layout = EdyraStudioMainLayout.class)
@PermitAll
public class BudgetView extends AbstractPaginatedView<BudgetMinDto> {

    private final BudgetFacadeServiceApi budgetService;
    private final BudgetLineFacadeServiceApi lineService;
    private final BudgetAllocationFacadeServiceApi allocationService;
    private final DashboardStatsServiceApi dashboardStatsService;

    // ─── Filter state ──────────────────────────────────────────────
    private String selectedCategory;
    private IEnumBudgetStatus.Types selectedStatus;
    private Integer selectedYear;

    // ─── Filter handles owned by the FilterBar ─────────────────────
    private ComboBox<String> categoryFilter;
    private ComboBox<Integer> yearFilter;

    @Autowired
    public BudgetView(BudgetFacadeServiceApi budgetService,
                      BudgetLineFacadeServiceApi lineService,
                      BudgetAllocationFacadeServiceApi allocationService,
                      DashboardStatsServiceApi dashboardStatsService) {
        this.budgetService = budgetService;
        this.lineService = lineService;
        this.allocationService = allocationService;
        this.dashboardStatsService = dashboardStatsService;
        initPaginatedView();
    }

    // ══════════════════════════════════════════════════════════════
    //  Contract
    // ══════════════════════════════════════════════════════════════

    @Override
    protected PaginatedResponseDto<BudgetMinDto> fetchPage(int page, int size) {
        var r = budgetService.findAll(page, size);
        return r != null ? r.getBody() : null;
    }

    @Override
    protected Component renderItem(BudgetMinDto item) {
        return new BudgetCard(this, item, this::refresh);
    }

    /**
     * Table mode: the same page as the cards; row actions are the ones of the card.
     */
    @Override
    protected boolean configureGrid(com.vaadin.flow.component.grid.Grid<BudgetMinDto> grid) {
        grid.addColumn(BudgetMinDto::getCode).setHeader(I18n.t("grid.col.code")).setAutoWidth(true)
                .setSortable(true);
        grid.addColumn(BudgetMinDto::getName).setHeader(I18n.t("grid.col.name")).setAutoWidth(true).setFlexGrow(1)
                .setSortable(true);
        grid.addColumn(BudgetMinDto::getBudgetYear).setHeader(I18n.t("grid.col.year")).setAutoWidth(true);
        grid.addColumn(BudgetMinDto::getCategory).setHeader(I18n.t("grid.col.category")).setAutoWidth(true);
        grid.addColumn(b -> StudioGridColumns.amount(b.getPlannedAmount(), b.getCurrency()))
                .setHeader(I18n.t("grid.col.planned")).setAutoWidth(true);
        grid.addColumn(b -> StudioGridColumns.amount(b.getActualAmount(), b.getCurrency()))
                .setHeader(I18n.t("grid.col.actual")).setAutoWidth(true);
        StudioGridColumns.tagColumn(grid, I18n.t("grid.col.status"), BudgetMinDto::getStatus, "budget.status");
        addCardActionsColumn(grid);
        return true;
    }

    @Override
    protected boolean matchesSearch(BudgetMinDto b, String search) {
        if (search == null || search.isBlank()) return true;
        String lower = search.toLowerCase();
        return contains(b.getName(), lower)
                || contains(b.getCode(), lower)
                || contains(b.getProject(), lower);
    }

    @Override
    protected boolean matchesAdditionalFilters(BudgetMinDto b) {
        if (selectedCategory != null && !Objects.equals(selectedCategory, b.getCategory())) return false;
        if (selectedStatus != null && b.getStatus() != selectedStatus) return false;
        if (selectedYear != null && !selectedYear.equals(b.getBudgetYear())) return false;
        return true;
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase().contains(lower);
    }

    @Override
    protected void openCreateDialog() {
        new CreateBudgetDialog(this, budgetService, this::refresh).open();
    }

    // ══════════════════════════════════════════════════════════════
    //  Optional hooks
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String[] getRootCssClasses() {
        return new String[]{"budget-view"};
    }

    @Override
    protected Component buildAdditionalToolbar() {
        FilterBar bar = new FilterBar();
        bar.setOnRefresh(this::refresh);

        // Category is now a free string (annex-backed): the filter combo
        // is populated from the categories present on the current page,
        // exactly like the year filter below.
        categoryFilter = bar.<String>addObjectFilter(
                "budget.filter.category", "budget.filter.category.all",
                v -> v,
                v -> {
                    selectedCategory = v;
                    applyLocalFilter();
                });

        bar.<IEnumBudgetStatus.Types>addEnumFilter("budget.filter.status",
                IEnumBudgetStatus.Types.values(),
                status -> I18n.t("budget.status." + status.name()),
                v -> {
                    selectedStatus = v;
                    applyLocalFilter();
                });

        yearFilter = bar.<Integer>addObjectFilter(
                "budget.filter.year", "budget.filter.year.all",
                String::valueOf,
                v -> {
                    selectedYear = v;
                    applyLocalFilter();
                });

        return new com.vaadin.flow.component.orderedlayout.VerticalLayout(
                new BudgetComparisonPanel(dashboardStatsService), bar);
    }

    /**
     * Refresh the year and category dropdowns from the current page. With
     * server-side pagination we can only offer values present on the loaded
     * page — for a complete list, fetch distinct values from a dedicated
     * endpoint.
     */
    @Override
    protected void onPageLoaded() {
        if (yearFilter != null) {
            Integer previous = selectedYear;
            List<Integer> years = currentItems.stream()
                    .map(BudgetMinDto::getBudgetYear)
                    .filter(Objects::nonNull)
                    .distinct()
                    .sorted()
                    .collect(Collectors.toList());
            yearFilter.setItems(years);
            if (previous == null || !years.contains(previous)) {
                yearFilter.clear();
            }
        }
        if (categoryFilter != null) {
            String previous = selectedCategory;
            List<String> categories = currentItems.stream()
                    .map(BudgetMinDto::getCategory)
                    .filter(c -> c != null && !c.isBlank())
                    .distinct()
                    .sorted()
                    .collect(Collectors.toList());
            categoryFilter.setItems(categories);
            if (previous == null || !categories.contains(previous)) {
                categoryFilter.clear();
            }
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  i18n keys
    // ══════════════════════════════════════════════════════════════

    @Override
    protected String getTitleKey() {
        return "budget.view.title";
    }

    @Override
    protected String getSubtitleKey() {
        return "budget.view.subtitle";
    }

    @Override
    protected String getCreateButtonKey() {
        return "budget.create.button";
    }

    @Override
    protected String getSearchPlaceholderKey() {
        return "budget.search.placeholder";
    }

    @Override
    protected String getEmptyTitleKey() {
        return "budget.empty.title";
    }

    @Override
    protected String getEmptyDescriptionKey() {
        return "budget.empty.description";
    }

    @Override
    protected VaadinIcon getEmptyIcon() {
        return VaadinIcon.MONEY;
    }

    @Override
    protected String getLoadErrorKey() {
        return "budget.load.error";
    }

    @Override
    public String getPageTitle() {
        return I18n.t("budget.view.title");
    }

    // ══════════════════════════════════════════════════════════════
    //  Card action helpers
    // ══════════════════════════════════════════════════════════════

    public void openBudgetDetails(BudgetMinDto budget) {
        BudgetDto full = fetchFull(budget);
        if (full != null) {
            new BudgetDetailsViewDialog(budgetService, lineService, allocationService,
                    full, this::refresh).open();
        }
    }

    public void deleteBudget(BudgetMinDto dto) {
        new DeleteBudgetDialog(this, budgetService, dto, this::refresh).open();
    }

    public void openUpdateDialog(BudgetMinDto dto) {
        BudgetDto full = fetchFull(dto);
        if (full != null) {
            new UpdateBudgetDialog(this, budgetService, full, this::refresh).open();
        }
    }

    private BudgetDto fetchFull(BudgetMinDto dto) {
        try {
            var response = budgetService.findById(dto.getId());
            if (response != null && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Cannot load budget {} details", dto.getId(), e);
        }
        return null;
    }
}