package eu.isygoit.ui.edyra.pilot.nav;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.INavRegistry;

import java.util.List;

public final class EdyraPilotNavRegistry implements INavRegistry {

    public static final List<NavTarget> ALL = List.of(
            // ─── Aperçu ──────────────────────────────────────────────
            new NavTarget("edyra.pilot.nav.dashboard", "edyra-pilot/dashboard", VaadinIcon.HOME, "edyra-pilot"),
            new NavTarget("edyra.pilot.nav.calendar", "edyra-pilot/calendar", VaadinIcon.CALENDAR, "edyra-pilot"),

            // ─── Gestion académique ──────────────────────────────────
            new NavTarget("edyra.pilot.nav.students", "edyra-pilot/students", VaadinIcon.USER, "edyra-pilot"),
            new NavTarget("edyra.pilot.nav.student-location-map", "edyra-pilot/students/location-map", VaadinIcon.MAP_MARKER, "edyra-pilot"),
            new NavTarget("edyra.pilot.nav.parents", "edyra-pilot/parents", VaadinIcon.USER, "edyra-pilot"),
            new NavTarget("edyra.pilot.nav.classes", "edyra-pilot/school-classes", VaadinIcon.BOOK, "edyra-pilot"),
            new NavTarget("edyra.pilot.nav.teachers", "edyra-pilot/teachers", VaadinIcon.USER_STAR, "edyra-pilot"),
            new NavTarget("edyra.pilot.nav.subjects", "edyra-pilot/subjects", VaadinIcon.ABACUS, "edyra-pilot"),
            new NavTarget("edyra.pilot.nav.timetables", "edyra-pilot/timetables", VaadinIcon.CLOCK, "edyra-pilot"),
            new NavTarget("edyra.pilot.nav.rooms", "edyra-pilot/rooms", VaadinIcon.BUILDING, "edyra-pilot"),
            new NavTarget("edyra.pilot.nav.enrollments", "edyra-pilot/enrollments", VaadinIcon.GROUP, "edyra-pilot"),

            // ─── Pilotage stratégique ────────────────────────────────
            new NavTarget("edyra.pilot.nav.administration", "edyra-pilot/administration", VaadinIcon.COG, "edyra-pilot"),
            new NavTarget("edyra.pilot.nav.resources", "edyra-pilot/resources", VaadinIcon.CUBE, "edyra-pilot"),
            new NavTarget("edyra.pilot.nav.budget", "edyra-pilot/budget", VaadinIcon.MONEY, "edyra-pilot"),
            new NavTarget("edyra.pilot.nav.staff", "edyra-pilot/staff", VaadinIcon.USERS, "edyra-pilot"),
            new NavTarget("edyra.pilot.nav.compliance", "edyra-pilot/compliance", VaadinIcon.SHIELD, "edyra-pilot"),

            // ─── Analyse et décision ─────────────────────────────────
            new NavTarget("edyra.pilot.nav.reports", "edyra-pilot/reports", VaadinIcon.FILE_TREE, "edyra-pilot"),
            new NavTarget("edyra.pilot.nav.performance", "edyra-pilot/performance", VaadinIcon.CHART_LINE, "edyra-pilot"),
            new NavTarget("edyra.pilot.nav.projects", "edyra-pilot/projects", VaadinIcon.ROCKET, "edyra-pilot"),
            new NavTarget("edyra.pilot.nav.kpi", "edyra-pilot/kpi", VaadinIcon.CALC, "edyra-pilot"),

            // ─── Communication institutionnelle ──────────────────────
            new NavTarget("edyra.pilot.nav.messages", "edyra-pilot/messages", VaadinIcon.MEGAPHONE, "edyra-pilot"),
            new NavTarget("edyra.pilot.nav.surveys", "edyra-pilot/surveys", VaadinIcon.CLIPBOARD_CHECK, "edyra-pilot"),

            // ─── Paramètres ───────────────────────────────────────────
            new NavTarget("edyra.pilot.nav.settings", "edyra-pilot/settings", VaadinIcon.SLIDERS, "edyra-pilot"),
            new NavTarget("edyra.pilot.nav.profile", "edyra-pilot/profile", VaadinIcon.USER, "edyra-pilot")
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