package eu.isygoit.ui.edyra.pilot.views.strategy.budget;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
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

public class BudgetCard extends BaseCard<BudgetView, Void> {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.00");

    private final BudgetDto budget;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public BudgetCard(BudgetView parentView, BudgetDto budget, Runnable onRefresh) {
        super(parentView, null);
        this.budget = budget;
        this.onRefresh = onRefresh;

        bodyContainer.setPadding(false);
        bodyContainer.setSpacing(false);
        bodyContainer.setWidthFull();
        bodyContainer.setFlexGrow(1);
        bodyContainer.addClassName("budget-card-body");
        add(bodyContainer);

        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "budget-card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout titleRow = new HorizontalLayout();
        titleRow.setAlignItems(FlexComponent.Alignment.CENTER);
        titleRow.setSpacing(true);
        titleRow.setWidthFull();

        Span nameSpan = buildTitleSpan(budget.getCode() + " - " + budget.getName(), budget.getName());
        nameSpan.addClassName("budget-card__name");

        String statusLabel = I18n.t("budget.status." + budget.getStatus().name());
        Span statusChip = buildStatusChip(statusLabel, statusLabel);
        applyChipColor(statusChip, getChipColorForStatus(budget.getStatus()));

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

        // Année et période condensés
        String period = budget.getBudgetYear() +
                (budget.getStartDate() != null ? " (" + budget.getStartDate().format(DateTimeFormatter.ofPattern("dd/MM")) + " → " +
                        (budget.getEndDate() != null ? budget.getEndDate().format(DateTimeFormatter.ofPattern("dd/MM")) : "...") + ")" : "");
        bodyContainer.add(createInfoRow(VaadinIcon.CALENDAR, period));

        // Montants en une ligne
        String planned = budget.getPlannedAmount() != null ? DECIMAL_FORMAT.format(budget.getPlannedAmount()) + " €" : "-";
        String actual = budget.getActualAmount() != null ? DECIMAL_FORMAT.format(budget.getActualAmount()) + " €" : "-";
        bodyContainer.add(createInfoRow(VaadinIcon.MONEY, "Prévu: " + planned + " | Réalisé: " + actual));

        // Taux d'exécution + barre
        double rate = budget.getExecutionRate() != null ? budget.getExecutionRate() : 0.0;
        String rateLabel = String.format("%.1f%%", rate);
        HorizontalLayout rateRow = new HorizontalLayout();
        rateRow.setAlignItems(FlexComponent.Alignment.CENTER);
        rateRow.setSpacing(true);
        rateRow.setWidthFull();

        ProgressBar progress = new ProgressBar();
        progress.setMin(0);
        progress.setMax(1);
        progress.setValue(rate / 100.0);
        progress.setWidth("100%");
        progress.addClassName("execution-progress-compact");
        String progressStyle = rate < 30 ? "error" : (rate < 70 ? "warning" : "success");
        progress.getElement().setAttribute("theme", progressStyle);

        Span rateSpan = new Span(rateLabel);
        rateSpan.getStyle().set("font-weight", "600");
        rateSpan.getStyle().set("color", rate < 30 ? "var(--lumo-error-color)" : (rate < 70 ? "var(--lumo-warning-color)" : "var(--lumo-success-color)"));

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
        row.setWidthFull();
        row.addClassName("meta-row");
        row.add(icon.create());
        Span textSpan = new Span(text);
        textSpan.getStyle().set("font-size", "var(--lumo-font-size-xs)");
        textSpan.getStyle().set("color", "var(--lumo-secondary-text-color)");
        row.add(textSpan);
        row.expand(textSpan);
        return row;
    }

    private ChipColor getChipColorForStatus(BudgetDto.BudgetStatus status) {
        return switch (status) {
            case DRAFT -> ChipColor.NEUTRAL;
            case PLANNED -> ChipColor.INFO;
            case ACTIVE -> ChipColor.SUCCESS;
            case CLOSED -> ChipColor.WARNING;
            case ARCHIVED -> ChipColor.NEUTRAL;
        };
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}