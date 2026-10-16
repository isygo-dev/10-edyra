package eu.isygoit.ui.edyra.pilot.views.common;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.icon.VaadinIcon;

/**
 * Icons shared by the pilot cards so the same action always looks the same.
 */
public final class PilotCardIcons {

    private PilotCardIcons() {
    }

    /**
     * Gives a "view details" button the eye icon (the core {@code createDetailsButton} uses an info circle).
     */
    public static Button eye(Button detailsButton) {
        detailsButton.setIcon(VaadinIcon.EYE.create());
        return detailsButton;
    }
}
