package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.NumberField;
import eu.isygoit.api.BudgetAllocationFacadeServiceApi;
import eu.isygoit.api.BudgetFacadeServiceApi;
import eu.isygoit.api.BudgetLineFacadeServiceApi;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.enums.IEnumBudgetLineCategory;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.RowCard;
import eu.isygoit.ui.common.component.RowCardList;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDetailsDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Read-only view of a {@link BudgetDto}: every DTO field except {@code id}
 * (never displayed) is shown, grouped in tabs. {@code code} is read-only.
 *
 * <p>Uses the three facades Budget / BudgetLine / BudgetAllocation: lines and
 * allocations are listed with the actions view / edit / delete and an add
 * button, variances and forecast are computed client side from the DTO.
 *
 * <p>Tabs: details (general, financial, workflow), lines, allocations,
 * variance, forecast, attachments, audit.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class BudgetDetailsViewDialog extends PilotDetailsDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final double DEFAULT_GROWTH_RATE = 0.05;

    private final BudgetFacadeServiceApi budgetService;
    private final BudgetLineFacadeServiceApi lineService;
    private final BudgetAllocationFacadeServiceApi allocationService;

    private final BudgetDto budget;
    private final Runnable onRefresh;

    private final VerticalLayout detailsHost = PilotDialogLayout.stack();
    private final VerticalLayout varianceHost = PilotDialogLayout.stack();
    private final VerticalLayout filesHost = PilotDialogLayout.stack();
    private final Map<String, Runnable> refreshByTab = new HashMap<>();

    private RowCardList<BudgetLineItemDto> lineList;
    private RowCardList<BudgetAllocationDto> allocList;

    public BudgetDetailsViewDialog(BudgetFacadeServiceApi budgetService,
                                   BudgetLineFacadeServiceApi lineService,
                                   BudgetAllocationFacadeServiceApi allocationService,
                                   BudgetDto budget,
                                   Runnable onRefresh) {
        super(I18n.t("budget.details.title", budget.getCode() + " - " + budget.getName()));
        this.budgetService = budgetService;
        this.lineService = lineService;
        this.allocationService = allocationService;
        this.budget = budget;
        this.onRefresh = onRefresh;

        applyWidth(PilotDialogLayout.WIDTH_L);
        buildContent();
    }

    /* ══════════════════════════════════════════════════════════════
     * Content
     * ══════════════════════════════════════════════════════════════ */

    private void buildContent() {
        renderDetails();
        addRefreshableTab(I18n.t("pilot.dialog.tab.details"), detailsHost, this::renderDetails);

        addRefreshableTab(I18n.t("budget.details.tab.lines"), buildLineTab(),
                () -> lineList.setItems(loadLineItems()));
        addRefreshableTab(I18n.t("budget.details.tab.allocations"), buildAllocationTab(),
                () -> allocList.setItems(loadAllocations()));

        renderVariance();
        addRefreshableTab(I18n.t("budget.details.tab.variance"), varianceHost, this::renderVariance);

        addTab(I18n.t("budget.details.tab.forecast"), buildForecastPanel());

        renderFiles();
        addRefreshableTab(I18n.t("budget.details.tab.files"), filesHost, this::renderFiles);

        addAuditTab(budget.getCreatedBy(), budget.getCreateDate(), budget.getUpdatedBy(), budget.getUpdateDate());

        getChildren()
                .filter(TabSheet.class::isInstance)
                .map(TabSheet.class::cast)
                .findFirst()
                .ifPresent(sheet -> sheet.addSelectedChangeListener(event -> {
                    Runnable refresh = refreshByTab.get(event.getSelectedTab().getLabel());
                    if (refresh != null) {
                        refresh.run();
                    }
                }));
    }

    /** Adds a tab whose content is rebuilt every time the tab is selected. */
    private void addRefreshableTab(String label, Component content, Runnable refresh) {
        addTab(label, content);
        refreshByTab.put(label, refresh);
    }

    /* ══════════════════════════════════════════════════════════════
     * Details — every BudgetDto field
     * ══════════════════════════════════════════════════════════════ */

    private void renderDetails() {
        detailsHost.removeAll();
        detailsHost.add(
                createSection(I18n.t("pilot.dialog.tab.general"), generalGrid()),
                createSection(I18n.t("budget.tab.financial"), financialGrid()),
                createSection(I18n.t("budget.details.section.workflow"), workflowGrid()));
    }

    private Div generalGrid() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.CODE, I18n.t("budget.field.code"), dash(budget.getCode()));
        addFieldToGrid(grid, VaadinIcon.BOOK, I18n.t("budget.field.name"), dash(budget.getName()));
        PilotEnumTag.addDetailField(grid, VaadinIcon.FOLDER, I18n.t("budget.field.category"),
                budget.getCategory(), "budget.category");
        PilotEnumTag.addDetailField(grid, VaadinIcon.CHECK_CIRCLE, I18n.t("budget.field.status"),
                budget.getStatus(), "budget.status");
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("budget.field.year"), dash(budget.getBudgetYear()));
        addFieldToGrid(grid, VaadinIcon.BRIEFCASE, I18n.t("budget.field.project"), dash(budget.getProject()));
        addFieldToGrid(grid, VaadinIcon.BRIEFCASE, I18n.t("budget.field.projectName"), dash(budget.getProjectName()));
        addFieldToGrid(grid, VaadinIcon.OFFICE, I18n.t("budget.field.department"), dash(budget.getDepartmentId()));
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("budget.field.responsible"), dash(budget.getResponsibleId()));
        addFieldToGrid(grid, VaadinIcon.LIST, I18n.t("budget.field.lineItems"),
                String.valueOf(budget.getLineItems() != null ? budget.getLineItems().size() : 0));
        addFieldToGrid(grid, VaadinIcon.PIE_CHART, I18n.t("budget.details.allocations"),
                String.valueOf(budget.getAllocations() != null ? budget.getAllocations().size() : 0));
        addFieldToGrid(grid, VaadinIcon.FILE_TEXT, I18n.t("budget.field.description"), dash(budget.getDescription()));
        addFieldToGrid(grid, VaadinIcon.COMMENT, I18n.t("budget.field.notes"), dash(budget.getNotes()));
        return grid;
    }

    private Div financialGrid() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.COINS, I18n.t("budget.field.currency"), dash(budget.getCurrency()));
        addFieldToGrid(grid, VaadinIcon.TAG, I18n.t("budget.field.accountCode"), dash(budget.getAccountCode()));
        addFieldToGrid(grid, VaadinIcon.WALLET, I18n.t("budget.field.planned"), formatMoney(budget.getPlannedAmount()));
        addFieldToGrid(grid, VaadinIcon.MONEY, I18n.t("budget.field.actual"), formatMoney(budget.getActualAmount()));
        addFieldToGrid(grid, VaadinIcon.SCALE, I18n.t("budget.field.variance"), formatMoney(budget.getVariance()));
        addFieldToGrid(grid, VaadinIcon.CHART, I18n.t("budget.field.executionRate"),
                budget.getExecutionRate() != null
                        ? budget.getExecutionRate().setScale(1, RoundingMode.HALF_UP).toPlainString() + "%"
                        : "-");
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("budget.field.startDate"), date(budget.getStartDate()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR, I18n.t("budget.field.endDate"), date(budget.getEndDate()));
        return grid;
    }

    private Div workflowGrid() {
        Div grid = createDetailGrid();
        addFieldToGrid(grid, VaadinIcon.USER, I18n.t("budget.field.submittedBy"), dash(budget.getSubmittedById()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, I18n.t("budget.field.submittedAt"),
                dash(budget.getSubmittedAt()));
        addFieldToGrid(grid, VaadinIcon.USER_CHECK, I18n.t("budget.field.approvedBy"), dash(budget.getApprovedById()));
        addFieldToGrid(grid, VaadinIcon.CALENDAR_CLOCK, I18n.t("budget.field.approvedAt"),
                dash(budget.getApprovedAt()));
        addFieldToGrid(grid, VaadinIcon.COMMENT, I18n.t("budget.field.rejectionReason"),
                dash(budget.getRejectionReason()));
        return grid;
    }

    /* ══════════════════════════════════════════════════════════════
     * Attachments — read-only (download only)
     * ══════════════════════════════════════════════════════════════ */

    /**
     * The manager is rebuilt on every tab activation so it always reflects the
     * freshest {@code budget.getAdditionalFiles()}.
     */
    private void renderFiles() {
        filesHost.removeAll();
        filesHost.add(AdditionalFilesManager.from(budget.getAdditionalFiles())
                .title(I18n.t("budget.field.additional.files"))
                .emptyMessage(I18n.t("budget.details.files.empty"))
                .readOnly(true)
                .downloader((fileId, version) -> budgetService.download(budget.getId(), fileId, version))
                .build());
    }

    /* ══════════════════════════════════════════════════════════════
     * Lines — grid + actions
     * ══════════════════════════════════════════════════════════════ */

    private Component buildLineTab() {
        lineList = buildLineItemsList();

        Button addLineBtn = new Button(I18n.t("budget.line.add.button"), VaadinIcon.PLUS_CIRCLE.create());
        addLineBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addLineBtn.addClickListener(e ->
                new CreateBudgetLineItemDialog(lineService, budget.getCode(), this::onLinesChanged).open());

        return gridTab(addLineBtn, lineList);
    }

    private void onLinesChanged() {
        refreshBudget();
        lineList.setItems(loadLineItems());
        renderDetails();
    }

    private static VerticalLayout gridTab(Button addButton, Component grid) {
        HorizontalLayout header = new HorizontalLayout(addButton);
        header.setWidthFull();
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        VerticalLayout layout = PilotDialogLayout.stack();
        layout.add(header, grid);
        return layout;
    }

    private List<BudgetLineItemDto> loadLineItems() {
        try {
            var response = lineService.findAllListFull();
            List<BudgetLineItemDto> all = response.getBody() != null
                    ? response.getBody() : new ArrayList<>();
            List<BudgetLineItemDto> filtered = all.stream()
                    .filter(l -> Objects.equals(l.getBudget(), budget.getCode()))
                    .sorted(Comparator.comparing(BudgetLineItemDto::getPosition,
                            Comparator.nullsLast(Comparator.naturalOrder())))
                    .collect(Collectors.toList());
            if (filtered.isEmpty() && !all.isEmpty()) {
                log.warn("Budget {} — {} lines in store, none matching budgetCode={}",
                        budget.getId(), all.size(), budget.getCode());
            }
            return filtered;
        } catch (Exception e) {
            log.error("Failed to load line items for budget {}", budget.getId(), e);
            return new ArrayList<>();
        }
    }

    private RowCardList<BudgetLineItemDto> buildLineItemsList() {
        return new RowCardList<BudgetLineItemDto>()
                .emptyText(I18n.t("common.empty.title"))
                .cardFactory(this::buildLineCard)
                .items(loadLineItems());
    }

    private RowCard buildLineCard(BudgetLineItemDto item) {
        BigDecimal planned = item.getPlannedAmount() != null ? item.getPlannedAmount() : BigDecimal.ZERO;
        BigDecimal actual = item.getActualAmount() != null ? item.getActualAmount() : BigDecimal.ZERO;
        return RowCard.create()
                .title(item.getName())
                .tag(item.getCategory() != null
                        ? PilotEnumTag.of(item.getCategory(), "budget.lineCategory") : null)
                .tag(item.getType() != null
                        ? PilotEnumTag.of(item.getType(), "budget.line.type") : null)
                .figure(I18n.t("budget.field.planned"), formatMoney(item.getPlannedAmount()))
                .figure(I18n.t("budget.field.actual"), formatMoney(item.getActualAmount()))
                .figure(I18n.t("budget.field.variance"), formatMoney(planned.subtract(actual)))
                .action(VaadinIcon.EYE, I18n.t("budget.line.details.tooltip"),
                        () -> new BudgetLineItemDetailsViewDialog(item, lineService).open())
                .action(VaadinIcon.EDIT, I18n.t("budget.line.edit.tooltip"),
                        () -> new UpdateBudgetLineItemDialog(lineService, item, this::onLinesChanged).open())
                .dangerAction(VaadinIcon.TRASH, I18n.t("budget.line.delete.tooltip"),
                        () -> new DeleteBudgetLineItemDialog(lineService, item, this::onLinesChanged).open());
    }
    /* ══════════════════════════════════════════════════════════════
     * Allocations — grid + actions
     * ══════════════════════════════════════════════════════════════ */

    private Component buildAllocationTab() {
        allocList = buildAllocationsList();

        Button addAllocBtn = new Button(I18n.t("budget.allocation.add.button"), VaadinIcon.PLUS_CIRCLE.create());
        addAllocBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addAllocBtn.addClickListener(e ->
                new CreateBudgetAllocationDialog(allocationService, budget.getCode(),
                        this::onAllocationsChanged).open());

        return gridTab(addAllocBtn, allocList);
    }

    private void onAllocationsChanged() {
        allocList.setItems(loadAllocations());
        renderDetails();
    }

    private List<BudgetAllocationDto> loadAllocations() {
        try {
            var response = allocationService.findAllListFull();
            List<BudgetAllocationDto> all = response.getBody() != null
                    ? response.getBody() : new ArrayList<>();
            List<BudgetAllocationDto> filtered = all.stream()
                    .filter(a -> Objects.equals(a.getBudget(), budget.getCode()))
                    .collect(Collectors.toList());
            if (filtered.isEmpty() && !all.isEmpty()) {
                log.warn("Budget {} — {} allocations in store, none matching budgetCode={}",
                        budget.getId(), all.size(), budget.getCode());
            }
            return filtered;
        } catch (Exception e) {
            log.error("Failed to load allocations for budget {}", budget.getId(), e);
            return new ArrayList<>();
        }
    }

    private RowCardList<BudgetAllocationDto> buildAllocationsList() {
        return new RowCardList<BudgetAllocationDto>()
                .emptyText(I18n.t("common.empty.title"))
                .cardFactory(this::buildAllocationCard)
                .items(loadAllocations());
    }

    private RowCard buildAllocationCard(BudgetAllocationDto item) {
        String percentage = item.getPercentage() != null
                ? item.getPercentage().setScale(1, RoundingMode.HALF_UP) + "%"
                : "-";
        return RowCard.create()
                .title(item.getTargetName())
                .tag(item.getAllocationType() != null
                        ? PilotEnumTag.of(item.getAllocationType(), "budget.allocation.type") : null)
                .fact(I18n.t("budget.allocation.field.allocatedAt"), date(item.getAllocatedAt()))
                .figure(I18n.t("budget.field.allocated"), formatMoney(item.getAllocatedAmount()))
                .figure(I18n.t("budget.field.percentage"), percentage)
                .action(VaadinIcon.EYE, I18n.t("budget.allocation.details.tooltip"),
                        () -> new BudgetAllocationDetailsViewDialog(item, allocationService).open())
                .action(VaadinIcon.EDIT, I18n.t("budget.allocation.edit.tooltip"),
                        () -> new UpdateBudgetAllocationDialog(allocationService, item,
                                this::onAllocationsChanged).open())
                .dangerAction(VaadinIcon.TRASH, I18n.t("budget.allocation.delete.tooltip"),
                        () -> new DeleteBudgetAllocationDialog(allocationService, item,
                                this::onAllocationsChanged).open());
    }
    /* ══════════════════════════════════════════════════════════════
     * Variance — computed client side
     * ══════════════════════════════════════════════════════════════ */

    private void renderVariance() {
        varianceHost.removeAll();

        BigDecimal planned = budget.getPlannedAmount() != null ? budget.getPlannedAmount() : BigDecimal.ZERO;
        BigDecimal actual = budget.getActualAmount() != null ? budget.getActualAmount() : BigDecimal.ZERO;
        BigDecimal variance = planned.subtract(actual);

        VerticalLayout summary = PilotDialogLayout.section(I18n.t("budget.variance.summary"), VaadinIcon.SCALE);
        summary.add(new Span(I18n.t("budget.field.planned") + ": " + formatMoney(planned)));
        summary.add(new Span(I18n.t("budget.field.actual") + ": " + formatMoney(actual)));

        Span varianceSpan = new Span(I18n.t("budget.field.variance") + ": " + formatMoney(variance));
        varianceSpan.addClassName(variance.signum() >= 0 ? "budget-variance-positive" : "budget-variance-negative");
        summary.add(varianceSpan);
        varianceHost.add(summary);

        Map<IEnumBudgetLineCategory.Types, BigDecimal[]> byCategory = new LinkedHashMap<>();
        for (BudgetLineItemDto line : loadLineItems()) {
            if (line.getCategory() == null) continue;
            BigDecimal[] bucket = byCategory.computeIfAbsent(line.getCategory(),
                    k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            if (line.getPlannedAmount() != null) bucket[0] = bucket[0].add(line.getPlannedAmount());
            if (line.getActualAmount() != null) bucket[1] = bucket[1].add(line.getActualAmount());
        }
        if (!byCategory.isEmpty()) {
            VerticalLayout breakdown = PilotDialogLayout.section(
                    I18n.t("budget.variance.by.category"), VaadinIcon.PIE_CHART);
            byCategory.forEach((category, values) -> {
                HorizontalLayout row = new HorizontalLayout(
                        PilotEnumTag.of(category, "budget.lineCategory"),
                        new Span(I18n.t("budget.field.planned") + " " + formatMoney(values[0]) + ", "
                                + I18n.t("budget.field.actual") + " " + formatMoney(values[1]) + ", "
                                + I18n.t("budget.field.variance") + " " + formatMoney(values[0].subtract(values[1]))));
                row.setAlignItems(FlexComponent.Alignment.CENTER);
                row.setSpacing(true);
                breakdown.add(row);
            });
            varianceHost.add(breakdown);
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * Forecast — simulation computed client side
     * ══════════════════════════════════════════════════════════════ */

    private Component buildForecastPanel() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("budget.forecast.title"), VaadinIcon.CALC);

        NumberField growthField = new NumberField(I18n.t("budget.field.growthRate"));
        growthField.setMin(0.0);
        growthField.setMax(1.0);
        growthField.setStep(0.05);
        growthField.setValue(DEFAULT_GROWTH_RATE);

        Button simulateBtn = new Button(I18n.t("budget.forecast.simulate"), VaadinIcon.CALC.create());
        simulateBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        VerticalLayout result = new VerticalLayout();
        result.setPadding(false);
        result.setSpacing(false);
        result.setWidthFull();

        simulateBtn.addClickListener(e -> {
            double rate = growthField.getValue() != null ? growthField.getValue() : 0.0;
            BigDecimal factor = BigDecimal.valueOf(1 + rate);

            BigDecimal planned = budget.getPlannedAmount() != null ? budget.getPlannedAmount() : BigDecimal.ZERO;
            BigDecimal actual = budget.getActualAmount() != null ? budget.getActualAmount() : BigDecimal.ZERO;
            BigDecimal forecastPlanned = planned.multiply(factor).setScale(2, RoundingMode.HALF_UP);
            BigDecimal forecastActual = actual.multiply(factor).setScale(2, RoundingMode.HALF_UP);

            result.removeAll();
            result.add(new Span(I18n.t("budget.field.planned") + ": " + formatMoney(forecastPlanned)));
            result.add(new Span(I18n.t("budget.field.actual") + ": " + formatMoney(forecastActual)));
            result.add(new Span(I18n.t("budget.field.variance") + ": "
                    + formatMoney(forecastPlanned.subtract(forecastActual))));
        });

        HorizontalLayout controls = new HorizontalLayout(growthField, simulateBtn);
        controls.setAlignItems(FlexComponent.Alignment.END);
        controls.setSpacing(true);

        section.add(controls, result);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * Refresh
     * ══════════════════════════════════════════════════════════════ */

    private void refreshBudget() {
        var response = budgetService.findById(budget.getId());
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            BudgetDto updated = response.getBody();
            budget.setPlannedAmount(updated.getPlannedAmount());
            budget.setActualAmount(updated.getActualAmount());
            budget.setExecutionRate(updated.getExecutionRate());
            budget.setVariance(updated.getVariance());
            budget.setLineItems(updated.getLineItems());
            budget.setAllocations(updated.getAllocations());
            budget.setAdditionalFiles(updated.getAdditionalFiles());
        }
        if (onRefresh != null) onRefresh.run();
    }

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    private static String date(LocalDate value) {
        return value == null ? "-" : value.format(DATE_FMT);
    }

    private String formatMoney(BigDecimal amount) {
        if (amount == null) return "-";
        String formatted = amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
        return budget.getCurrency() != null && !budget.getCurrency().isBlank()
                ? formatted + " " + budget.getCurrency()
                : formatted;
    }
}
