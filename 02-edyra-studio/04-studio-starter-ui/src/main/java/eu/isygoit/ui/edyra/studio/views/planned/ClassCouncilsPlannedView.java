package eu.isygoit.ui.edyra.studio.views.planned;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;

/**
 * Placeholder for {@code edyra-studio/class-councils} until its stories are implemented.
 */
@Route(value = "edyra-studio/class-councils", layout = EdyraStudioMainLayout.class)
public class ClassCouncilsPlannedView extends StudioPlannedView {

    public ClassCouncilsPlannedView() {
        super("class-councils", VaadinIcon.GROUP, Owner.PILOT, 4, "US-112", "US-113");
    }
}
