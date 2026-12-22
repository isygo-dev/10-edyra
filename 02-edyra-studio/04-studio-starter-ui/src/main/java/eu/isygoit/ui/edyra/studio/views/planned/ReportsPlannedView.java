package eu.isygoit.ui.edyra.studio.views.planned;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;

/**
 * Placeholder for {@code edyra-studio/reports} until its stories are implemented.
 */
@Route(value = "edyra-studio/reports", layout = EdyraStudioMainLayout.class)
public class ReportsPlannedView extends StudioPlannedView {

    public ReportsPlannedView() {
        super("reports", VaadinIcon.FILE_TEXT, Owner.PILOT, 4, "US-120");
    }
}
