package eu.isygoit.ui.edyra.studio.nav;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.INavRegistry;

import java.util.List;

public final class EdyraStudioNavRegistry implements INavRegistry {

    public static final List<NavTarget> ALL = List.of(
            // ─── Aperçu ──────────────────────────────────────────────
            new NavTarget("edyra.studio.nav.dashboard", "edyra-studio/dashboard", VaadinIcon.HOME, "edyra-studio"),
            new NavTarget("edyra.studio.nav.calendar", "edyra-studio/calendar", VaadinIcon.CALENDAR, "edyra-studio"),

            // ─── Gestion pédagogique ─────────────────────────────────
            new NavTarget("edyra.studio.nav.classes", "edyra-studio/classes", VaadinIcon.BOOK, "edyra-studio"),
            new NavTarget("edyra.studio.nav.subjects", "edyra-studio/subjects", VaadinIcon.ABACUS, "edyra-studio"),
            new NavTarget("edyra.studio.nav.lesson.plans", "edyra-studio/lesson-plans", VaadinIcon.PENCIL, "edyra-studio"),
            new NavTarget("edyra.studio.nav.assignments", "edyra-studio/assignments", VaadinIcon.TASKS, "edyra-studio"),
            new NavTarget("edyra.studio.nav.exams", "edyra-studio/exams", VaadinIcon.DIPLOMA, "edyra-studio"),
            new NavTarget("edyra.studio.nav.gradebook", "edyra-studio/gradebook", VaadinIcon.CHART, "edyra-studio"),
            new NavTarget("edyra.studio.nav.competencies", "edyra-studio/competencies", VaadinIcon.ARROWS_CROSS, "edyra-studio"),

            // ─── Gestion des élèves ──────────────────────────────────
            new NavTarget("edyra.studio.nav.students", "edyra-studio/students", VaadinIcon.USER, "edyra-studio"),
            new NavTarget("edyra.studio.nav.attendance", "edyra-studio/attendance", VaadinIcon.CHECK, "edyra-studio"),
            new NavTarget("edyra.studio.nav.messages", "edyra-studio/messages", VaadinIcon.ENVELOPE, "edyra-studio"),

            // ─── Rapports & Analyse ──────────────────────────────────
            new NavTarget("edyra.studio.nav.reports", "edyra-studio/reports", VaadinIcon.FILE_TREE, "edyra-studio"),
            new NavTarget("edyra.studio.nav.performance", "edyra-studio/performance", VaadinIcon.CHART_LINE, "edyra-studio"),

            // ─── Paramètres ───────────────────────────────────────────
            new NavTarget("edyra.studio.nav.settings", "edyra-studio/settings", VaadinIcon.COG, "edyra-studio"),
            new NavTarget("edyra.studio.nav.profile", "edyra-studio/profile", VaadinIcon.USER, "edyra-studio")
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