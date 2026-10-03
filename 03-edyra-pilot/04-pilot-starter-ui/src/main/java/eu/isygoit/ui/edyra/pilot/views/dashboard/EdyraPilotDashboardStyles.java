package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.Component;

final class EdyraPilotDashboardStyles {

    private EdyraPilotDashboardStyles() {
    }

    static void applySurface(Component component) {
        component.addClassName("edyra-dashboard-surface");
        component.getElement().getStyle()
                .set("background-color", "#FFFFFF")
                .set("border", "1px solid rgba(9, 30, 66, 0.14)")
                .set("border-radius", "6px")
                .set("box-shadow", "0 1px 2px rgba(9, 30, 66, 0.12)");
    }
}
