package eu.isygoit.ui.edyra.studio.views.planned;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Route;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;

/**
 * Placeholder for {@code edyra-studio/exams} until its stories are implemented.
 */
@Route(value = "edyra-studio/exams", layout = EdyraStudioMainLayout.class)
public class ExamsPlannedView extends StudioPlannedView {

    public ExamsPlannedView() {
        super("exams", VaadinIcon.CLIPBOARD_TEXT, Owner.STUDIO, 3, "US-060", "US-061", "US-062", "US-063");
    }
}
