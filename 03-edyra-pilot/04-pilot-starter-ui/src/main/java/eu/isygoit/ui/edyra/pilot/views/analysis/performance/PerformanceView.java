package eu.isygoit.ui.edyra.pilot.views.analysis.performance;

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
import eu.isygoit.edyra.mock.PerformanceMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.analysis.performance.panels.ByClassPanel;
import eu.isygoit.ui.edyra.pilot.views.analysis.performance.panels.BySubjectPanel;
import eu.isygoit.ui.edyra.pilot.views.analysis.performance.panels.OverviewPanel;
import eu.isygoit.ui.edyra.pilot.views.analysis.performance.panels.TrendPanel;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/performance", layout = EdyraPilotMainLayout.class)
@PageTitle("Performance")
@PermitAll
public class PerformanceView extends ManagementVerticalView {

    private final PerformanceMockService service;

    private final Tabs tabs;
    private final VerticalLayout tabContent = new VerticalLayout();

    private final OverviewPanel overviewPanel;
    private final ByClassPanel byClassPanel;
    private final BySubjectPanel bySubjectPanel;
    private final TrendPanel trendPanel;

    private Tab overviewTab;
    private Tab byClassTab;
    private Tab bySubjectTab;
    private Tab trendTab;

    @Autowired
    public PerformanceView(PerformanceMockService service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("performance-view");

        // Header
        Div headerBlock = new Div();
        headerBlock.addClassName("administration-header");
        H2 header = new H2(I18n.t("performance.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("performance.view.subtitle"));
        subtitle.addClassName("administration-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // Panels (no global stats row – each panel handles its own stats update)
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
                byClassPanel.resetPaginationAndLoad();
            } else if (event.getSelectedTab().equals(bySubjectTab)) {
                tabContent.add(bySubjectPanel);
                bySubjectPanel.resetPaginationAndLoad();
            } else if (event.getSelectedTab().equals(trendTab)) {
                tabContent.add(trendPanel);
                trendPanel.refresh();
            }
        });

        add(tabs, tabContent);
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

    // Dummy stats update (could be used for a global stats row if desired)
    private void updateStats() {
        // Nothing needed here; each panel updates its own stats.
    }
}