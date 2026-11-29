package eu.isygoit.ui.edyra.studio.views.common;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.icon.VaadinIcon;

/**
 * Icons shared by the studio cards so the same action always looks the same.
 */
public final class StudioCardIcons {

    private StudioCardIcons() {
    }

    /**
     * Gives a "view details" button the eye icon (the core {@code createDetailsButton} uses an info circle).
     */
    public static Button eye(Button detailsButton) {
        detailsButton.setIcon(VaadinIcon.EYE.create());
        return detailsButton;
    }
}
