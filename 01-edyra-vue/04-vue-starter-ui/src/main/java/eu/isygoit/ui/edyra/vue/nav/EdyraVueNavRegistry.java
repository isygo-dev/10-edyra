package eu.isygoit.ui.edyra.vue.nav;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.INavRegistry;

import java.util.List;

public final class EdyraVueNavRegistry implements INavRegistry {

    public static final List<NavTarget> ALL = List.of(
            // ─── Aperçu ──────────────────────────────────────────────
            new NavTarget("edyra.vue.nav.dashboard", "edyra-vue/dashboard", VaadinIcon.HOME, "edyra-vue"),
            new NavTarget("edyra.vue.nav.calendar", "edyra-vue/calendar", VaadinIcon.CALENDAR, "edyra-vue"),

            // ─── Suivi scolaire ──────────────────────────────────────
            new NavTarget("edyra.vue.nav.grades", "edyra-vue/grades", VaadinIcon.CHART, "edyra-vue"),
            new NavTarget("edyra.vue.nav.competencies", "edyra-vue/competencies", VaadinIcon.ARROWS_CROSS, "edyra-vue"),
            new NavTarget("edyra.vue.nav.attendance", "edyra-vue/attendance", VaadinIcon.CHECK, "edyra-vue"),
            new NavTarget("edyra.vue.nav.timetable", "edyra-vue/timetable", VaadinIcon.CLOCK, "edyra-vue"),
            new NavTarget("edyra.vue.nav.assignments", "edyra-vue/assignments", VaadinIcon.TASKS, "edyra-vue"),
            new NavTarget("edyra.vue.nav.results", "edyra-vue/results", VaadinIcon.CHART_LINE, "edyra-vue"),

            // ─── Communication ───────────────────────────────────────
            new NavTarget("edyra.vue.nav.messages", "edyra-vue/messages", VaadinIcon.ENVELOPE, "edyra-vue"),
            new NavTarget("edyra.vue.nav.notifications", "edyra-vue/notifications", VaadinIcon.BELL, "edyra-vue"),
            new NavTarget("edyra.vue.nav.announcements", "edyra-vue/announcements", VaadinIcon.MEGAPHONE, "edyra-vue"),

            // ─── Vie scolaire ─────────────────────────────────────────
            new NavTarget("edyra.vue.nav.canteen", "edyra-vue/canteen", VaadinIcon.COFFEE, "edyra-vue"),
            new NavTarget("edyra.vue.nav.transport", "edyra-vue/transport", VaadinIcon.BUS, "edyra-vue"),
            new NavTarget("edyra.vue.nav.activities", "edyra-vue/activities", VaadinIcon.ACADEMY_CAP, "edyra-vue"),
            new NavTarget("edyra.vue.nav.documents", "edyra-vue/documents", VaadinIcon.FILE, "edyra-vue"),

            // ─── Ressources pédagogiques ─────────────────────────────
            new NavTarget("edyra.vue.nav.library", "edyra-vue/library", VaadinIcon.BOOK, "edyra-vue"),
            new NavTarget("edyra.vue.nav.links", "edyra-vue/links", VaadinIcon.LINK, "edyra-vue"),
            new NavTarget("edyra.vue.nav.course.materials", "edyra-vue/course-materials", VaadinIcon.FILE_TEXT, "edyra-vue"),

            // ─── Paramètres ───────────────────────────────────────────
            new NavTarget("edyra.vue.nav.profile", "edyra-vue/profile", VaadinIcon.USER, "edyra-vue"),
            new NavTarget("edyra.vue.nav.settings", "edyra-vue/settings", VaadinIcon.COG, "edyra-vue")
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