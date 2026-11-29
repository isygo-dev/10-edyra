package eu.isygoit.ui.edyra.studio.views.analysis.performance.panels;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.api.PerformanceServiceApi;
import eu.isygoit.i18n.I18n;

public class OverviewPanel extends VerticalLayout {

    private final PerformanceServiceApi service;
    private final Runnable onUpdateStats;
    private final Div grid = new Div();

    public OverviewPanel(PerformanceServiceApi service, Runnable onUpdateStats) {
        this.service = service;
        this.onUpdateStats = onUpdateStats;
        setPadding(true);
        setSpacing(true);
        setWidthFull();
        addClassName("general-settings-panel");

        H3 title = new H3(I18n.t("performance.overview.title"));
        title.addClassName(LumoUtility.FontSize.LARGE);
        title.addClassName(LumoUtility.Margin.Bottom.SMALL);

        Div infoBox = new Div();
        infoBox.addClassName("info-box");
        infoBox.setWidthFull();

        Paragraph desc = new Paragraph(I18n.t("performance.overview.description"));
        desc.addClassName(LumoUtility.TextColor.SECONDARY);

        grid.addClassName("overview-grid");
        grid.setWidthFull();
        grid.addClassName("edyra-analysis-performance-panels-overview-panel-grid-7e8cfb9");
        grid.addClassName("edyra-analysis-performance-panels-overview-panel-grid-bdfa9aa");
        grid.addClassName("edyra-analysis-performance-panels-overview-panel-grid-5337a12");

        infoBox.add(desc, grid);
        add(title, infoBox);

        refresh();
    }

    public void refresh() {
        grid.removeAll();
        int totalStudents = service.getTotalStudents();
        double overallAvg = service.getOverallAverage();
        double overallPass = service.getOverallPassRate();
        int totalClasses = service.getTotalClasses();
        int totalSubjects = service.getTotalSubjects();
        double satisfaction = service.getOverallSatisfaction();
        double absenteeism = service.getOverallAbsenteeism();

        grid.add(createStatCard(I18n.t("performance.overview.students"), String.valueOf(totalStudents), VaadinIcon.USERS, "primary"));
        grid.add(createStatCard(I18n.t("performance.overview.avg"), String.format("%.1f", overallAvg), VaadinIcon.CHART, "primary"));
        grid.add(createStatCard(I18n.t("performance.overview.passRate"), String.format("%.1f%%", overallPass), VaadinIcon.CHECK_CIRCLE, "success"));
        grid.add(createStatCard(I18n.t("performance.overview.classes"), String.valueOf(totalClasses), VaadinIcon.GROUP, "contrast"));
        grid.add(createStatCard(I18n.t("performance.overview.subjects"), String.valueOf(totalSubjects), VaadinIcon.BOOK, "contrast"));
        grid.add(createStatCard(I18n.t("performance.overview.satisfaction"), String.format("%.1f%%", satisfaction), VaadinIcon.BOOKMARK, "success"));
        grid.add(createStatCard(I18n.t("performance.overview.absenteeism"), String.format("%.1f j", absenteeism), VaadinIcon.CALENDAR, "warning"));

        if (onUpdateStats != null) onUpdateStats.run();
    }

    private Div createStatCard(String label, String value, VaadinIcon icon, String theme) {
        Div card = new Div();
        card.addClassName("stat-card");
        card.addClassName("stat-card--metric");
        if (theme != null) card.addClassName("stat-card-" + theme);

        Div iconWrap = new Div(icon.create());
        iconWrap.addClassName("stat-card__icon");

        Div valueDiv = new Div(value);
        valueDiv.addClassName("stat-card__value");

        Div labelDiv = new Div(label);
        labelDiv.addClassName("stat-card__label");

        VerticalLayout layout = new VerticalLayout(iconWrap, valueDiv, labelDiv);
        layout.addClassName("stat-card__content");
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setAlignItems(FlexComponent.Alignment.START);
        card.add(layout);
        return card;
    }
}