package eu.isygoit.ui.edyra.studio.views.analysis.performance;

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
import java.util.List;
import java.util.function.Consumer;

public class PerformanceCard extends BaseCard<PerformanceView, Void> {

    private final PerformanceDto dto;
    private final Consumer<PerformanceDto> onViewDetails;
    private final DecimalFormat df = new DecimalFormat("#0.0");
    private final VerticalLayout bodyContainer = new VerticalLayout();

    public PerformanceCard(Void parentView, PerformanceDto dto, Consumer<PerformanceDto> onViewDetails) {
        super(null, null);
        this.dto = dto;
        this.onViewDetails = onViewDetails;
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

        Icon subjectIcon = VaadinIcon.BOOK.create();
        subjectIcon.addClassName("subject-icon");

        String title = dto.getClassName() + " · " + dto.getSubjectName();
        Span titleSpan = buildTitleSpan(title, title);
        titleSpan.addClassName("card__title-text");

        // Year chip
        String yearStr = String.valueOf(dto.getYear());
        Span yearChip = eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag.ofLabel(yearStr, yearStr);
        yearChip.addClassName("badge");
        yearChip.addClassName("year-badge");

        // Performance badge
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
        Button detailsBtn = createIconButton(VaadinIcon.EYE, I18n.t("performance.card.view.tooltip"));
        detailsBtn.addClickListener(e -> {
            if (onViewDetails != null) onViewDetails.accept(dto);
        });
        return List.of(detailsBtn);
    }

    @Override
    protected void buildBodyRows() {
        bodyContainer.removeAll();

        // Row 1: Academic
        bodyContainer.add(createIconRow(VaadinIcon.CHART, I18n.t("performance.card.avg"), df.format(dto.getAverageScore())));
        bodyContainer.add(createIconRow(VaadinIcon.CHECK_CIRCLE, I18n.t("performance.card.passRate"), df.format(dto.getPassRate()) + "%"));
        bodyContainer.add(createIconRow(VaadinIcon.SPLIT, I18n.t("performance.card.stdDev"), df.format(dto.getStandardDeviation())));

        // Row 2: Context
        bodyContainer.add(createIconRow(VaadinIcon.USERS, I18n.t("performance.card.students"), String.valueOf(dto.getStudentCount())));
        bodyContainer.add(createIconRow(VaadinIcon.TROPHY, I18n.t("performance.card.rank"), "#" + dto.getRank()));
        bodyContainer.add(createIconRow(VaadinIcon.TRENDING_UP, I18n.t("performance.card.progress"),
                (dto.getProgressRate() >= 0 ? "+" : "") + df.format(dto.getProgressRate()) + "%"));

        // Row 3: Comparison
        double gapBench = dto.getAverageScore() - dto.getBenchmark();
        bodyContainer.add(createIconRow(VaadinIcon.BAN, I18n.t("performance.card.benchmarkGap"),
                (gapBench >= 0 ? "+" : "") + df.format(gapBench)));
        double gapEst = dto.getAverageScore() - dto.getEstablishmentAverage();
        bodyContainer.add(createIconRow(VaadinIcon.BUILDING, I18n.t("performance.card.estGap"),
                (gapEst >= 0 ? "+" : "") + df.format(gapEst)));

        // Row 4: Additional
        bodyContainer.add(createIconRow(VaadinIcon.BOOKMARK, I18n.t("performance.card.satisfaction"), df.format(dto.getSatisfactionRate()) + "%"));
        bodyContainer.add(createIconRow(VaadinIcon.CALENDAR, I18n.t("performance.card.absenteeism"), dto.getAbsenteeismDays() + " j"));
        bodyContainer.add(createIconRow(VaadinIcon.ARROWS, I18n.t("performance.card.range"), dto.getLowScore() + " – " + dto.getTopScore()));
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