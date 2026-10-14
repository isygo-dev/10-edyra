package eu.isygoit.ui.edyra.vue.layout;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.CollapsibleNavSection;
import eu.isygoit.ui.common.layout.BaseMainLayout;

import java.util.List;

@CssImport("./styles/edyra-vue.css")
public class EdyraVueMainLayout extends BaseMainLayout {

    @Override
    protected String getModuleKey() {
        return "edyra-vue";
    }

    @Override
    protected String getTitle() {
        return I18n.t("edyra.vue.layout.title");
    }

    @Override
    protected Component createDrawerContent() {
        // ─── Vue d'ensemble ──────────────────────────────────────────
        SideNav overview = new SideNav();
        overview.addItem(navItem(I18n.t("edyra.vue.nav.dashboard"), "edyra-vue/dashboard", VaadinIcon.HOME));
        overview.addItem(navItem(I18n.t("edyra.vue.nav.calendar"), "edyra-vue/calendar", VaadinIcon.CALENDAR));

        // ─── Suivi scolaire ──────────────────────────────────────────
        CollapsibleNavSection trackingSection = new CollapsibleNavSection(
                I18n.t("edyra.vue.section.tracking"), VaadinIcon.EYE,
                navItem(I18n.t("edyra.vue.nav.grades"), "edyra-vue/grades", VaadinIcon.CHART),
                navItem(I18n.t("edyra.vue.nav.competencies"), "edyra-vue/competencies", VaadinIcon.ARROWS_CROSS),
                navItem(I18n.t("edyra.vue.nav.attendance"), "edyra-vue/attendance", VaadinIcon.CHECK),
                navItem(I18n.t("edyra.vue.nav.timetable"), "edyra-vue/timetable", VaadinIcon.CLOCK),
                navItem(I18n.t("edyra.vue.nav.assignments"), "edyra-vue/assignments", VaadinIcon.TASKS),
                navItem(I18n.t("edyra.vue.nav.results"), "edyra-vue/results", VaadinIcon.CHART_LINE)
        );

        // ─── Communication ───────────────────────────────────────────
        CollapsibleNavSection communicationSection = new CollapsibleNavSection(
                I18n.t("edyra.vue.section.communication"), VaadinIcon.COMMENTS,
                navItem(I18n.t("edyra.vue.nav.messages"), "edyra-vue/messages", VaadinIcon.ENVELOPE),
                navItem(I18n.t("edyra.vue.nav.notifications"), "edyra-vue/notifications", VaadinIcon.BELL),
                navItem(I18n.t("edyra.vue.nav.announcements"), "edyra-vue/announcements", VaadinIcon.MEGAPHONE)
        );

        // ─── Vie scolaire ─────────────────────────────────────────────
        CollapsibleNavSection schoolLifeSection = new CollapsibleNavSection(
                I18n.t("edyra.vue.section.school.life"), VaadinIcon.CALENDAR,
                navItem(I18n.t("edyra.vue.nav.canteen"), "edyra-vue/canteen", VaadinIcon.COFFEE),
                navItem(I18n.t("edyra.vue.nav.transport"), "edyra-vue/transport", VaadinIcon.BUS),
                navItem(I18n.t("edyra.vue.nav.activities"), "edyra-vue/activities", VaadinIcon.ACADEMY_CAP),
                navItem(I18n.t("edyra.vue.nav.documents"), "edyra-vue/documents", VaadinIcon.FILE)
        );

        // ─── Ressources pédagogiques ─────────────────────────────────
        CollapsibleNavSection resourcesSection = new CollapsibleNavSection(
                I18n.t("edyra.vue.section.resources"), VaadinIcon.FOLDER_OPEN,
                navItem(I18n.t("edyra.vue.nav.library"), "edyra-vue/library", VaadinIcon.BOOK),
                navItem(I18n.t("edyra.vue.nav.links"), "edyra-vue/links", VaadinIcon.LINK),
                navItem(I18n.t("edyra.vue.nav.course.materials"), "edyra-vue/course-materials", VaadinIcon.FILE_TEXT)
        );

        // ─── Paramètres ──────────────────────────────────────────────
        CollapsibleNavSection settingsSection = new CollapsibleNavSection(
                I18n.t("edyra.vue.section.settings"), VaadinIcon.COG,
                navItem(I18n.t("edyra.vue.nav.profile"), "edyra-vue/profile", VaadinIcon.USER),
                navItem(I18n.t("edyra.vue.nav.settings"), "edyra-vue/settings", VaadinIcon.COG)
        );

        // Accordéon : une section ouverte ferme les autres
        List<CollapsibleNavSection> sections = List.of(trackingSection, communicationSection, schoolLifeSection, resourcesSection, settingsSection);
        sections.forEach(section -> section.setOtherSections(sections));
        trackingSection.expand();

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setSizeUndefined();
        layout.setWidthFull();
        layout.add(overview, trackingSection, communicationSection, schoolLifeSection, resourcesSection, settingsSection);

        Scroller scroller = new Scroller(layout);
        scroller.setSizeFull();
        return scroller;
    }
}