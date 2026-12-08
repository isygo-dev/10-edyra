package eu.isygoit.ui.edyra.studio.nav;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.INavRegistry;

import java.util.List;

/**
 * Single source of truth for the STUDIO menu (drawer, breadcrumbs, section expansion).
 * Structure follows the teacher's day: Overview, Teaching, Assessment, Students, Reports, Settings.
 * Every route is backed by a view: implemented ones, or a {@code StudioPlannedView} placeholder until
 * its story is built.
 */
public final class EdyraStudioNavRegistry implements INavRegistry {

    private static final String M = "edyra-studio";

    public static final List<NavTarget> ALL = List.of(
            // ── Overview (sectionKey = null -> flat, always visible) ─────────────
            new NavTarget("edyra.studio.nav.dashboard", "edyra-studio/dashboard", VaadinIcon.HOME, M),
            new NavTarget("edyra.studio.nav.timetables", "edyra-studio/timetable", VaadinIcon.CLOCK, M),
            new NavTarget("edyra.studio.nav.calendar", "edyra-studio/calendar", VaadinIcon.CALENDAR, M),

            // ── Teaching: prepare, teach, assign ─────────────────────────────────
            new NavTarget("edyra.studio.nav.classes", "edyra-studio/classes", VaadinIcon.USERS, M,
                    StudioSection.TEACHING.labelKey, null),
            new NavTarget("edyra.studio.nav.subjects", "edyra-studio/subjects", VaadinIcon.ABACUS, M,
                    StudioSection.TEACHING.labelKey, null),
            new NavTarget("edyra.studio.nav.lesson-plans", "edyra-studio/lesson-plans", VaadinIcon.EDIT, M,
                    StudioSection.TEACHING.labelKey, null),
            new NavTarget("edyra.studio.nav.lesson-diary", "edyra-studio/lesson-diary", VaadinIcon.BOOK, M,
                    StudioSection.TEACHING.labelKey, null),
            new NavTarget("edyra.studio.nav.assignments", "edyra-studio/assignments", VaadinIcon.TASKS, M,
                    StudioSection.TEACHING.labelKey, null),

            // ── Assessment: exams, marks, competencies ───────────────────────────
            new NavTarget("edyra.studio.nav.exams", "edyra-studio/exams", VaadinIcon.CLIPBOARD_TEXT, M,
                    StudioSection.ASSESSMENT.labelKey, null),
            new NavTarget("edyra.studio.nav.gradebook", "edyra-studio/gradebook", VaadinIcon.TABLE, M,
                    StudioSection.ASSESSMENT.labelKey, null),
            new NavTarget("edyra.studio.nav.competencies", "edyra-studio/competencies", VaadinIcon.BULLSEYE, M,
                    StudioSection.ASSESSMENT.labelKey, null),

            // ── Students: follow and communicate ─────────────────────────────────
            new NavTarget("edyra.studio.nav.students", "edyra-studio/students", VaadinIcon.USER, M,
                    StudioSection.STUDENTS.labelKey, null),
            new NavTarget("edyra.studio.nav.attendance", "edyra-studio/attendance", VaadinIcon.CLIPBOARD_CHECK, M,
                    StudioSection.STUDENTS.labelKey, null),
            new NavTarget("edyra.studio.nav.incidents", "edyra-studio/incidents", VaadinIcon.WARNING, M,
                    StudioSection.STUDENTS.labelKey, null),
            new NavTarget("edyra.studio.nav.messages", "edyra-studio/messages", VaadinIcon.ENVELOPE, M,
                    StudioSection.STUDENTS.labelKey, null),

            // ── Reports ──────────────────────────────────────────────────────────
            new NavTarget("edyra.studio.nav.reports", "edyra-studio/reports", VaadinIcon.FILE_TEXT, M,
                    StudioSection.REPORTS.labelKey, null),
            new NavTarget("edyra.studio.nav.performance", "edyra-studio/performance", VaadinIcon.CHART_LINE, M,
                    StudioSection.REPORTS.labelKey, null),
            new NavTarget("edyra.studio.nav.class-councils", "edyra-studio/class-councils", VaadinIcon.GROUP, M,
                    StudioSection.REPORTS.labelKey, null),

            // ── Settings ─────────────────────────────────────────────────────────
            new NavTarget("edyra.studio.nav.settings", "edyra-studio/settings", VaadinIcon.COG, M,
                    StudioSection.SETTINGS.labelKey, null),
            new NavTarget("edyra.studio.nav.profile", "edyra-studio/profile", VaadinIcon.USER, M,
                    StudioSection.SETTINGS.labelKey, null)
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
