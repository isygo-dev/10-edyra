package eu.isygoit.ui.edyra.studio.views.planned;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;

/**
 * Placeholder for {@code edyra-studio/competencies} until its stories are implemented.
 */
@Route(value = "edyra-studio/competencies", layout = EdyraStudioMainLayout.class)
public class CompetenciesPlannedView extends StudioPlannedView {

    public CompetenciesPlannedView() {
        super("competencies", VaadinIcon.BULLSEYE, Owner.PILOT, 4, "US-080", "US-081", "US-082");
    }
}
