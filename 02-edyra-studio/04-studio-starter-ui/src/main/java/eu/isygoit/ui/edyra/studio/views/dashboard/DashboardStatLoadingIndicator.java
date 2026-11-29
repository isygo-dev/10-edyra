package eu.isygoit.ui.edyra.studio.views.dashboard;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.html.Div;

final class DashboardStatLoadingIndicator extends Div {

    private int activeRequests;

    private <T extends Component & HasComponents> DashboardStatLoadingIndicator(T owner) {
        addClassName("edyra-dashboard-stat-loading-indicator");
        getElement().setAttribute("role", "progressbar");
        getElement().setAttribute("aria-label", "Loading statistics");
        setVisible(false);
        owner.add(this);
    }

    static <T extends Component & HasComponents> DashboardStatLoadingIndicator attachTo(T owner) {
        return new DashboardStatLoadingIndicator(owner);
    }

    void beginLoading() {
        activeRequests++;
        updateState();
    }

    void endLoading() {
        activeRequests = Math.max(0, activeRequests - 1);
        updateState();
    }

    private void updateState() {
        boolean loading = activeRequests > 0;
        setVisible(loading);
        getElement().getParent().setAttribute("aria-busy", Boolean.toString(loading));
    }
}
