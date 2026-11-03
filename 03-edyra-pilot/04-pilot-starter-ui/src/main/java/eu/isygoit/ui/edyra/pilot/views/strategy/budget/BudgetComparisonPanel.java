package eu.isygoit.ui.edyra.pilot.views.strategy.budget;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.dto.data.DashboardResponseEnvelopeDto;
import eu.isygoit.dto.data.FinanceComparisonDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.StatCard;
import eu.isygoit.ui.common.component.StatCardGrid;
import eu.isygoit.ui.common.filters.FilterBar;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Currency;
import java.util.Locale;
import java.util.stream.IntStream;

@Slf4j
public class BudgetComparisonPanel extends VerticalLayout {

    private final DashboardStatsServiceApi dashboardStatsService;
    private final ComboBox<Integer> budgetYear = new ComboBox<>();
    private final DatePicker periodStart = new DatePicker();
    private final DatePicker periodEnd = new DatePicker();
    private final Div results = new Div();
    private final StatCard approvedBudgetCard = new StatCard(
            VaadinIcon.MONEY, StatCard.Variant.PRIMARY, I18n.t("budget.comparison.approved.annual"), "—");
    private final StatCard plannedExpensesCard = new StatCard(
            VaadinIcon.CASH, StatCard.Variant.WARNING, I18n.t("budget.comparison.expenses.planned"), "—");
    private final StatCard actualExpensesCard = new StatCard(
            VaadinIcon.CASH, StatCard.Variant.NEUTRAL, I18n.t("budget.comparison.expenses.actual"), "—");
    private final StatCard plannedRevenueCard = new StatCard(
            VaadinIcon.TRENDING_UP, StatCard.Variant.PRIMARY, I18n.t("budget.comparison.revenue.planned"), "—");
    private final StatCard receivedRevenueCard = new StatCard(
            VaadinIcon.TRENDING_UP, StatCard.Variant.SUCCESS, I18n.t("budget.comparison.revenue.received"), "—");
    private final StatCardGrid stats = new StatCardGrid(approvedBudgetCard, plannedExpensesCard,
            actualExpensesCard, plannedRevenueCard, receivedRevenueCard);

    public BudgetComparisonPanel(DashboardStatsServiceApi dashboardStatsService) {
        this.dashboardStatsService = dashboardStatsService;
        setPadding(false);
        setSpacing(true);
        setWidthFull();
        addClassName("budget-comparison");
        addClassName("admin-section");

        LocalDate today = LocalDate.now();
        budgetYear.setLabel(I18n.t("budget.comparison.year"));
        budgetYear.setItems(IntStream.rangeClosed(today.getYear() - 5, today.getYear() + 1)
                .boxed().toList());
        budgetYear.setValue(today.getYear());
        budgetYear.setItemLabelGenerator(String::valueOf);
        periodStart.setLabel(I18n.t("budget.comparison.period.start"));
        periodStart.setValue(LocalDate.of(today.getYear(), 1, 1));
        periodEnd.setLabel(I18n.t("budget.comparison.period.end"));
        periodEnd.setValue(today);
        budgetYear.addClassName("filter-control");
        periodStart.addClassName("filter-control");
        periodEnd.addClassName("filter-control");

        FilterBar filters = new FilterBar();
        filters.addControl(budgetYear, budgetYear::clear);
        filters.addControl(periodStart, periodStart::clear);
        filters.addControl(periodEnd, periodEnd::clear);
        filters.setOnRefresh(this::loadComparison);
        filters.setOnClear(() -> {
            int currentYear = LocalDate.now().getYear();
            budgetYear.setValue(currentYear);
            periodStart.setValue(LocalDate.of(currentYear, 1, 1));
            periodEnd.setValue(LocalDate.now());
            loadComparison();
        });

        results.setWidthFull();
        results.addClassName("budget-comparison__results");
        Div header = new Div(new H3(I18n.t("budget.comparison.title")),
                new Paragraph(I18n.t("budget.comparison.subtitle")));
        header.addClassName("admin-section__header");
        add(header, filters, stats, results);
        loadComparison();
    }

    private void loadComparison() {
        Integer year = budgetYear.getValue();
        LocalDate from = periodStart.getValue();
        LocalDate to = periodEnd.getValue();
        if (year == null || from == null || to == null || from.isAfter(to)) {
            showError(I18n.t("budget.comparison.invalid.period"));
            return;
        }

        try {
            ResponseEntity<DashboardResponseEnvelopeDto<FinanceComparisonDto>> response =
                    dashboardStatsService.getFinanceComparison(year, from, to);
            if (response == null || !response.getStatusCode().is2xxSuccessful()
                    || response.getBody() == null || response.getBody().getData() == null) {
                throw new IllegalStateException("Finance comparison service returned no data");
            }
            render(response.getBody().getData());
        } catch (RuntimeException exception) {
            log.error("Unable to load financial comparison for budget year {} and period {} to {}",
                    year, from, to, exception);
            showError(I18n.t("budget.comparison.load.error"));
        }
    }

    private void render(FinanceComparisonDto comparison) {
        Currency currency = Currency.getInstance(comparison.getCurrency());
        approvedBudgetCard.setValue(formatAmount(comparison.getApprovedAnnualBudget(), currency));
        plannedExpensesCard.setValue(formatAmount(comparison.getPlannedExpenses(), currency));
        actualExpensesCard.setValue(formatAmount(comparison.getActualExpenses(), currency));
        plannedRevenueCard.setValue(formatAmount(comparison.getPlannedRevenue(), currency));
        receivedRevenueCard.setValue(formatAmount(comparison.getReceivedRevenue(), currency));

        results.removeAll();
        Paragraph context = new Paragraph(I18n.t("budget.comparison.context",
                comparison.getBudgetYear(), comparison.getPeriodStart(), comparison.getPeriodEnd(),
                currency.getCurrencyCode(), comparison.getOrganizationalScope()));
        context.addClassName("budget-comparison__context");
        results.add(context);
        results.add(varianceRow(I18n.t("budget.comparison.expenses.planned"),
                comparison.getExpenseVariance(), comparison.getExpenseVariancePercentage(), currency));
        results.add(varianceRow(I18n.t("budget.comparison.revenue.planned"),
                comparison.getRevenueVariance(), comparison.getRevenueVariancePercentage(), currency));

        results.add(new Paragraph(I18n.t("budget.comparison.formula")));
        results.add(new Paragraph(I18n.t("budget.comparison.amount.definitions")));
        results.add(new Paragraph(I18n.t("budget.comparison.sources",
                comparison.getApprovedBudgetCount(), comparison.getBudgetLineItemCount(),
                comparison.getPaymentCount())));
        results.add(new Paragraph(I18n.t("budget.comparison.currency.limit")));
        results.add(new Anchor("edyra-pilot/enrollments",
                I18n.t("budget.comparison.source.payments")));
    }

    private Div varianceRow(String label, BigDecimal variance,
                            BigDecimal variancePercentage, Currency currency) {
        Div row = new Div(new Span(label), new Span(I18n.t("budget.comparison.variance",
                formatAmount(variance, currency), formatPercentage(variancePercentage))));
        row.addClassName("budget-comparison__row");
        return row;
    }

    private String formatAmount(BigDecimal amount, Currency currency) {
        if (amount == null) {
            return I18n.t("budget.comparison.unavailable");
        }
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.getDefault());
        format.setCurrency(currency);
        return format.format(amount);
    }

    private String formatPercentage(BigDecimal percentage) {
        return percentage == null
                ? I18n.t("budget.comparison.not-calculable")
                : String.format(Locale.getDefault(), "%+.2f%%", percentage);
    }

    private void showError(String message) {
        approvedBudgetCard.setValue("—");
        plannedExpensesCard.setValue("—");
        actualExpensesCard.setValue("—");
        plannedRevenueCard.setValue("—");
        receivedRevenueCard.setValue("—");
        results.removeAll();
        results.add(new Paragraph(message));
        Notification.show(message, 5000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
