package eu.isygoit.ui.edyra.hub;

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
import eu.isygoit.ui.edyra.hub.layout.EdyraHubMainLayout;
import eu.isygoit.ui.edyra.hub.views.dashboard.EdyraHubStatisticsPanel;

import java.util.List;

@RouteAlias(value = "edyra-hub/home", layout = EdyraHubMainLayout.class)
@SpringComponent
@RouteScope
@Route(value = "edyra-hub", layout = EdyraHubMainLayout.class)

public class EdyraHubMainView extends ManagementVerticalView {
    @Override
    public String getPageTitle() {
        return I18n.t("edyra.hub.dashboard.title");
    }


    private final UI ui;
    private final EdyraHubStatisticsPanel statsPanel;

    public EdyraHubMainView() {
        this.ui = UI.getCurrent();

        ui.getPushConfiguration().setPushMode(com.vaadin.flow.shared.communication.PushMode.AUTOMATIC);

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("edyra-hub-dashboard");

        add(buildShortcutsBar());
        add(buildHeader());

        statsPanel = new EdyraHubStatisticsPanel(ui);
        add(statsPanel);
    }

    private H2 buildHeader() {
        H2 title = new H2(I18n.t("edyra.hub.dashboard.title"));
        title.addClassName(LumoUtility.FontSize.XXLARGE);
        title.addClassName("edyra-hub-dashboard-title");
        return title;
    }

    private DashboardShortcutsBar buildShortcutsBar() {
        return new DashboardShortcutsBar(
                I18n.t("edyra.hub.dashboard.quick.actions"),
                List.of(
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.PLUG,
                                I18n.t("edyra.hub.dashboard.quick.actions.connectors"),
                                () -> UI.getCurrent().navigate("edyra-hub/connectors")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.ARROW_CIRCLE_DOWN_O,
                                I18n.t("edyra.hub.dashboard.quick.actions.sync"),
                                () -> UI.getCurrent().navigate("edyra-hub/sync")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.CLOUD,
                                I18n.t("edyra.hub.dashboard.quick.actions.api"),
                                () -> UI.getCurrent().navigate("edyra-hub/api")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.LOCK,
                                I18n.t("edyra.hub.dashboard.quick.actions.security"),
                                () -> UI.getCurrent().navigate("edyra-hub/sso")
                        )
                )
        );
    }
}