package eu.isygoit.ui.edyra.studio.nav;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.INavRegistry;

import java.util.List;

public final class EdyraStudioNavRegistry implements INavRegistry {

    private static final String TRANSPORT = "edyra-studio/transport";
    private static final String CANTEEN = "edyra-studio/canteen";
    private static final String ADMISSIONS = "edyra-studio/admissions";

    public static final List<NavTarget> ALL = List.of(
            // ═══════════════════════════════════════════════════════════
            // APERÇU (sectionKey = null → bloc non-collapsible)
            // ═══════════════════════════════════════════════════════════
            new NavTarget("edyra.studio.nav.dashboard", "edyra-studio/dashboard", VaadinIcon.HOME, "edyra-studio"),
            new NavTarget("edyra.studio.nav.calendar", "edyra-studio/calendar", VaadinIcon.CALENDAR, "edyra-studio"),

            // ═══════════════════════════════════════════════════════════
            // ORGANISATION SCOLAIRE
            // ═══════════════════════════════════════════════════════════
            new NavTarget("edyra.studio.nav.students", "edyra-studio/students", VaadinIcon.USER, "edyra-studio",
                    StudioSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.studio.nav.parents", "edyra-studio/parents", VaadinIcon.USER_HEART, "edyra-studio",
                    StudioSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.studio.nav.classes", "edyra-studio/school-classes", VaadinIcon.BOOK, "edyra-studio",
                    StudioSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.studio.nav.teachers", "edyra-studio/teachers", VaadinIcon.USER_STAR, "edyra-studio",
                    StudioSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.studio.nav.subjects", "edyra-studio/subjects", VaadinIcon.ABACUS, "edyra-studio",
                    StudioSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.studio.nav.timetables", "edyra-studio/timetables", VaadinIcon.CLOCK, "edyra-studio",
                    StudioSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.studio.nav.rooms", "edyra-studio/rooms", VaadinIcon.BUILDING, "edyra-studio",
                    StudioSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.studio.nav.school-sites", "edyra-studio/school-sites",
                    VaadinIcon.MAP_MARKER, "edyra-studio", StudioSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.studio.nav.room-utilization", "edyra-studio/room-utilization",
                    VaadinIcon.CHART_LINE, "edyra-studio", StudioSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.studio.nav.enrollments", "edyra-studio/enrollments", VaadinIcon.GROUP, "edyra-studio",
                    StudioSection.ACADEMIC.labelKey, null),
            new NavTarget("edyra.studio.nav.enrollment-capacity", "edyra-studio/enrollment-capacity",
                    VaadinIcon.PIE_CHART, "edyra-studio", StudioSection.ACADEMIC.labelKey, null),

            // ═══════════════════════════════════════════════════════════
            // VIE SCOLAIRE — Transport (parent + 2 sous-items)
            // ═══════════════════════════════════════════════════════════
            new NavTarget("edyra.studio.nav.transport", TRANSPORT, VaadinIcon.BUS, "edyra-studio",
                    StudioSection.LIFE.labelKey, null),
            new NavTarget("edyra.studio.nav.transport-address-map", TRANSPORT + "/address-map",
                    VaadinIcon.MAP_MARKER, "edyra-studio", StudioSection.LIFE.labelKey, TRANSPORT),
            new NavTarget("edyra.studio.nav.transport-simulation", TRANSPORT + "/simulation",
                    VaadinIcon.PLAY, "edyra-studio", StudioSection.LIFE.labelKey, TRANSPORT),
            new NavTarget("edyra.studio.nav.transport-safety", TRANSPORT + "/safety",
                    VaadinIcon.SHIELD, "edyra-studio", StudioSection.LIFE.labelKey, TRANSPORT),

            // ─── Vie scolaire — Cantine (parent + 3 sous-items) ─────────
            new NavTarget("edyra.studio.nav.canteen", CANTEEN, VaadinIcon.CUTLERY, "edyra-studio",
                    StudioSection.LIFE.labelKey, null),
            new NavTarget("edyra.studio.nav.canteen-menus", CANTEEN + "/menus",
                    VaadinIcon.MENU, "edyra-studio", StudioSection.LIFE.labelKey, CANTEEN),
            new NavTarget("edyra.studio.nav.canteen-reservations", CANTEEN + "/reservations",
                    VaadinIcon.CALENDAR_CLOCK, "edyra-studio", StudioSection.LIFE.labelKey, CANTEEN),
            new NavTarget("edyra.studio.nav.canteen-billing", CANTEEN + "/billing",
                    VaadinIcon.MONEY, "edyra-studio", StudioSection.LIFE.labelKey, CANTEEN),

            // ─── Vie scolaire — autres (items plats) ────────────────────
            new NavTarget("edyra.studio.nav.attendance", "edyra-studio/attendance",
                    VaadinIcon.CLIPBOARD_CHECK, "edyra-studio", StudioSection.LIFE.labelKey, null),
            new NavTarget("edyra.studio.nav.wellbeing-follow-ups", "edyra-studio/wellbeing-follow-ups",
                    VaadinIcon.HEART, "edyra-studio", StudioSection.LIFE.labelKey, null),
            new NavTarget("edyra.studio.nav.discipline", "edyra-studio/discipline",
                    VaadinIcon.GAVEL, "edyra-studio", StudioSection.LIFE.labelKey, null),
            new NavTarget("edyra.studio.nav.health", "edyra-studio/health",
                    VaadinIcon.HEART, "edyra-studio", StudioSection.LIFE.labelKey, null),
            new NavTarget("edyra.studio.nav.trips", "edyra-studio/trips",
                    VaadinIcon.MAP_MARKER, "edyra-studio", StudioSection.LIFE.labelKey, null),
            new NavTarget("edyra.studio.nav.class-councils", "edyra-studio/class-councils",
                    VaadinIcon.USERS, "edyra-studio", StudioSection.LIFE.labelKey, null),

            // ═══════════════════════════════════════════════════════════
            // STUDIOAGE STRATÉGIQUE
            // ═══════════════════════════════════════════════════════════
            new NavTarget("edyra.studio.nav.administration", "edyra-studio/administration",
                    VaadinIcon.COG, "edyra-studio", StudioSection.STRATEGY.labelKey, null),
            new NavTarget("edyra.studio.nav.resources", "edyra-studio/resources",
                    VaadinIcon.CUBE, "edyra-studio", StudioSection.STRATEGY.labelKey, null),
            new NavTarget("edyra.studio.nav.budget", "edyra-studio/budget",
                    VaadinIcon.MONEY, "edyra-studio", StudioSection.STRATEGY.labelKey, null),
            new NavTarget("edyra.studio.nav.staff", "edyra-studio/staff",
                    VaadinIcon.USERS, "edyra-studio", StudioSection.STRATEGY.labelKey, null),
            new NavTarget("edyra.studio.nav.compliance", "edyra-studio/compliance",
                    VaadinIcon.SHIELD, "edyra-studio", StudioSection.STRATEGY.labelKey, null),

            // ═══════════════════════════════════════════════════════════
            // ANALYSE & DÉCISION
            // ═══════════════════════════════════════════════════════════
            new NavTarget("edyra.studio.nav.reports", "edyra-studio/reports",
                    VaadinIcon.FILE_TREE, "edyra-studio", StudioSection.ANALYSIS.labelKey, null),
            new NavTarget("edyra.studio.nav.admissions", ADMISSIONS,
                    VaadinIcon.USER_CHECK, "edyra-studio", StudioSection.ANALYSIS.labelKey, null),
            new NavTarget("edyra.studio.nav.admissions-groups", ADMISSIONS + "/groups",
                    VaadinIcon.GROUP, "edyra-studio", StudioSection.ANALYSIS.labelKey, ADMISSIONS),
            new NavTarget("edyra.studio.nav.performance", "edyra-studio/performance",
                    VaadinIcon.CHART_LINE, "edyra-studio", StudioSection.ANALYSIS.labelKey, null),
            new NavTarget("edyra.studio.nav.projects", "edyra-studio/projects",
                    VaadinIcon.ROCKET, "edyra-studio", StudioSection.ANALYSIS.labelKey, null),
            new NavTarget("edyra.studio.nav.kpi", "edyra-studio/kpi",
                    VaadinIcon.CALC, "edyra-studio", StudioSection.ANALYSIS.labelKey, null),

            // ═══════════════════════════════════════════════════════════
            // COMMUNICATION
            // ═══════════════════════════════════════════════════════════
            new NavTarget("edyra.studio.nav.recipient-groups", "edyra-studio/recipient-groups",
                    VaadinIcon.USERS, "edyra-studio", StudioSection.COMMUNICATION.labelKey, null),
            new NavTarget("edyra.studio.nav.messages", "edyra-studio/messages",
                    VaadinIcon.MEGAPHONE, "edyra-studio", StudioSection.COMMUNICATION.labelKey, null),
            new NavTarget("edyra.studio.nav.surveys", "edyra-studio/surveys",
                    VaadinIcon.CLIPBOARD_CHECK, "edyra-studio", StudioSection.COMMUNICATION.labelKey, null),

            // ═══════════════════════════════════════════════════════════
            // PARAMÈTRES
            // ═══════════════════════════════════════════════════════════
            new NavTarget("edyra.studio.nav.settings", "edyra-studio/settings",
                    VaadinIcon.SLIDERS, "edyra-studio", StudioSection.SETTINGS.labelKey, null),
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