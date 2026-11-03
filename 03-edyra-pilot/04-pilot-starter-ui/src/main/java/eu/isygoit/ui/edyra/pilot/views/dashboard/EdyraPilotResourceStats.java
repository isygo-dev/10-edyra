package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H5;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import eu.isygoit.dto.data.FinanceComparisonDto;
import eu.isygoit.dto.data.StaffStatsDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;

/**
 * Resources and staff statistics section.
 * Displays resource KPIs and exercise-scoped financial comparisons.
 */
public class EdyraPilotResourceStats extends AbstractStatSection {

    private final Div budgetChartContainer = new Div();
    private StatCard budgetCard;
    private StatCard staffCard;
    private StatCard revenueCard;
    private StatCard actualBudgetCard;
    private final Div revenueComparison = new Div();

    public EdyraPilotResourceStats() {
        super("edyra.pilot.stats.section.resources");
        EdyraPilotDashboardStyles.applySectionHeader(this, VaadinIcon.INSTITUTION);
        HorizontalLayout kpis = (HorizontalLayout) getComponentAt(1);
        kpis.addClassName("dashboard-kpis");
        kpis.getStyle().set("display", "grid");
        kpis.getStyle().set("grid-template-columns", "repeat(auto-fit, minmax(240px, 1fr))");
        kpis.getStyle().set("gap", "var(--lumo-space-l)");
        kpis.getStyle().set("padding", "var(--lumo-space-l)");
        kpis.setWidthFull();

        budgetCard = addCard(VaadinIcon.CASH, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.budget", null);
        staffCard = addCard(VaadinIcon.USERS, StatCard.Variant.SUCCESS,
                "edyra.pilot.stats.staff", null);
        revenueCard = addCard(VaadinIcon.CASH, StatCard.Variant.WARNING,
                "edyra.pilot.stats.revenue", null);
        actualBudgetCard = addCard(VaadinIcon.BAR_CHART, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.actual.budget", null);

        revenueComparison.addClassName("edyra-dashboard-finance-comparison");
        revenueComparison.setVisible(false);
        add(revenueComparison);

        budgetChartContainer.setWidthFull();
        budgetChartContainer.addClassName("dashboard-chart-container");
        budgetChartContainer.getStyle().set("padding", "0 var(--lumo-space-l) var(--lumo-space-l) var(--lumo-space-l)");
        add(budgetChartContainer);
    }

    @Override
    public void loadStatistics() {
        // Now loaded via parent panel
    }

    public void loadFinanceComparison(FinanceComparisonDto stats) {
        BigDecimal executionRate = stats.getActualExpenses() == null || stats.getPlannedExpenses() == null
                || stats.getPlannedExpenses().compareTo(BigDecimal.ZERO) == 0
                ? null
                : stats.getActualExpenses().multiply(BigDecimal.valueOf(100))
                        .divide(stats.getPlannedExpenses(), 2, java.math.RoundingMode.HALF_UP);
        setCardValue(budgetCard, executionRate == null
                ? I18n.t("budget.comparison.not-calculable")
                : String.format(Locale.getDefault(), "%.1f%%", executionRate));
        setCardValue(revenueCard, formatAmount(stats.getReceivedRevenue()));
        setCardValue(actualBudgetCard, formatAmount(stats.getActualExpenses()));
        revenueComparison.setText(I18n.t("budget.comparison.context",
                stats.getBudgetYear(), stats.getPeriodStart(), stats.getPeriodEnd(),
                stats.getCurrency(), stats.getOrganizationalScope()));
        revenueComparison.setVisible(true);
        budgetChartContainer.removeAll();
        H5 comparisonTitle = new H5(I18n.t("budget.comparison.title"));
        comparisonTitle.addClassName("dashboard-card__subtitle");
        budgetChartContainer.add(comparisonTitle,
                new Paragraph(I18n.t("budget.comparison.variance",
                        formatAmount(stats.getExpenseVariance()),
                        formatPercentage(stats.getExpenseVariancePercentage()))),
                new Paragraph(I18n.t("budget.comparison.variance",
                        formatAmount(stats.getRevenueVariance()),
                        formatPercentage(stats.getRevenueVariancePercentage()))),
                new Paragraph(I18n.t("budget.comparison.formula")),
                new Paragraph(I18n.t("budget.comparison.amount.definitions")),
                new Paragraph(I18n.t("budget.comparison.sources",
                        stats.getApprovedBudgetCount(), stats.getBudgetLineItemCount(), stats.getPaymentCount())),
                new Paragraph(I18n.t("budget.comparison.currency.limit")));
    }

    public void loadStaffStatistics(StaffStatsDto stats) {
        setCardValue(staffCard, formatCount(stats.getTotalStaff()));
    }

    private String formatCount(long value) {
        return NumberFormat.getIntegerInstance(Locale.getDefault()).format(value);
    }

    private String formatAmount(BigDecimal value) {
        if (value == null) {
            return I18n.t("budget.comparison.unavailable");
        }
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.getDefault());
        format.setCurrency(Currency.getInstance("EUR"));
        return format.format(value);
    }

    private String formatPercentage(BigDecimal percentage) {
        return percentage == null
                ? I18n.t("budget.comparison.not-calculable")
                : String.format(Locale.getDefault(), "%+.2f%%", percentage);
    }
}