package eu.isygoit.ui.edyra.spark;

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
import eu.isygoit.ui.edyra.spark.layout.EdyraSparkMainLayout;
import eu.isygoit.ui.edyra.spark.views.dashboard.EdyraSparkStatisticsPanel;

import java.util.List;

@RouteAlias(value = "edyra-spark/home", layout = EdyraSparkMainLayout.class)
@SpringComponent
@RouteScope
@Route(value = "edyra-spark", layout = EdyraSparkMainLayout.class)

public class EdyraSparkMainView extends ManagementVerticalView {
    @Override
    public String getPageTitle() {
        return I18n.t("edyra.spark.dashboard.title");
    }


    private final UI ui;
    private final EdyraSparkStatisticsPanel statsPanel;

    public EdyraSparkMainView() {
        this.ui = UI.getCurrent();

        ui.getPushConfiguration().setPushMode(com.vaadin.flow.shared.communication.PushMode.AUTOMATIC);

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("edyra-spark-dashboard");

        add(buildShortcutsBar());
        add(buildHeader());

        statsPanel = new EdyraSparkStatisticsPanel(ui);
        add(statsPanel);
    }

    private H2 buildHeader() {
        H2 title = new H2(I18n.t("edyra.spark.dashboard.title"));
        title.addClassName(LumoUtility.FontSize.XXLARGE);
        title.addClassName("edyra-spark-dashboard-title");
        return title;
    }

    private DashboardShortcutsBar buildShortcutsBar() {
        return new DashboardShortcutsBar(
                I18n.t("edyra.spark.dashboard.quick.actions"),
                List.of(
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.MOBILE,
                                I18n.t("edyra.spark.dashboard.quick.actions.mobile.overview"),
                                () -> UI.getCurrent().navigate("edyra-spark/mobile")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.BELL,
                                I18n.t("edyra.spark.dashboard.quick.actions.notifications"),
                                () -> UI.getCurrent().navigate("edyra-spark/push-notifications")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.CLOUD,
                                I18n.t("edyra.spark.dashboard.quick.actions.offline"),
                                () -> UI.getCurrent().navigate("edyra-spark/offline")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.LOCK,
                                I18n.t("edyra.spark.dashboard.quick.actions.security"),
                                () -> UI.getCurrent().navigate("edyra-spark/security")
                        )
                )
        );
    }
}