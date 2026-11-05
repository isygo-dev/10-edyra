package eu.isygoit.ui.edyra.studio;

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
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.dashboard.EdyraStudioStatisticsPanel;

import java.util.List;

@RouteAlias(value = "edyra-studio/home", layout = EdyraStudioMainLayout.class)
@SpringComponent
@RouteScope
@Route(value = "edyra-studio", layout = EdyraStudioMainLayout.class)

public class EdyraStudioMainView extends ManagementVerticalView {
    @Override
    public String getPageTitle() {
        return I18n.t("edyra.studio.dashboard.title");
    }


    private final UI ui;
    private final EdyraStudioStatisticsPanel statsPanel;

    public EdyraStudioMainView() {
        this.ui = UI.getCurrent();

        ui.getPushConfiguration().setPushMode(com.vaadin.flow.shared.communication.PushMode.AUTOMATIC);

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("edyra-studio-dashboard");

        add(buildShortcutsBar());
        add(buildHeader());

        statsPanel = new EdyraStudioStatisticsPanel(ui);
        add(statsPanel);
    }

    private H2 buildHeader() {
        H2 title = new H2(I18n.t("edyra.studio.dashboard.title"));
        title.addClassName(LumoUtility.FontSize.XXLARGE);
        title.addClassName("edyra-studio-dashboard-title");
        return title;
    }

    private DashboardShortcutsBar buildShortcutsBar() {
        return new DashboardShortcutsBar(
                I18n.t("edyra.studio.dashboard.quick.actions"),
                List.of(
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.PENCIL,
                                I18n.t("edyra.studio.dashboard.quick.actions.lesson.plan"),
                                () -> UI.getCurrent().navigate("edyra-studio/lesson-plans")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.CHART,
                                I18n.t("edyra.studio.dashboard.quick.actions.gradebook"),
                                () -> UI.getCurrent().navigate("edyra-studio/gradebook")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.USERS,
                                I18n.t("edyra.studio.dashboard.quick.actions.students"),
                                () -> UI.getCurrent().navigate("edyra-studio/students")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.ENVELOPE,
                                I18n.t("edyra.studio.dashboard.quick.actions.messages"),
                                () -> UI.getCurrent().navigate("edyra-studio/messages")
                        )
                )
        );
    }

    // Méthodes utilitaires (copyToClipboard etc.) si nécessaires
}