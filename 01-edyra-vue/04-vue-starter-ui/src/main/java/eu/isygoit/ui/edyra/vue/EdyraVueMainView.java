package eu.isygoit.ui.edyra.vue;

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
import eu.isygoit.ui.edyra.vue.layout.EdyraVueMainLayout;
import eu.isygoit.ui.edyra.vue.views.dashboard.EdyraVueStatisticsPanel;

import java.util.List;

// Dans EdyraVueMainView.java, remplacer les panels KMS par le panneau VUE

@RouteAlias(value = "edyra-vue/home", layout = EdyraVueMainLayout.class)
@SpringComponent
@RouteScope
@Route(value = "edyra-vue", layout = EdyraVueMainLayout.class)

public class EdyraVueMainView extends ManagementVerticalView {
    @Override
    public String getPageTitle() {
        return I18n.t("edyra.vue.dashboard.title");
    }


    private final UI ui;
    private final EdyraVueStatisticsPanel statsPanel;

    public EdyraVueMainView() {
        this.ui = UI.getCurrent();

        ui.getPushConfiguration().setPushMode(com.vaadin.flow.shared.communication.PushMode.AUTOMATIC);

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("edyra-vue-dashboard");

        // Barre d'actions rapides
        add(buildShortcutsBar());

        // En-tête
        add(buildHeader());

        // Panneau de statistiques
        statsPanel = new EdyraVueStatisticsPanel(ui);
        add(statsPanel);
    }

    private H2 buildHeader() {
        H2 title = new H2(I18n.t("edyra.vue.dashboard.title"));
        title.addClassName(LumoUtility.FontSize.XXLARGE);
        title.addClassName("edyra-vue-dashboard-title");
        return title;
    }

    private DashboardShortcutsBar buildShortcutsBar() {
        return new DashboardShortcutsBar(
                I18n.t("edyra.vue.dashboard.quick.actions"),
                List.of(
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.CHART,
                                I18n.t("edyra.vue.dashboard.quick.actions.grades"),
                                () -> UI.getCurrent().navigate("edyra-vue/grades")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.CALENDAR,
                                I18n.t("edyra.vue.dashboard.quick.actions.agenda"),
                                () -> UI.getCurrent().navigate("edyra-vue/calendar")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.CHECK,
                                I18n.t("edyra.vue.dashboard.quick.actions.justify.absence"),
                                () -> UI.getCurrent().navigate("edyra-vue/attendance")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.ENVELOPE,
                                I18n.t("edyra.vue.dashboard.quick.actions.message.teacher"),
                                () -> UI.getCurrent().navigate("edyra-vue/messages")
                        ),
                        new DashboardShortcutsBar.Shortcut(
                                VaadinIcon.COFFEE,
                                I18n.t("edyra.vue.dashboard.quick.actions.canteen"),
                                () -> UI.getCurrent().navigate("edyra-vue/canteen")
                        )
                )
        );
    }
}