package eu.isygoit.ui.edyra.studio.views.planned;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;

/**
 * Placeholder for {@code edyra-studio/performance} until its stories are implemented.
 */
@Route(value = "edyra-studio/performance", layout = EdyraStudioMainLayout.class)
public class PerformancePlannedView extends StudioPlannedView {

    public PerformancePlannedView() {
        super("performance", VaadinIcon.CHART_LINE, Owner.PILOT, 4, "US-121");
    }
}
