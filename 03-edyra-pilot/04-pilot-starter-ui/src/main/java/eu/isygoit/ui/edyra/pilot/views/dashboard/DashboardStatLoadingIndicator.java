package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.html.Div;

final class DashboardStatLoadingIndicator extends Div {

    private <T extends Component & HasComponents> DashboardStatLoadingIndicator(T owner) {
        owner.getElement().getStyle().set("position", "relative");
        addClassName("edyra-dashboard-stat-loading-indicator");
        getElement().setAttribute("role", "progressbar");
        getElement().setAttribute("aria-label", "Loading statistics");
        setVisible(false);
        owner.add(this);
    }

    static <T extends Component & HasComponents> DashboardStatLoadingIndicator attachTo(T owner) {
        return new DashboardStatLoadingIndicator(owner);
    }

    void setLoading(boolean loading) {
        setVisible(loading);
        getElement().getParent().setAttribute("aria-busy", Boolean.toString(loading));
    }
}
