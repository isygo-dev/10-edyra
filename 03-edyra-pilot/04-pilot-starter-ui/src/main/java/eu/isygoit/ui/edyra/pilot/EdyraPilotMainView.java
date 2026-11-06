package eu.isygoit.ui.edyra.pilot;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.*;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.DashboardShortcutsBar;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.dashboard.DailyBriefPanel;
import eu.isygoit.ui.edyra.pilot.views.dashboard.EdyraPilotStatisticsPanel;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@RouteAlias(value = "edyra-pilot/home", layout = EdyraPilotMainLayout.class)
@RouteAlias(value = "edyra-pilot/dashboard", layout = EdyraPilotMainLayout.class)
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot", layout = EdyraPilotMainLayout.class)
public class EdyraPilotMainView extends ManagementVerticalView implements HasDynamicTitle {

    private final UI ui;
    private final EdyraPilotStatisticsPanel statsPanel;

    @Autowired
    public EdyraPilotMainView(DashboardStatsServiceApi dashboardStatsService,
                              StudentFacadeServiceApi studentService,
                              DailyBriefServiceApi dailyBriefService,
                              StaffFacadeServiceApi staffService,
                              RecipientGroupServiceApi recipientGroupService) {
        this.ui = UI.getCurrent();

        ui.getPushConfiguration().setPushMode(com.vaadin.flow.shared.communication.PushMode.AUTOMATIC);

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("management-view");

        add(buildHeader());
        add(buildShortcutsBar());

        add(new DailyBriefPanel(ui, dailyBriefService));
        statsPanel = new EdyraPilotStatisticsPanel(
                ui, dashboardStatsService, staffService, recipientGroupService);
        add(statsPanel);
    }

    private Div buildHeader() {
        H1 title = new H1(I18n.t("edyra.pilot.dashboard.title"));
        title.addClassName("edyra-dashboard-page-header__title");
        Span subtitle = new Span(I18n.t("edyra.pilot.dashboard.subtitle"));
        subtitle.addClassName("edyra-dashboard-page-header__subtitle");
        Div header = new Div(title, subtitle);
        header.addClassName("edyra-dashboard-page-header");
        return header;
    }

    private DashboardShortcutsBar buildShortcutsBar() {
        return new DashboardShortcutsBar(
                I18n.t("edyra.pilot.dashboard.quick.actions"),
                List.of(
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.CHART_LINE,
                                I18n.t("edyra.pilot.dashboard.quick.actions.performance"),
                                () -> UI.getCurrent().navigate("edyra-pilot/performance")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.MONEY,
                                I18n.t("edyra.pilot.dashboard.quick.actions.budget"),
                                () -> UI.getCurrent().navigate("edyra-pilot/budget")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.USERS,
                                I18n.t("edyra.pilot.dashboard.quick.actions.staff"),
                                () -> UI.getCurrent().navigate("edyra-pilot/staff")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.BOOK,
                                I18n.t("edyra.pilot.dashboard.quick.actions.classes"),
                                () -> UI.getCurrent().navigate("edyra-pilot/school-classes")   // was edyra-pilot/classes
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.MEGAPHONE,
                                I18n.t("edyra.pilot.dashboard.quick.actions.messages"),
                                () -> UI.getCurrent().navigate("edyra-pilot/messages")
                        )
                )
        );
    }

    @Override
    public String getPageTitle() {
        return I18n.t("edyra.pilot.dashboard.title");
    }
}