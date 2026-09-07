package eu.isygoit.ui.edyra.pilot.views.analysis.performance.panels;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.PerformanceService;

public class OverviewPanel extends VerticalLayout {

    private final PerformanceService service;
    private final Runnable onUpdateStats;

    public OverviewPanel(PerformanceService service, Runnable onUpdateStats) {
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

        Div grid = new Div();
        grid.addClassName("overview-grid");
        grid.setWidthFull();

        int totalStudents = service.getTotalStudents();
        double overallAvg = service.getOverallAverage();
        double overallPass = service.getOverallPassRate();
        int totalClasses = service.getTotalClasses();
        int totalSubjects = service.getTotalSubjects();
        double satisfaction = service.getOverallSatisfaction();
        double absenteeism = service.getOverallAbsenteeism();

        grid.add(createInfoCard(VaadinIcon.USERS, I18n.t("performance.overview.students"), String.valueOf(totalStudents), "primary"));
        grid.add(createInfoCard(VaadinIcon.CHART, I18n.t("performance.overview.avg"), String.format("%.1f", overallAvg), "primary"));
        grid.add(createInfoCard(VaadinIcon.CHECK_CIRCLE, I18n.t("performance.overview.passRate"), String.format("%.1f%%", overallPass), "success"));
        grid.add(createInfoCard(VaadinIcon.GROUP, I18n.t("performance.overview.classes"), String.valueOf(totalClasses), "contrast"));
        grid.add(createInfoCard(VaadinIcon.BOOK, I18n.t("performance.overview.subjects"), String.valueOf(totalSubjects), "contrast"));
        grid.add(createInfoCard(VaadinIcon.BOOKMARK, I18n.t("performance.overview.satisfaction"), String.format("%.1f%%", satisfaction), "success"));
        grid.add(createInfoCard(VaadinIcon.CALENDAR, I18n.t("performance.overview.absenteeism"), String.format("%.1f j", absenteeism), "warning"));

        infoBox.add(desc, grid);
        add(title, infoBox);
    }

    private Div createInfoCard(VaadinIcon icon, String label, String value, String theme) {
        Div card = new Div();
        card.addClassName("overview-card");
        if (theme != null) {
            card.addClassName("overview-card-" + theme);
        }

        com.vaadin.flow.component.icon.Icon iconComp = icon.create();
        iconComp.addClassName("overview-card__icon");

        com.vaadin.flow.component.html.Span valueSpan = new com.vaadin.flow.component.html.Span(value);
        valueSpan.addClassName("overview-card__value");

        com.vaadin.flow.component.html.Span labelSpan = new com.vaadin.flow.component.html.Span(label);
        labelSpan.addClassName("overview-card__label");

        card.add(iconComp, valueSpan, labelSpan);
        return card;
    }

    public void refresh() {
        if (onUpdateStats != null) onUpdateStats.run();
    }
}