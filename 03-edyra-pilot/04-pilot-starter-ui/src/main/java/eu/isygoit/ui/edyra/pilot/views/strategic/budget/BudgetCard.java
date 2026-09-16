package eu.isygoit.ui.edyra.pilot.views.strategic.budget;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BudgetCard extends BaseCard<BudgetView, Void> {

    private final BudgetDto budget;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public BudgetCard(BudgetView parentView, BudgetDto budget, Runnable onRefresh) {
        super(parentView, null);
        this.budget = budget;
        this.onRefresh = onRefresh;

        bodyContainer.addClassName("card__body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("card__title-row");

        Span nameSpan = buildTitleSpan(budget.getCode() + " - " + budget.getName(), budget.getName());
        nameSpan.addClassName("card__title");

        Span yearSpan = new Span(String.valueOf(budget.getBudgetYear()));
        yearSpan.addClassName("resource-code");
        yearSpan.getStyle()
                .set("font-size", "var(--lumo-font-size-xs)")
                .set("color", "var(--lumo-secondary-text-color)");

        String statusLabel = I18n.t("budget.status." + budget.getStatus().name());
        Span statusChip = buildStatusChip(budget.getStatus().name(), budget.getStatus().name(), statusLabel);

        titleRow.add(nameSpan, yearSpan, statusChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("budget.details.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openBudgetDetails(budget));

        Button editBtn = createEditButton(I18n.t("budget.edit.tooltip"),
                () -> parentView.openUpdateDialog(budget));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("budget.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteBudget(budget));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // ── Période ─────────────────────────────────────────────────
        if (budget.getStartDate() != null) {
            bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR, formatPeriod()));
        }

        // ── Devise ──────────────────────────────────────────────────
        bodyContainer.add(createInfoRow(VaadinIcon.COINS, budget.getCurrency()));

        // ── Montant prévu ───────────────────────────────────────────
        bodyContainer.add(createInfoRow(VaadinIcon.WALLET,
                I18n.t("budget.plannedAmount.label") + ": " + formatMoney(budget.getPlannedAmount())));

        // ── Montant réalisé ─────────────────────────────────────────
        bodyContainer.add(createInfoRow(VaadinIcon.MONEY,
                I18n.t("budget.actualAmount.label") + ": " + formatMoney(budget.getActualAmount())));

        // ── Écart (variance) ────────────────────────────────────────
        if (budget.getVariance() != null) {
            Span varianceRow = new Span(I18n.t("budget.field.variance") + ": " + formatMoney(budget.getVariance()));
            varianceRow.addClassName("card__row-value");
            varianceRow.getStyle().set("color",
                    budget.getVariance().signum() >= 0
                            ? "var(--lumo-success-color)"
                            : "var(--lumo-error-color)");
            bodyContainer.add(varianceRow);
        }

        // ── Taux d'exécution + barre ────────────────────────────────
        bodyContainer.add(buildExecutionRateRow());

        // ── Rattachement ────────────────────────────────────────────
        if (budget.getDepartmentId() != null) {
            bodyContainer.add(createInfoRow(VaadinIcon.BUILDING,
                    I18n.t("budget.field.department") + ": #" + budget.getDepartmentId()));
        }
        if (budget.getResponsibleId() != null) {
            bodyContainer.add(createInfoRow(VaadinIcon.USER,
                    I18n.t("budget.field.responsible") + ": #" + budget.getResponsibleId()));
        }
    }

    private HorizontalLayout buildExecutionRateRow() {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("rate-row");

        BigDecimal rate = budget.getExecutionRate() != null ? budget.getExecutionRate() : BigDecimal.ZERO;
        double dRate = rate.doubleValue();

        ProgressBar progress = new ProgressBar();
        progress.setMin(0);
        progress.setMax(1);
        progress.setValue(Math.min(dRate / 100.0, 1.0));
        progress.setWidth("100%");
        progress.addClassName("execution-progress-compact");
        String theme = dRate < 30 ? "error" : (dRate < 70 ? "warning" : "success");
        progress.getElement().setAttribute("theme", theme);

        Span rateSpan = new Span(String.format("%.1f%%", dRate));
        rateSpan.addClassName("rate-span");
        rateSpan.addClassName(dRate < 30 ? "rate-error" : (dRate < 70 ? "rate-warning" : "rate-success"));

        row.add(progress, rateSpan);
        return row;
    }

    private HorizontalLayout createInfoRow(VaadinIcon icon, String text) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.addClassName("card__row-icon");

        Span textSpan = new Span(text);
        textSpan.addClassName("card__row-value");

        row.add(iconComponent, textSpan);
        row.expand(textSpan);
        return row;
    }

    private String formatPeriod() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String start = budget.getStartDate() != null ? budget.getStartDate().format(fmt) : "…";
        String end = budget.getEndDate() != null ? budget.getEndDate().format(fmt) : "…";
        return start + " → " + end;
    }

    private String formatMoney(BigDecimal amount) {
        if (amount == null) return "-";
        String currency = budget.getCurrency() != null && !budget.getCurrency().isBlank()
                ? budget.getCurrency()
                : "EUR";
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString() + " " + currency;
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}