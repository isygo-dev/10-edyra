package eu.isygoit.ui.edyra.pilot.nav;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.INavRegistry;

import java.util.List;
import java.util.Optional;

/**
 * Lifecycle sections of the PILOT drawer.
 * OVERVIEW is intentionally absent: it is rendered as a flat {@link com.vaadin.flow.component.sidenav.SideNav},
 * not a collapsible section.
 */
public enum PilotSection {

    ACADEMIC("edyra.pilot.section.academic", VaadinIcon.ACADEMY_CAP),
    LIFE("edyra.pilot.section.life", VaadinIcon.HEART),
    STRATEGY("edyra.pilot.section.strategy", VaadinIcon.BULLSEYE),
    ANALYSIS("edyra.pilot.section.analysis", VaadinIcon.CHART),
    COMMUNICATION("edyra.pilot.section.communication", VaadinIcon.COMMENTS),
    SETTINGS("edyra.pilot.section.settings", VaadinIcon.COG);

    public final String labelKey;
    public final VaadinIcon icon;

    PilotSection(String labelKey, VaadinIcon icon) {
        this.labelKey = labelKey;
        this.icon = icon;
    }

    public static Optional<PilotSection> fromKey(String sectionKey) {
        if (sectionKey == null) {
            return Optional.empty();
        }
        for (PilotSection s : values()) {
            if (s.labelKey.equals(sectionKey)) {
                return Optional.of(s);
            }
        }
        return Optional.empty();
    }

    /**
     * First top-level route of this section, used as the breadcrumb target when clicking the section label.
     */
    public Optional<String> firstRoute(List<INavRegistry.NavTarget> registry) {
        return registry.stream()
                .filter(t -> this.labelKey.equals(t.sectionKey()))
                .filter(t -> t.parentRoute() == null)
                .map(INavRegistry.NavTarget::route)
                .findFirst();
    }
}