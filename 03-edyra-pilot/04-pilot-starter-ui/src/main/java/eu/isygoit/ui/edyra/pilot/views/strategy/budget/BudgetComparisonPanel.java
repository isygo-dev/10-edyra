package eu.isygoit.ui.edyra.pilot.views.strategy.budget;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.dto.data.DashboardResponseEnvelopeDto;
import eu.isygoit.dto.data.FinanceComparisonDto;
import eu.isygoit.i18n.I18n;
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

    public BudgetComparisonPanel(DashboardStatsServiceApi dashboardStatsService) {
        this.dashboardStatsService = dashboardStatsService;
        setPadding(true);
        setSpacing(true);
        setWidthFull();
        addClassName("budget-comparison");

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

        Button compare = new Button(I18n.t("budget.comparison.run"));
        compare.addClickListener(event -> loadComparison());
        HorizontalLayout filters = new HorizontalLayout(budgetYear, periodStart, periodEnd, compare);
        filters.setAlignItems(FlexComponent.Alignment.END);
        filters.setWidthFull();

        results.setWidthFull();
        add(new H4(I18n.t("budget.comparison.title")),
                new Paragraph(I18n.t("budget.comparison.subtitle")),
                filters, results);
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
            if (response == null || response.getBody() == null || response.getBody().getData() == null) {
                showError(I18n.t("budget.comparison.load.error"));
                return;
            }
            render(response.getBody().getData());
        } catch (RuntimeException exception) {
            log.error("Unable to load financial comparison for budget year {} and period {} to {}",
                    year, from, to, exception);
            showError(I18n.t("budget.comparison.load.error"));
        }
    }

    private void render(FinanceComparisonDto comparison) {
        results.removeAll();
        results.add(new Paragraph(I18n.t("budget.comparison.context",
                comparison.getBudgetYear(), comparison.getPeriodStart(), comparison.getPeriodEnd(),
                comparison.getCurrency(), comparison.getOrganizationalScope())));

        results.add(amountRow(I18n.t("budget.comparison.approved.annual"),
                comparison.getApprovedAnnualBudget(), null, null, false));
        results.add(amountRow(I18n.t("budget.comparison.expenses.planned"),
                comparison.getPlannedExpenses(), comparison.getExpenseVariance(),
                comparison.getExpenseVariancePercentage(), true));
        results.add(amountRow(I18n.t("budget.comparison.expenses.actual"),
                comparison.getActualExpenses(), null, null, false));
        results.add(amountRow(I18n.t("budget.comparison.revenue.planned"),
                comparison.getPlannedRevenue(), comparison.getRevenueVariance(),
                comparison.getRevenueVariancePercentage(), true));
        results.add(amountRow(I18n.t("budget.comparison.revenue.received"),
                comparison.getReceivedRevenue(), null, null, false));

        results.add(new Paragraph(I18n.t("budget.comparison.formula")));
        results.add(new Paragraph(I18n.t("budget.comparison.amount.definitions")));
        results.add(new Paragraph(I18n.t("budget.comparison.sources",
                comparison.getApprovedBudgetCount(), comparison.getBudgetLineItemCount(),
                comparison.getPaymentCount())));
        results.add(new Paragraph(I18n.t("budget.comparison.currency.limit")));
        results.add(new Anchor("edyra-pilot/enrollments",
                I18n.t("budget.comparison.source.payments")));
    }

    private HorizontalLayout amountRow(String label, BigDecimal amount,
                                       BigDecimal variance, BigDecimal variancePercentage,
                                       boolean includeVariance) {
        HorizontalLayout row = new HorizontalLayout(
                new Span(label),
                new Span(formatAmount(amount)));
        row.setWidthFull();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.addClassName("budget-comparison__row");
        if (includeVariance) {
            row.add(new Span(I18n.t("budget.comparison.variance",
                    formatAmount(variance), formatPercentage(variancePercentage))));
        }
        return row;
    }

    private String formatAmount(BigDecimal amount) {
        if (amount == null) {
            return I18n.t("budget.comparison.unavailable");
        }
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.getDefault());
        format.setCurrency(Currency.getInstance("EUR"));
        return format.format(amount);
    }

    private String formatPercentage(BigDecimal percentage) {
        return percentage == null
                ? I18n.t("budget.comparison.not-calculable")
                : String.format(Locale.getDefault(), "%+.2f%%", percentage);
    }

    private void showError(String message) {
        results.removeAll();
        results.add(new Paragraph(message));
        Notification.show(message, 5000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
