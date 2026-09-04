package eu.isygoit.ui.edyra.pilot.views.strategy.budget;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dependency.CssImport;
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

import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;

@CssImport("./styles/split/15-budget.css")
public class BudgetCard extends BaseCard<BudgetView, Void> {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.00");

    private final BudgetDto budget;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public BudgetCard(BudgetView parentView, BudgetDto budget, Runnable onRefresh) {
        super(parentView, null);
        this.budget = budget;
        this.onRefresh = onRefresh;

        // Use standard card body style (no custom class needed)
        bodyContainer.addClassName("card__body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "card"; // BaseCard will apply this to the main container
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.addClassName("card__title-row"); // standard style

        Span nameSpan = buildTitleSpan(budget.getCode() + " - " + budget.getName(), budget.getName());
        nameSpan.addClassName("card__title"); // standard title style

        String statusLabel = I18n.t("budget.status." + budget.getStatus().name());
        Span statusChip = buildStatusChip(statusLabel, budget.getStatus());

        titleRow.add(nameSpan, statusChip);
        return titleRow;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = new Button(I18n.t("budget.details.button"), VaadinIcon.EYE.create());
        detailsBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        detailsBtn.addClickListener(e -> parentView.openBudgetDetails(budget));

        Button editBtn = createEditButton(I18n.t("budget.edit.tooltip"), () -> parentView.openUpdateDialog(budget));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("budget.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteBudget(budget));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Année et période
        String period = budget.getBudgetYear() +
                (budget.getStartDate() != null ? " (" + budget.getStartDate().format(DateTimeFormatter.ofPattern("dd/MM")) + " → " +
                        (budget.getEndDate() != null ? budget.getEndDate().format(DateTimeFormatter.ofPattern("dd/MM")) : "...") + ")" : "");
        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR, period));

        // Montant prévu
        String planned = budget.getPlannedAmount() != null ? DECIMAL_FORMAT.format(budget.getPlannedAmount()) + " €" : "-";
        bodyContainer.add(createInfoRow(VaadinIcon.WALLET, I18n.t("budget.plannedAmount.label") + ": " + planned));

        // Montant réalisé
        String actual = budget.getActualAmount() != null ? DECIMAL_FORMAT.format(budget.getActualAmount()) + " €" : "-";
        bodyContainer.add(createInfoRow(VaadinIcon.MONEY, I18n.t("budget.actualAmount.label") + ": " + actual));

        // Taux d'exécution + barre
        double rate = budget.getExecutionRate() != null ? budget.getExecutionRate() : 0.0;
        String rateLabel = String.format("%.1f%%", rate);
        HorizontalLayout rateRow = new HorizontalLayout();
        rateRow.setAlignItems(FlexComponent.Alignment.CENTER);
        rateRow.setSpacing(true);
        rateRow.addClassName("rate-row");

        ProgressBar progress = new ProgressBar();
        progress.setMin(0);
        progress.setMax(1);
        progress.setValue(rate / 100.0);
        progress.setWidth("100%");
        progress.addClassName("execution-progress-compact");
        String progressStyle = rate < 30 ? "error" : (rate < 70 ? "warning" : "success");
        progress.getElement().setAttribute("theme", progressStyle);

        Span rateSpan = new Span(rateLabel);
        rateSpan.addClassName("rate-span");
        rateSpan.addClassName(rate < 30 ? "rate-error" : (rate < 70 ? "rate-warning" : "rate-success"));
        rateRow.add(progress, rateSpan);
        bodyContainer.add(rateRow);

        // Département / Responsable (si renseigné)
        if (budget.getDepartment() != null && !budget.getDepartment().isBlank()) {
            bodyContainer.add(createInfoRow(VaadinIcon.BUILDING, budget.getDepartment()));
        }
    }

    private HorizontalLayout createInfoRow(VaadinIcon icon, String text) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.addClassName("meta-row"); // standard meta row

        Icon iconComponent = icon.create();
        iconComponent.addClassName("card__row-icon"); // standard icon class

        Span textSpan = new Span(text);
        textSpan.addClassName("card__row-value"); // standard value class

        row.add(iconComponent, textSpan);
        row.expand(textSpan);
        return row;
    }

    /**
     * Builds a status chip using standard CSS classes from 20-chips.css.
     */
    private Span buildStatusChip(String label, BudgetDto.BudgetStatus status) {
        Span chip = new Span(label);
        chip.addClassName("status-chip");
        String modifier = getStatusCssModifier(status);
        if (modifier != null) {
            chip.addClassName("status-chip--" + modifier);
        }
        return chip;
    }

    /**
     * Maps BudgetStatus to the CSS modifier used in 20-chips.css.
     */
    private String getStatusCssModifier(BudgetDto.BudgetStatus status) {
        return switch (status) {
            case DRAFT -> "inactive";      // reuse existing style
            case PLANNED -> "registered";  // reuse existing style
            case ACTIVE -> "active";
            case CLOSED -> "archived";     // closed is considered finished
            case ARCHIVED -> "archived";
        };
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}