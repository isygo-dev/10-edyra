package eu.isygoit.ui.edyra.studio.nav;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.INavRegistry;

import java.util.List;
import java.util.Optional;

/**
 * Task-oriented sections of the STUDIO drawer, in the order a teacher works:
 * prepare and teach, assess, follow students, report, configure.
 * OVERVIEW is intentionally absent: it is rendered as a flat {@link com.vaadin.flow.component.sidenav.SideNav},
 * not a collapsible section.
 */
public enum StudioSection {

    TEACHING("edyra.studio.section.teaching", VaadinIcon.ACADEMY_CAP),
    ASSESSMENT("edyra.studio.section.assessment", VaadinIcon.CLIPBOARD_CHECK),
    STUDENTS("edyra.studio.section.students", VaadinIcon.USERS),
    REPORTS("edyra.studio.section.reports", VaadinIcon.CHART),
    SETTINGS("edyra.studio.section.settings", VaadinIcon.COG);

    public final String labelKey;
    public final VaadinIcon icon;

    StudioSection(String labelKey, VaadinIcon icon) {
        this.labelKey = labelKey;
        this.icon = icon;
    }

    public static Optional<StudioSection> fromKey(String sectionKey) {
        if (sectionKey == null) {
            return Optional.empty();
        }
        for (StudioSection s : values()) {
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
