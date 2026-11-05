package eu.isygoit.ui.edyra.radar;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.DashboardShortcutsBar;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.radar.layout.EdyraRadarMainLayout;
import eu.isygoit.ui.edyra.radar.views.dashboard.EdyraRadarStatisticsPanel;

import java.util.List;

@RouteAlias(value = "edyra-radar/home", layout = EdyraRadarMainLayout.class)
@SpringComponent
@RouteScope
@Route(value = "edyra-radar", layout = EdyraRadarMainLayout.class)

public class EdyraRadarMainView extends ManagementVerticalView {
    @Override
    public String getPageTitle() {
        return I18n.t("edyra.radar.dashboard.title");
    }


    private final UI ui;
    private final EdyraRadarStatisticsPanel statsPanel;

    public EdyraRadarMainView() {
        this.ui = UI.getCurrent();

        ui.getPushConfiguration().setPushMode(com.vaadin.flow.shared.communication.PushMode.AUTOMATIC);

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("edyra-radar-dashboard");

        add(buildShortcutsBar());
        add(buildHeader());

        statsPanel = new EdyraRadarStatisticsPanel(ui);
        add(statsPanel);
    }

    private H2 buildHeader() {
        H2 title = new H2(I18n.t("edyra.radar.dashboard.title"));
        title.addClassName(LumoUtility.FontSize.XXLARGE);
        title.addClassName("edyra-radar-dashboard-title");
        return title;
    }

    private DashboardShortcutsBar buildShortcutsBar() {
        return new DashboardShortcutsBar(
                I18n.t("edyra.radar.dashboard.quick.actions"),
                List.of(
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.BELL,
                                I18n.t("edyra.radar.dashboard.quick.actions.alerts"),
                                () -> UI.getCurrent().navigate("edyra-radar/alerts")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.CHART_LINE,
                                I18n.t("edyra.radar.dashboard.quick.actions.trends"),
                                () -> UI.getCurrent().navigate("edyra-radar/trends")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.LIGHTBULB,
                                I18n.t("edyra.radar.dashboard.quick.actions.recommendations"),
                                () -> UI.getCurrent().navigate("edyra-radar/recommendations")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.ROCKET,
                                I18n.t("edyra.radar.dashboard.quick.actions.action.plans"),
                                () -> UI.getCurrent().navigate("edyra-radar/action-plans")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.CALC,
                                I18n.t("edyra.radar.dashboard.quick.actions.kpi"),
                                () -> UI.getCurrent().navigate("edyra-radar/kpi")
                        )
                )
        );
    }
}