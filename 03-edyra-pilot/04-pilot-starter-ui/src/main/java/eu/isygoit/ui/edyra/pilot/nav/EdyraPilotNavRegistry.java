package eu.isygoit.ui.edyra.pilot.nav;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.INavRegistry;

import java.util.List;

public final class EdyraPilotNavRegistry implements INavRegistry {

    private static final String TRANSPORT = "edyra-pilot/transport";
    private static final String CANTEEN = "edyra-pilot/canteen";
    private static final String ADMISSIONS = "edyra-pilot/admissions";

    public static final List<NavTarget> ALL = List.of(
            // ═══════════════════════════════════════════════════════════
            // APERÇU (sectionKey = null → bloc non-collapsible)
            // ═══════════════════════════════════════════════════════════
            new NavTarget("edyra.pilot.nav.dashboard", "edyra-pilot/dashboard", VaadinIcon.HOME, "edyra-pilot"),
            new NavTarget("edyra.pilot.nav.calendar", "edyra-pilot/calendar", VaadinIcon.CALENDAR, "edyra-pilot"),

            // ═══════════════════════════════════════════════════════════
            // ORGANISATION SCOLAIRE
            // ═══════════════════════════════════════════════════════════
            new NavTarget("edyra.pilot.nav.students", "edyra-pilot/students", VaadinIcon.USER, "edyra-pilot",
                    PilotSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.pilot.nav.parents", "edyra-pilot/parents", VaadinIcon.USER_HEART, "edyra-pilot",
                    PilotSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.pilot.nav.classes", "edyra-pilot/school-classes", VaadinIcon.BOOK, "edyra-pilot",
                    PilotSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.pilot.nav.teachers", "edyra-pilot/teachers", VaadinIcon.USER_STAR, "edyra-pilot",
                    PilotSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.pilot.nav.subjects", "edyra-pilot/subjects", VaadinIcon.ABACUS, "edyra-pilot",
                    PilotSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.pilot.nav.timetables", "edyra-pilot/timetables", VaadinIcon.CLOCK, "edyra-pilot",
                    PilotSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.pilot.nav.rooms", "edyra-pilot/rooms", VaadinIcon.BUILDING, "edyra-pilot",
                    PilotSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.pilot.nav.school-sites", "edyra-pilot/school-sites",
                    VaadinIcon.MAP_MARKER, "edyra-pilot", PilotSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.pilot.nav.room-utilization", "edyra-pilot/room-utilization",
                    VaadinIcon.CHART_LINE, "edyra-pilot", PilotSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.pilot.nav.enrollments", "edyra-pilot/enrollments", VaadinIcon.GROUP, "edyra-pilot",
                    PilotSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.pilot.nav.enrollment-capacity", "edyra-pilot/enrollment-capacity",
                    VaadinIcon.PIE_CHART, "edyra-pilot", PilotSection.ACADEMIC.labelKey, null),

            // ═══════════════════════════════════════════════════════════
            // VIE SCOLAIRE — Transport (parent + 2 sous-items)
            // ═══════════════════════════════════════════════════════════
            new NavTarget("edyra.pilot.nav.transport", TRANSPORT, VaadinIcon.BUS, "edyra-pilot",
                    PilotSection.LIFE.labelKey, null),
            new NavTarget("edyra.pilot.nav.transport-address-map", TRANSPORT + "/address-map",
                    VaadinIcon.MAP_MARKER, "edyra-pilot", PilotSection.LIFE.labelKey, TRANSPORT),
            new NavTarget("edyra.pilot.nav.transport-simulation", TRANSPORT + "/simulation",
                    VaadinIcon.PLAY, "edyra-pilot", PilotSection.LIFE.labelKey, TRANSPORT),
            new NavTarget("edyra.pilot.nav.transport-safety", TRANSPORT + "/safety",
                    VaadinIcon.SHIELD, "edyra-pilot", PilotSection.LIFE.labelKey, TRANSPORT),

            // ─── Vie scolaire — Cantine (parent + 3 sous-items) ─────────
            new NavTarget("edyra.pilot.nav.canteen", CANTEEN, VaadinIcon.CUTLERY, "edyra-pilot",
                    PilotSection.LIFE.labelKey, null),
            new NavTarget("edyra.pilot.nav.canteen-menus", CANTEEN + "/menus",
                    VaadinIcon.MENU, "edyra-pilot", PilotSection.LIFE.labelKey, CANTEEN),
            new NavTarget("edyra.pilot.nav.canteen-reservations", CANTEEN + "/reservations",
                    VaadinIcon.CALENDAR_CLOCK, "edyra-pilot", PilotSection.LIFE.labelKey, CANTEEN),
            new NavTarget("edyra.pilot.nav.canteen-billing", CANTEEN + "/billing",
                    VaadinIcon.MONEY, "edyra-pilot", PilotSection.LIFE.labelKey, CANTEEN),

            // ─── Vie scolaire — autres (items plats) ────────────────────
            new NavTarget("edyra.pilot.nav.attendance", "edyra-pilot/attendance",
                    VaadinIcon.CLIPBOARD_CHECK, "edyra-pilot", PilotSection.LIFE.labelKey, null),
            new NavTarget("edyra.pilot.nav.attendance-corrections", "edyra-pilot/attendance-corrections",
                    VaadinIcon.CLIPBOARD_CHECK, "edyra-pilot", PilotSection.LIFE.labelKey, null),
            new NavTarget("edyra.pilot.nav.my-absences", "edyra-pilot/my-absences",
                    VaadinIcon.CALENDAR_CLOCK, "edyra-pilot", PilotSection.LIFE.labelKey, null),
            new NavTarget("edyra.pilot.nav.teacher-absence-requests", "edyra-pilot/teacher-absence-requests",
                    VaadinIcon.CLIPBOARD_CHECK, "edyra-pilot", PilotSection.LIFE.labelKey, null),
            new NavTarget("edyra.pilot.nav.wellbeing-follow-ups", "edyra-pilot/wellbeing-follow-ups",
                    VaadinIcon.HEART, "edyra-pilot", PilotSection.LIFE.labelKey, null),
            new NavTarget("edyra.pilot.nav.discipline", "edyra-pilot/discipline",
                    VaadinIcon.GAVEL, "edyra-pilot", PilotSection.LIFE.labelKey, null),
            new NavTarget("edyra.pilot.nav.health", "edyra-pilot/health",
                    VaadinIcon.HEART, "edyra-pilot", PilotSection.LIFE.labelKey, null),
            new NavTarget("edyra.pilot.nav.trips", "edyra-pilot/trips",
                    VaadinIcon.MAP_MARKER, "edyra-pilot", PilotSection.LIFE.labelKey, null),
            new NavTarget("edyra.pilot.nav.class-councils", "edyra-pilot/class-councils",
                    VaadinIcon.USERS, "edyra-pilot", PilotSection.LIFE.labelKey, null),

            // ═══════════════════════════════════════════════════════════
            // PILOTAGE STRATÉGIQUE
            // ═══════════════════════════════════════════════════════════
            new NavTarget("edyra.pilot.nav.administration", "edyra-pilot/administration",
                    VaadinIcon.COG, "edyra-pilot", PilotSection.STRATEGY.labelKey, null),
            new NavTarget("edyra.pilot.nav.resources", "edyra-pilot/resources",
                    VaadinIcon.CUBE, "edyra-pilot", PilotSection.STRATEGY.labelKey, null),
            new NavTarget("edyra.pilot.nav.budget", "edyra-pilot/budget",
                    VaadinIcon.MONEY, "edyra-pilot", PilotSection.STRATEGY.labelKey, null),
            new NavTarget("edyra.pilot.nav.staff", "edyra-pilot/staff",
                    VaadinIcon.USERS, "edyra-pilot", PilotSection.STRATEGY.labelKey, null),
            new NavTarget("edyra.pilot.nav.compliance", "edyra-pilot/compliance",
                    VaadinIcon.SHIELD, "edyra-pilot", PilotSection.STRATEGY.labelKey, null),

            // ═══════════════════════════════════════════════════════════
            // ANALYSE & DÉCISION
            // ═══════════════════════════════════════════════════════════
            new NavTarget("edyra.pilot.nav.reports", "edyra-pilot/reports",
                    VaadinIcon.FILE_TREE, "edyra-pilot", PilotSection.ANALYSIS.labelKey, null),
            new NavTarget("edyra.pilot.nav.admissions", ADMISSIONS,
                    VaadinIcon.USER_CHECK, "edyra-pilot", PilotSection.ANALYSIS.labelKey, null),
            new NavTarget("edyra.pilot.nav.admissions-groups", ADMISSIONS + "/groups",
                    VaadinIcon.GROUP, "edyra-pilot", PilotSection.ANALYSIS.labelKey, ADMISSIONS),
            new NavTarget("edyra.pilot.nav.performance", "edyra-pilot/performance",
                    VaadinIcon.CHART_LINE, "edyra-pilot", PilotSection.ANALYSIS.labelKey, null),
            new NavTarget("edyra.pilot.nav.projects", "edyra-pilot/projects",
                    VaadinIcon.ROCKET, "edyra-pilot", PilotSection.ANALYSIS.labelKey, null),
            new NavTarget("edyra.pilot.nav.kpi", "edyra-pilot/kpi",
                    VaadinIcon.CALC, "edyra-pilot", PilotSection.ANALYSIS.labelKey, null),

            // ═══════════════════════════════════════════════════════════
            // COMMUNICATION
            // ═══════════════════════════════════════════════════════════
            new NavTarget("edyra.pilot.nav.recipient-groups", "edyra-pilot/recipient-groups",
                    VaadinIcon.USERS, "edyra-pilot", PilotSection.COMMUNICATION.labelKey, null),
            new NavTarget("edyra.pilot.nav.messages", "edyra-pilot/messages",
                    VaadinIcon.MEGAPHONE, "edyra-pilot", PilotSection.COMMUNICATION.labelKey, null),
            new NavTarget("edyra.pilot.nav.surveys", "edyra-pilot/surveys",
                    VaadinIcon.CLIPBOARD_CHECK, "edyra-pilot", PilotSection.COMMUNICATION.labelKey, null),

            // ═══════════════════════════════════════════════════════════
            // PARAMÈTRES
            // ═══════════════════════════════════════════════════════════
            new NavTarget("edyra.pilot.nav.settings", "edyra-pilot/settings",
                    VaadinIcon.SLIDERS, "edyra-pilot", PilotSection.SETTINGS.labelKey, null),
            new NavTarget("edyra.pilot.nav.profile", "edyra-pilot/profile",
                    VaadinIcon.USER, "edyra-pilot", PilotSection.SETTINGS.labelKey, null)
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