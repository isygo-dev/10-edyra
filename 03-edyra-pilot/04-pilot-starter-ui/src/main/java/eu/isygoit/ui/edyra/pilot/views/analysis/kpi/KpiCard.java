package eu.isygoit.ui.edyra.pilot.views.analysis.kpi;

import com.vaadin.flow.component.AttachEvent;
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
import eu.isygoit.dto.data.KpiMinDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.util.List;

public class KpiCard extends BaseCard<KpiView, Void> {

    private final KpiMinDto kpi;
    private final Runnable onRefresh;
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public KpiCard(KpiView parentView, KpiMinDto kpi, Runnable onRefresh) {
        super(parentView, null);
        this.kpi = kpi;
        this.onRefresh = onRefresh;
        bodyContainer.addClassName("card__body");
        add(bodyContainer);
        initCard();
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private static String withUnit(Double value, String unit) {
        if (value == null) {
            return I18n.t("edyra.pilot.dashboard.kpi.valueUnavailable");
        }
        return unit == null || unit.isBlank() ? value.toString() : value + " " + unit;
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

        Span titleSpan = buildTitleSpan(nz(kpi.getName()), nz(kpi.getName()));
        titleSpan.addClassName("card__title-text");

        // Status chip — status is a String, null-safe
        Span statusChip = eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(
                kpi.getStatus(), "kpi.status");
        statusChip.addClassName("status-badge");

        header.add(kpiIcon, titleSpan, statusChip);
        return header;
    }

    @Override
    protected List<Button> buildActionButtons() {
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("kpi.card.view.tooltip"));
        detailsBtn.addClickListener(e -> parentView.openDetailsDialog(kpi));

        Button editBtn = createEditButton(I18n.t("kpi.card.edit.tooltip"),
                () -> parentView.updateKpi(kpi));

        Button deleteBtn = createIconButton(VaadinIcon.TRASH, I18n.t("kpi.card.delete.tooltip"));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> parentView.deleteKpi(kpi));

        return List.of(detailsBtn, editBtn, deleteBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Category — String, null-safe
        bodyContainer.add(createIconRow(VaadinIcon.TAG, I18n.t("kpi.card.category"),
                eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.of(kpi.getCategory(), "kpi.category")));

        // Current value with unit
        bodyContainer.add(createIconRow(VaadinIcon.CHART_LINE, I18n.t("kpi.card.currentValue"),
                withUnit(kpi.getCurrentValue(), kpi.getUnit())));

        // Target value
        bodyContainer.add(createIconRow(VaadinIcon.BULLSEYE, I18n.t("kpi.card.targetValue"),
                withUnit(kpi.getTargetValue(), kpi.getUnit())));

        // Progress bar relative to target
        if (kpi.getCurrentValue() != null && kpi.getTargetValue() != null && kpi.getTargetValue() > 0) {
            bodyContainer.add(createProgressRow(
                    Math.max(0.0, Math.min(1.0, kpi.getCurrentValue() / kpi.getTargetValue()))));
        }

        // Active
        bodyContainer.add(createIconRow(VaadinIcon.OPTION, I18n.t("kpi.card.active"),
                eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag.ofLabel(
                        kpi.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED
                                ? I18n.t("kpi.active.yes") : I18n.t("kpi.active.no"),
                        kpi.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED ? "ACTIVE" : "INACTIVE")));
    }

    private HorizontalLayout createProgressRow(double progress) {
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
        return progressRow;
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, String value) {
        return createIconRow(icon, label, new Span(value != null ? value : ""));
    }

    private HorizontalLayout createIconRow(VaadinIcon icon, String label, Component value) {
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

        value.addClassName(LumoUtility.FontSize.XSMALL);
        value.addClassName("card__row-value");

        row.add(iconComponent, labelSpan, value);
        row.expand(value);
        return row;
    }

    @Override
    protected void onCardAttach(AttachEvent event) {
        // nothing
    }
}