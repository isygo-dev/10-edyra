package eu.isygoit.ui.edyra.studio.views.planned;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;

/**
 * Placeholder for {@code edyra-studio/settings} until its stories are implemented.
 */
@Route(value = "edyra-studio/settings", layout = EdyraStudioMainLayout.class)
public class SettingsPlannedView extends StudioPlannedView {

    public SettingsPlannedView() {
        super("settings", VaadinIcon.COG, Owner.STUDIO, 2, "US-130");
    }
}
