package eu.isygoit.ui.edyra.studio.nav;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.INavRegistry;

import java.util.List;

public final class EdyraStudioNavRegistry implements INavRegistry {

    public static final List<NavTarget> ALL = List.of(
            // Overview (sectionKey = null -> non-collapsible block)
            new NavTarget("edyra.studio.nav.dashboard", "edyra-studio/dashboard", VaadinIcon.HOME, "edyra-studio"),

            // Teacher agenda (published timetable, read-only)
            new NavTarget("edyra.studio.nav.timetables", "edyra-studio/timetable",
                    VaadinIcon.CALENDAR, "edyra-studio", StudioSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.studio.nav.classes", "edyra-studio/classes",
                    VaadinIcon.USERS, "edyra-studio", StudioSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.studio.nav.calendar", "edyra-studio/calendar",
                    VaadinIcon.CALENDAR_CLOCK, "edyra-studio", StudioSection.ACADEMIC.labelKey, null),

            // Example entry kept as the reference for a CRUD page (Staff). Teacher entries are added per slice.
            new NavTarget("edyra.studio.nav.staff", "edyra-studio/staff",
                    VaadinIcon.USERS, "edyra-studio", StudioSection.STRATEGY.labelKey, null),

            // Settings
            new NavTarget("edyra.studio.nav.profile", "edyra-studio/profile",
                    VaadinIcon.USER, "edyra-studio", StudioSection.SETTINGS.labelKey, null)
    );

    @Override
    public String moduleLabelKey(String moduleKey) {
        return "common.nav.module." + moduleKey;
    }

    @Override
    public List<NavTarget> getAll() {
        return ALL;
    }
}