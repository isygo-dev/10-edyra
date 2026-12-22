package eu.isygoit.ui.edyra.studio.views.planned;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;

/**
 * Placeholder for {@code edyra-studio/gradebook} until its stories are implemented.
 */
@Route(value = "edyra-studio/gradebook", layout = EdyraStudioMainLayout.class)
public class GradebookPlannedView extends StudioPlannedView {

    public GradebookPlannedView() {
        super("gradebook", VaadinIcon.TABLE, Owner.PILOT, 3, "US-064", "US-070", "US-071", "US-072", "US-073");
    }
}
