package eu.isygoit.ui.edyra.studio;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.*;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.DashboardShortcutsBar;
import eu.isygoit.ui.common.component.PageHeader;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.dashboard.DailyBriefPanel;
import eu.isygoit.ui.edyra.studio.views.dashboard.EdyraStudioStatisticsPanel;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@RouteAlias(value = "edyra-studio/home", layout = EdyraStudioMainLayout.class)
@RouteAlias(value = "edyra-studio/dashboard", layout = EdyraStudioMainLayout.class)
@SpringComponent
@RouteScope
@Route(value = "edyra-studio", layout = EdyraStudioMainLayout.class)
public class EdyraStudioMainView extends ManagementVerticalView implements HasDynamicTitle {

    private final UI ui;
    private final EdyraStudioStatisticsPanel statsPanel;

    @Autowired
    public EdyraStudioMainView(DashboardStatsServiceApi dashboardStatsService,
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

        DailyBriefPanel dailyBriefPanel = new DailyBriefPanel(ui, dailyBriefService);
        add(dailyBriefPanel);
        statsPanel = new EdyraStudioStatisticsPanel(
                ui, dashboardStatsService, staffService, recipientGroupService);
        // Single floating refresh button per page (owned by the statistics panel): reloads the brief too.
        statsPanel.addRefreshAction(dailyBriefPanel::refresh);
        add(statsPanel);
    }

    private PageHeader buildHeader() {
        return new PageHeader("edyra.studio.dashboard.title", "edyra.studio.dashboard.subtitle");
    }

    private DashboardShortcutsBar buildShortcutsBar() {
        return new DashboardShortcutsBar(
                I18n.t("edyra.studio.dashboard.quick.actions"),
                List.of(
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.CHART_LINE,
                                I18n.t("edyra.studio.dashboard.quick.actions.performance"),
                                () -> UI.getCurrent().navigate("edyra-studio/performance")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.MONEY,
                                I18n.t("edyra.studio.dashboard.quick.actions.budget"),
                                () -> UI.getCurrent().navigate("edyra-studio/budget")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.USERS,
                                I18n.t("edyra.studio.dashboard.quick.actions.staff"),
                                () -> UI.getCurrent().navigate("edyra-studio/staff")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.BOOK,
                                I18n.t("edyra.studio.dashboard.quick.actions.classes"),
                                () -> UI.getCurrent().navigate("edyra-studio/school-classes")   // was edyra-studio/classes
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.MEGAPHONE,
                                I18n.t("edyra.studio.dashboard.quick.actions.messages"),
                                () -> UI.getCurrent().navigate("edyra-studio/messages")
                        )
                )
        );
    }

    @Override
    public String getPageTitle() {
        return I18n.t("edyra.studio.dashboard.title");
    }
}