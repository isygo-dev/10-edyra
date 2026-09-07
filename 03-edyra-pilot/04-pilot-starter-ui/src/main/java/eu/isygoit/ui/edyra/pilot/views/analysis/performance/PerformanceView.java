package eu.isygoit.ui.edyra.pilot.views.analysis.performance;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.PerformanceService;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.analysis.performance.panels.*;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/performance", layout = EdyraPilotMainLayout.class)
@PageTitle("Performance")
@PermitAll
public class PerformanceView extends ManagementVerticalView {

    private final PerformanceService service;

    private final Tabs tabs;
    private final VerticalLayout tabContent = new VerticalLayout();

    private final OverviewPanel overviewPanel;
    private final ByClassPanel byClassPanel;
    private final BySubjectPanel bySubjectPanel;
    private final TrendPanel trendPanel;

    private final HorizontalLayout statsRow = new HorizontalLayout();
    private final Div statsContainer = new Div();

    private Tab overviewTab;
    private Tab byClassTab;
    private Tab bySubjectTab;
    private Tab trendTab;

    @Autowired
    public PerformanceView(PerformanceService service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("performance-view");

        // Header
        Div headerBlock = new Div();
        headerBlock.addClassName("performance-header");
        H2 header = new H2(I18n.t("performance.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("performance.view.subtitle"));
        subtitle.addClassName("performance-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // Stats row
        buildStatsRow();
        add(statsContainer);

        // Panels
        overviewPanel = new OverviewPanel(service, this::updateStats);
        byClassPanel = new ByClassPanel(service, this::updateStats);
        bySubjectPanel = new BySubjectPanel(service, this::updateStats);
        trendPanel = new TrendPanel(service, this::updateStats);

        // Tabs
        tabs = new Tabs();
        overviewTab = buildTab(VaadinIcon.DASHBOARD, I18n.t("performance.tab.overview"));
        byClassTab = buildTab(VaadinIcon.USERS, I18n.t("performance.tab.byClass"));
        bySubjectTab = buildTab(VaadinIcon.BOOK, I18n.t("performance.tab.bySubject"));
        trendTab = buildTab(VaadinIcon.CHART_LINE, I18n.t("performance.tab.trend"));

        tabs.add(overviewTab, byClassTab, bySubjectTab, trendTab);
        tabs.setSelectedTab(overviewTab);

        tabContent.add(overviewPanel);
        tabContent.setPadding(false);
        tabContent.setSpacing(false);
        tabContent.setWidthFull();

        tabs.addSelectedChangeListener(event -> {
            tabContent.removeAll();
            if (event.getSelectedTab().equals(overviewTab)) {
                tabContent.add(overviewPanel);
                overviewPanel.refresh();
            } else if (event.getSelectedTab().equals(byClassTab)) {
                tabContent.add(byClassPanel);
                byClassPanel.refresh();
            } else if (event.getSelectedTab().equals(bySubjectTab)) {
                tabContent.add(bySubjectPanel);
                bySubjectPanel.refresh();
            } else if (event.getSelectedTab().equals(trendTab)) {
                tabContent.add(trendPanel);
                trendPanel.refresh();
            }
        });

        add(tabs, tabContent);

        // Initial stats
        updateStats();
    }

    private Tab buildTab(VaadinIcon icon, String label) {
        Icon iconComponent = icon.create();
        iconComponent.setSize("16px");
        iconComponent.addClassName("tab-icon");
        com.vaadin.flow.component.html.Span labelSpan = new com.vaadin.flow.component.html.Span(label);
        HorizontalLayout layout = new HorizontalLayout(iconComponent, labelSpan);
        layout.setAlignItems(Alignment.CENTER);
        layout.setSpacing(true);
        return new Tab(layout);
    }

    private void buildStatsRow() {
        statsContainer.setWidthFull();
        statsContainer.addClassName("performance-stats");
        statsRow.setWidthFull();
        statsRow.setSpacing(true);
        statsRow.setPadding(false);
        statsRow.setJustifyContentMode(JustifyContentMode.CENTER);
        statsRow.addClassName("stats-row");
        statsContainer.add(statsRow);
    }

    private void updateStats() {
        statsRow.removeAll();
        int totalStudents = service.getTotalStudents();
        double overallAvg = service.getOverallAverage();
        double overallPassRate = service.getOverallPassRate();
        int totalClasses = service.getTotalClasses();
        int totalSubjects = service.getTotalSubjects();
        double overallSat = service.getOverallSatisfaction();
        double overallAbs = service.getOverallAbsenteeism();

        statsRow.add(createStatCard(I18n.t("performance.stats.students"), String.valueOf(totalStudents), VaadinIcon.USERS, "primary"));
        statsRow.add(createStatCard(I18n.t("performance.stats.avg"), String.format("%.1f", overallAvg), VaadinIcon.CHART, "primary"));
        statsRow.add(createStatCard(I18n.t("performance.stats.passRate"), String.format("%.1f%%", overallPassRate), VaadinIcon.CHECK_CIRCLE, "success"));
        statsRow.add(createStatCard(I18n.t("performance.stats.classes"), String.valueOf(totalClasses), VaadinIcon.GROUP, "contrast"));
        statsRow.add(createStatCard(I18n.t("performance.stats.subjects"), String.valueOf(totalSubjects), VaadinIcon.BOOK, "contrast"));
        statsRow.add(createStatCard(I18n.t("performance.stats.satisfaction"), String.format("%.1f%%", overallSat), VaadinIcon.BOOKMARK, "success"));
        statsRow.add(createStatCard(I18n.t("performance.stats.absenteeism"), String.format("%.1f j", overallAbs), VaadinIcon.CALENDAR, "warning"));
    }

    private Component createStatCard(String label, String value, VaadinIcon icon, String theme) {
        Div card = new Div();
        card.addClassName("stat-card");
        if (theme != null) {
            card.addClassName("stat-card-" + theme);
        }

        Div iconWrap = new Div(icon.create());
        iconWrap.addClassName("stat-card__icon");

        Div valueDiv = new Div();
        valueDiv.setText(value);
        valueDiv.addClassName("stat-card__value");

        Div labelDiv = new Div();
        labelDiv.setText(label);
        labelDiv.addClassName("stat-card__label");

        VerticalLayout layout = new VerticalLayout(iconWrap, valueDiv, labelDiv);
        layout.addClassName("stat-card__content");
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setAlignItems(Alignment.START);
        card.add(layout);
        return card;
    }
}