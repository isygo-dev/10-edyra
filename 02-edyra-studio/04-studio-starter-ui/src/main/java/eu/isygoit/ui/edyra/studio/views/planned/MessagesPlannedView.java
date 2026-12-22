package eu.isygoit.ui.edyra.studio.views.planned;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;

/**
 * Placeholder for {@code edyra-studio/messages} until its stories are implemented.
 */
@Route(value = "edyra-studio/messages", layout = EdyraStudioMainLayout.class)
public class MessagesPlannedView extends StudioPlannedView {

    public MessagesPlannedView() {
        super("messages", VaadinIcon.ENVELOPE, Owner.PILOT, 2, "US-100", "US-102");
    }
}
