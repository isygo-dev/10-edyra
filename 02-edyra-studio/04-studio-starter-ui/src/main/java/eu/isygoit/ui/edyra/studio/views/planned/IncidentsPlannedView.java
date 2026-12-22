package eu.isygoit.ui.edyra.studio.views.planned;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;

/**
 * Placeholder for {@code edyra-studio/incidents} until its stories are implemented.
 */
@Route(value = "edyra-studio/incidents", layout = EdyraStudioMainLayout.class)
public class IncidentsPlannedView extends StudioPlannedView {

    public IncidentsPlannedView() {
        super("incidents", VaadinIcon.WARNING, Owner.PILOT, 2, "US-090", "US-091");
    }
}
