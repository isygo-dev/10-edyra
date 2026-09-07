package eu.isygoit.ui.edyra.pilot.views.analysis.performance;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.PerformanceDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.card.BaseCard;

import java.text.DecimalFormat;
import java.util.Collections;
import java.util.List;

public class PerformanceCard extends BaseCard<PerformanceView, Void> {

    private final PerformanceDto dto;
    private final DecimalFormat df = new DecimalFormat("#0.0");
    private final DecimalFormat dfPercent = new DecimalFormat("#0.0");
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public PerformanceCard(PerformanceView parentView, PerformanceDto dto) {
        super(parentView, null);
        this.dto = dto;
        bodyContainer.addClassName("card__body");
        add(bodyContainer);
        initCard();
    }

    @Override
    protected String cardCssClassName() {
        return "performance-card";
    }

    @Override
    protected Component buildTitle() {
        HorizontalLayout header = new HorizontalLayout();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setSpacing(true);
        header.addClassName("card__title-row");

        // Icône matière avec couleur
        Icon subjectIcon = VaadinIcon.BOOK.create();
        subjectIcon.addClassName("subject-icon");

        String title = dto.getClassName() + " · " + dto.getSubjectName();
        Span titleSpan = buildTitleSpan(title, title);
        titleSpan.addClassName("card__title-text");

        // Badge année
        Span yearChip = buildStatusChip(String.valueOf(dto.getYear()), String.valueOf(dto.getYear()));
        yearChip.addClassName("badge year-badge");

        // Badge de performance
        Span perfBadge = buildPerformanceBadge(dto.getAverageScore());

        header.add(subjectIcon, titleSpan, yearChip, perfBadge);
        return header;
    }

    private Span buildPerformanceBadge(double avg) {
        String label;
        String theme;
        if (avg >= 14) {
            label = I18n.t("performance.badge.excellent");
            theme = "badge success";
        } else if (avg >= 12) {
            label = I18n.t("performance.badge.good");
            theme = "badge primary";
        } else if (avg >= 10) {
            label = I18n.t("performance.badge.average");
            theme = "badge warning";
        } else {
            label = I18n.t("performance.badge.poor");
            theme = "badge error";
        }
        Span badge = new Span(label);
        badge.getElement().getThemeList().add(theme);
        badge.addClassName("performance-badge");
        return badge;
    }

    @Override
    protected List<Button> buildActionButtons() {
        return Collections.emptyList();
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // --- Ligne 1 : Moyenne, Taux réussite, Écart type ---
        HorizontalLayout row1 = new HorizontalLayout();
        row1.setSpacing(true);
        row1.setWidthFull();
        row1.setJustifyContentMode(FlexComponent.JustifyContentMode.START);
        row1.add(createStatChip(VaadinIcon.CHART, I18n.t("performance.grid.average"), df.format(dto.getAverageScore()), "primary"));
        row1.add(createStatChip(VaadinIcon.CHECK_CIRCLE, I18n.t("performance.grid.passRate"), df.format(dto.getPassRate()) + "%", "success"));
        row1.add(createStatChip(VaadinIcon.SPLIT, I18n.t("performance.grid.stdDev"), df.format(dto.getStandardDeviation()), "contrast"));

        // --- Ligne 2 : Effectif, Rang, Progression ---
        HorizontalLayout row2 = new HorizontalLayout();
        row2.setSpacing(true);
        row2.setWidthFull();
        row2.setJustifyContentMode(FlexComponent.JustifyContentMode.START);
        row2.add(createStatChip(VaadinIcon.USERS, I18n.t("performance.grid.studentCount"), String.valueOf(dto.getStudentCount()), "contrast"));
        row2.add(createStatChip(VaadinIcon.TROPHY, I18n.t("performance.grid.rank"), "#" + dto.getRank(), "primary"));
        row2.add(createProgressChip(dto));

        // --- Ligne 3 : Écarts ---
        HorizontalLayout row3 = new HorizontalLayout();
        row3.setSpacing(true);
        row3.setWidthFull();
        row3.setJustifyContentMode(FlexComponent.JustifyContentMode.START);

        double gapRef = dto.getAverageScore() - dto.getBenchmark();
        row3.add(createGapChip(VaadinIcon.BAN, I18n.t("performance.grid.benchmark"), gapRef));

        double gapEst = dto.getAverageScore() - dto.getEstablishmentAverage();
        row3.add(createGapChip(VaadinIcon.BUILDING, I18n.t("performance.grid.estGap"), gapEst));

        // --- Ligne 4 : Satisfaction, Absentéisme, Notes extrêmes ---
        HorizontalLayout row4 = new HorizontalLayout();
        row4.setSpacing(true);
        row4.setWidthFull();
        row4.setJustifyContentMode(FlexComponent.JustifyContentMode.START);
        row4.add(createStatChip(VaadinIcon.BOOKMARK, I18n.t("performance.grid.satisfaction"), df.format(dto.getSatisfactionRate()) + "%", "success"));
        row4.add(createStatChip(VaadinIcon.CALENDAR, I18n.t("performance.grid.absenteeism"), String.valueOf(dto.getAbsenteeismDays()) + " j", "warning"));
        row4.add(createStatChip(VaadinIcon.ARROWS, I18n.t("performance.grid.range"), dto.getLowScore() + " – " + dto.getTopScore(), "contrast"));

        bodyContainer.add(row1, row2, row3, row4);
    }

    private HorizontalLayout createProgressChip(PerformanceDto dto) {
        double progress = dto.getProgressRate();
        String progressText = (progress >= 0 ? "+" : "") + dfPercent.format(progress) + "%";
        Icon trendIcon = progress >= 0 ? VaadinIcon.ARROW_UP.create() : VaadinIcon.ARROW_DOWN.create();
        trendIcon.setColor(progress >= 0 ? "var(--lumo-success-color)" : "var(--lumo-error-color)");

        Span progressSpan = new Span(progressText);
        progressSpan.getStyle().set("color", progress >= 0 ? "var(--lumo-success-color)" : "var(--lumo-error-color)");
        progressSpan.addClassName(LumoUtility.FontWeight.BOLD);

        HorizontalLayout chip = new HorizontalLayout();
        chip.setAlignItems(FlexComponent.Alignment.CENTER);
        chip.setSpacing(true);
        chip.addClassName("stat-chip");
        chip.addClassName("stat-chip-progress");

        Icon iconComp = VaadinIcon.TRENDING_UP.create();
        iconComp.setSize("16px");
        iconComp.getStyle().set("color", "var(--lumo-secondary-text-color)");

        Span labelSpan = new Span(I18n.t("performance.grid.progress") + ":");
        labelSpan.addClassName(LumoUtility.TextColor.SECONDARY);
        labelSpan.addClassName(LumoUtility.FontSize.XSMALL);

        chip.add(iconComp, labelSpan, trendIcon, progressSpan);
        return chip;
    }

    private HorizontalLayout createGapChip(VaadinIcon icon, String label, double gap) {
        String gapText = (gap >= 0 ? "+" : "") + df.format(gap);
        Icon gapIcon = gap >= 0 ? VaadinIcon.ARROW_UP.create() : VaadinIcon.ARROW_DOWN.create();
        gapIcon.setColor(gap >= 0 ? "var(--lumo-success-color)" : "var(--lumo-error-color)");

        Span gapSpan = new Span(gapText);
        gapSpan.getStyle().set("color", gap >= 0 ? "var(--lumo-success-color)" : "var(--lumo-error-color)");
        gapSpan.addClassName(LumoUtility.FontWeight.BOLD);

        HorizontalLayout chip = new HorizontalLayout();
        chip.setAlignItems(FlexComponent.Alignment.CENTER);
        chip.setSpacing(true);
        chip.addClassName("stat-chip");
        chip.addClassName("stat-chip-gap");

        Icon iconComp = icon.create();
        iconComp.setSize("16px");
        iconComp.getStyle().set("color", "var(--lumo-secondary-text-color)");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName(LumoUtility.TextColor.SECONDARY);
        labelSpan.addClassName(LumoUtility.FontSize.XSMALL);

        chip.add(iconComp, labelSpan, gapIcon, gapSpan);
        return chip;
    }

    private HorizontalLayout createStatChip(VaadinIcon icon, String label, String value, String theme) {
        HorizontalLayout chip = new HorizontalLayout();
        chip.setAlignItems(FlexComponent.Alignment.CENTER);
        chip.setSpacing(true);
        chip.addClassName("stat-chip");
        if (theme != null) {
            chip.addClassName("stat-chip-" + theme);
        }

        Icon iconComp = icon.create();
        iconComp.setSize("16px");
        iconComp.getStyle().set("color", "var(--lumo-secondary-text-color)");

        Span labelSpan = new Span(label + ":");
        labelSpan.addClassName(LumoUtility.TextColor.SECONDARY);
        labelSpan.addClassName(LumoUtility.FontSize.XSMALL);

        Span valueSpan = new Span(value);
        valueSpan.addClassName(LumoUtility.FontSize.SMALL);
        valueSpan.addClassName(LumoUtility.FontWeight.SEMIBOLD);

        chip.add(iconComp, labelSpan, valueSpan);
        return chip;
    }

    @Override
    protected void onCardAttach(com.vaadin.flow.component.AttachEvent event) {
        // nothing
    }
}