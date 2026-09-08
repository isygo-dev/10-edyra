package eu.isygoit.ui.edyra.pilot.views.analysis.kpi;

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
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.KpiDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class KpiCard extends BaseCard<KpiView, Void> {

    private final KpiDto kpi;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public KpiCard(KpiView parentView, KpiDto kpi, Runnable onRefresh) {
        super(parentView, null);
        this.kpi = kpi;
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
        HorizontalLayout header = new HorizontalLayout();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setSpacing(true);
        header.addClassName("card__title-row");

        Icon kpiIcon = VaadinIcon.CHART.create();
        kpiIcon.addClassName("kpi-icon");

        Span titleSpan = buildTitleSpan(kpi.getName(), kpi.getName());
        titleSpan.addClassName("card__title-text");

        // Status chip
        String statusKey = "kpi.status." + kpi.getStatus().toLowerCase();
        Span statusChip = buildStatusChip(I18n.t(statusKey), kpi.getStatus());
        statusChip.addClassName("status-badge");
        if ("OK".equals(kpi.getStatus())) {
            statusChip.getElement().getThemeList().add("badge success");
        } else if ("WARNING".equals(kpi.getStatus())) {
            statusChip.getElement().getThemeList().add("badge warning");
        } else {
            statusChip.getElement().getThemeList().add("badge error");
        }

        header.add(kpiIcon, titleSpan, statusChip);
        return header;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("kpi.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(kpi));

        Button editBtn = createEditButton(I18n.t("kpi.card.edit.tooltip"), () -> parentView.openUpdateDialog(kpi));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("kpi.card.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteKpi(kpi));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Category
        String categoryKey = "kpi.category." + kpi.getCategory().toLowerCase();
        bodyContainer.add(createIconRow(VaadinIcon.TAG, I18n.t("kpi.card.category"), I18n.t(categoryKey)));

        // Current value with unit
        bodyContainer.add(createIconRow(VaadinIcon.CHART_LINE, I18n.t("kpi.card.currentValue"),
                kpi.getCurrentValue() + " " + kpi.getUnit()));

        // Target value
        bodyContainer.add(createIconRow(VaadinIcon.BULLSEYE, I18n.t("kpi.card.targetValue"),
                kpi.getTargetValue() + " " + kpi.getUnit()));

        // Alert threshold
        bodyContainer.add(createIconRow(VaadinIcon.EXCLAMATION_CIRCLE, I18n.t("kpi.card.alertThreshold"),
                kpi.getAlertThreshold() + " " + kpi.getUnit()));

        // Frequency
        String freqKey = "kpi.frequency." + kpi.getCalculationFrequency().name().toLowerCase();
        bodyContainer.add(createIconRow(VaadinIcon.CLOCK, I18n.t("kpi.card.frequency"), I18n.t(freqKey)));

        // Last calculated
        if (kpi.getLastCalculated() != null) {
            String date = kpi.getLastCalculated().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            bodyContainer.add(createIconRow(VaadinIcon.CALENDAR, I18n.t("kpi.card.lastCalculated"), date));
        }

        // Progress bar relative to target (if target > 0)
        if (kpi.getTargetValue() > 0) {
            double progress = Math.min(1.0, kpi.getCurrentValue() / kpi.getTargetValue());
            HorizontalLayout progressRow = new HorizontalLayout();
            progressRow.setAlignItems(FlexComponent.Alignment.CENTER);
            progressRow.setSpacing(true);
            progressRow.setWidthFull();
            progressRow.addClassName("meta-row");

            Icon progressIcon = VaadinIcon.CHART_LINE.create();
            progressIcon.addClassName("card__row-icon");

            Span progressLabel = new Span(I18n.t("kpi.card.progressToTarget") + ":");
            progressLabel.addClassName(LumoUtility.FontWeight.SEMIBOLD);
            progressLabel.addClassName(LumoUtility.FontSize.XSMALL);
            progressLabel.addClassName("card__row-label");

            ProgressBar progressBar = new ProgressBar();
            progressBar.setValue(progress);
            progressBar.setWidth("100px");
            progressBar.addClassName("progress-bar-small");

            Span progressValue = new Span(String.format("%.0f%%", progress * 100));
            progressValue.addClassName(LumoUtility.FontSize.XSMALL);
            progressValue.addClassName(LumoUtility.FontWeight.SEMIBOLD);

            progressRow.add(progressIcon, progressLabel, progressBar, progressValue);
            bodyContainer.add(progressRow);
        }

        // Active indicator
        Span activeIcon = new Span(kpi.isActive() ? "✅" : "❌");
        activeIcon.addClassName("active-indicator");
        bodyContainer.add(createIconRow(VaadinIcon.OPTION, I18n.t("kpi.card.active"),
                kpi.isActive() ? I18n.t("kpi.active.yes") : I18n.t("kpi.active.no")));
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, String value) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("meta-row");

        Icon iconComponent = icon.create();
        iconComponent.addClassName("card__row-icon");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName(LumoUtility.FontWeight.SEMIBOLD);
        labelSpan.addClassName(LumoUtility.FontSize.XSMALL);
        labelSpan.addClassName("card__row-label");

        Span valueSpan = new Span(value);
        valueSpan.addClassName(LumoUtility.FontSize.XSMALL);
        valueSpan.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, valueSpan);
        row.expand(valueSpan);
        return row;
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}